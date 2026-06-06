package com.example.onerep;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AINutritionActivity extends AppCompatActivity {

    private static final int TARGET_PLAN_COUNT = 10;
    private static final int MAX_ATTEMPTS = 3;

    private EditText etCalories, etProtein, etFat;
    private Button btnGenerate, btnRegenerate;
    private LinearLayout inputBox, loadingBox, resultsBox, plansContainer;
    private TextView btnBack, tvLoadingStatus;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private final List<JsonObject> validPlans = new ArrayList<>();
    private int targetCal, targetProtein, targetFat;
    private int attemptCount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ainutrition);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        btnBack = findViewById(R.id.btnBack);
        etCalories = findViewById(R.id.etCalories);
        etProtein = findViewById(R.id.etProtein);
        etFat = findViewById(R.id.etFat);
        btnGenerate = findViewById(R.id.btnGenerate);
        btnRegenerate = findViewById(R.id.btnRegenerate);
        inputBox = findViewById(R.id.inputBox);
        loadingBox = findViewById(R.id.loadingBox);
        resultsBox = findViewById(R.id.resultsBox);
        plansContainer = findViewById(R.id.plansContainer);
        tvLoadingStatus = findViewById(R.id.tvLoadingStatus);

        btnBack.setOnClickListener(v -> finish());
        btnGenerate.setOnClickListener(v -> startGeneration());
        btnRegenerate.setOnClickListener(v -> startGeneration());
    }

    private void startGeneration() {
        String calStr = etCalories.getText().toString().trim();
        String proStr = etProtein.getText().toString().trim();
        String fatStr = etFat.getText().toString().trim();

        if (TextUtils.isEmpty(calStr) || TextUtils.isEmpty(proStr) || TextUtils.isEmpty(fatStr)) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            targetCal = Integer.parseInt(calStr);
            targetProtein = Integer.parseInt(proStr);
            targetFat = Integer.parseInt(fatStr);
        } catch (Exception e) {
            Toast.makeText(this, "Please enter valid numbers", Toast.LENGTH_SHORT).show();
            return;
        }

        if (targetCal <= 0 || targetProtein <= 0 || targetFat <= 0) {
            Toast.makeText(this, "Values must be greater than 0", Toast.LENGTH_SHORT).show();
            return;
        }

        int minimumPossibleCalories = (targetProtein * 4) + ((targetFat - 2) * 9);
        if (targetCal < minimumPossibleCalories) {
            Toast.makeText(this, "These targets are mathematically impossible. Increase calories or lower protein/fat.", Toast.LENGTH_LONG).show();
            return;
        }

        validPlans.clear();
        attemptCount = 0;

        showLoading();
        updateLoadingStatus("AI is cooking your plans...");

        callGemini();
    }

    private void callGemini() {
        attemptCount++;

        int needed = TARGET_PLAN_COUNT - validPlans.size();

        if (attemptCount > 1) {
            updateLoadingStatus("Refining plans... (" + validPlans.size() + "/" + TARGET_PLAN_COUNT + ")");
        }

        String prompt = buildPrompt(targetCal, targetProtein, targetFat, needed);

        GeminiApiService api = RetrofitClient.getGeminiClient().create(GeminiApiService.class);
        GeminiRequest request = GeminiRequest.fromPrompt(prompt);

        api.generate(RetrofitClient.GEMINI_API_KEY, request)
                .enqueue(new Callback<GeminiResponse>() {
                    @Override
                    public void onResponse(@NonNull Call<GeminiResponse> call,
                                           @NonNull Response<GeminiResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            String json = response.body().getText();
                            if (json != null) {
                                processResponse(json);
                            } else {
                                handleEnd("Empty response from AI");
                            }
                        } else {
                            handleEnd("AI request failed (" + response.code() + ")");
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<GeminiResponse> call, @NonNull Throwable t) {
                        handleEnd("Error: " + t.getMessage());
                    }
                });
    }

    private void processResponse(String json) {
        try {
            JsonElement root = JsonParser.parseString(json);
            JsonArray plans = root.getAsJsonObject().getAsJsonArray("plans");

            for (int i = 0; i < plans.size(); i++) {
                JsonObject rawPlan = plans.get(i).getAsJsonObject();

                JsonObject normalizedPlan = normalizePlan(rawPlan);
                if (normalizedPlan == null) continue;

                JsonObject repairedPlan = repairPlan(normalizedPlan);

                if (isValidPlan(repairedPlan)) {
                    validPlans.add(repairedPlan);
                    if (validPlans.size() >= TARGET_PLAN_COUNT) break;
                }
            }

            if (validPlans.size() < TARGET_PLAN_COUNT && attemptCount < MAX_ATTEMPTS) {
                callGemini();
            } else {
                showAllPlans();
            }

        } catch (Exception e) {
            handleEnd("Failed to parse AI response: " + e.getMessage());
        }
    }

    private String buildPrompt(int calories, int protein, int fat, int neededCount) {
        return "Generate " + neededCount + " different one-day nutrition plan structures. " +
                "Return ONLY valid JSON. No markdown. No explanations.\n\n" +

                "IMPORTANT:\n" +
                "- You must NOT calculate calories.\n" +
                "- You must NOT include protein, carbs, fat, or calories fields.\n" +
                "- Only return foodId and grams for each food.\n" +
                "- The Android app will calculate all macros using its own food database.\n\n" +

                "User targets:\n" +
                "- Calories: around " + calories + "\n" +
                "- Protein: at least " + protein + "g\n" +
                "- Fat: around " + fat + "g\n\n" +

                FoodCatalog.allowedFoodIdsForPrompt() + "\n\n" +

                "Rules:\n" +
                "- Use only the allowed foodId values.\n" +
                "- Use realistic raw ingredient gram amounts.\n" +
                "- Do not use prepared dishes or recipe names.\n" +
                "- Vary protein sources, carb sources, and fat sources across plans.\n" +
                "- Use a mix of these meal structures:\n" +
                "  Classic 5 meals: Breakfast, Snack 1, Lunch, Snack 2, Dinner\n" +
                "  Athletic 4 meals: Breakfast, Lunch, Pre-Workout, Dinner\n" +
                "  Intermittent Fasting 2 meals: Lunch, Dinner\n" +
                "  Intermittent Fasting 3 meals: Lunch, Snack, Dinner\n" +
                "  Balanced 4 meals: Breakfast, Lunch, Snack, Dinner\n\n" +

                "Exact JSON structure:\n" +
                "{\n" +
                "  \"plans\": [\n" +
                "    {\n" +
                "      \"title\": \"Classic 5 Meals - Variation 1\",\n" +
                "      \"meals\": [\n" +
                "        {\n" +
                "          \"name\": \"Breakfast\",\n" +
                "          \"foods\": [\n" +
                "            {\"foodId\": \"oats_raw\", \"grams\": 80},\n" +
                "            {\"foodId\": \"egg_whole_raw\", \"grams\": 100}\n" +
                "          ]\n" +
                "        }\n" +
                "      ]\n" +
                "    }\n" +
                "  ]\n" +
                "}";
    }

    private JsonObject normalizePlan(JsonObject rawPlan) {
        if (!rawPlan.has("meals")) return null;

        JsonObject plan = new JsonObject();
        String title = rawPlan.has("title") ? rawPlan.get("title").getAsString() : "AI Nutrition Plan";
        plan.addProperty("title", title);

        JsonArray newMeals = new JsonArray();
        JsonArray rawMeals = rawPlan.getAsJsonArray("meals");

        for (int i = 0; i < rawMeals.size(); i++) {
            JsonObject rawMeal = rawMeals.get(i).getAsJsonObject();
            if (!rawMeal.has("foods")) continue;

            JsonObject meal = new JsonObject();
            meal.addProperty("name", rawMeal.has("name") ? rawMeal.get("name").getAsString() : "Meal");

            JsonArray foods = new JsonArray();
            JsonArray rawFoods = rawMeal.getAsJsonArray("foods");

            for (int j = 0; j < rawFoods.size(); j++) {
                JsonObject rawFood = rawFoods.get(j).getAsJsonObject();

                String foodId = null;

                if (rawFood.has("foodId")) {
                    foodId = rawFood.get("foodId").getAsString();
                } else if (rawFood.has("name")) {
                    foodId = mapNameToFoodId(rawFood.get("name").getAsString());
                }

                if (foodId == null || !FoodCatalog.exists(foodId)) continue;

                double grams = getDouble(rawFood, "grams", 0);
                if (grams <= 0) continue;

                grams = clamp(grams, 5, 1000);
                foods.add(createFoodObject(foodId, grams));
            }

            if (foods.size() > 0) {
                meal.add("foods", foods);
                newMeals.add(meal);
            }
        }

        if (newMeals.size() == 0) return null;

        plan.add("meals", newMeals);
        refreshPlanNutrition(plan);

        return plan;
    }

    private JsonObject repairPlan(JsonObject plan) {
        refreshPlanNutrition(plan);

        for (int loop = 0; loop < 6; loop++) {
            double[] totals = calculateTotals(plan);

            if (totals[1] < targetProtein) {
                double missingProtein = targetProtein - totals[1];
                double wheyGrams = missingProtein / FoodCatalog.proteinFor("whey_isolate", 1);
                addKnownFoodToMeal(plan, 1, "whey_isolate", wheyGrams);
                refreshPlanNutrition(plan);
            }

            totals = calculateTotals(plan);

            if (totals[3] > targetFat + 2) {
                reduceFat(plan, totals[3] - targetFat);
                refreshPlanNutrition(plan);
            }

            totals = calculateTotals(plan);

            if (totals[3] < targetFat - 2) {
                double missingFat = targetFat - totals[3];
                addKnownFoodToMeal(plan, getLastMealIndex(plan), "olive_oil", missingFat);
                refreshPlanNutrition(plan);
            }

            totals = calculateTotals(plan);

            if (totals[0] < targetCal - 30) {
                double missingCalories = targetCal - totals[0];
                String carbId = chooseCarbSource(loop);
                double grams = missingCalories / FoodCatalog.caloriesFor(carbId, 1);
                addKnownFoodToMeal(plan, getLastMealIndex(plan), carbId, grams);
                refreshPlanNutrition(plan);
            }

            totals = calculateTotals(plan);

            if (totals[0] > targetCal + 30) {
                reduceCalories(plan, totals[0] - targetCal);
                refreshPlanNutrition(plan);
            }

            if (isValidPlan(plan)) {
                break;
            }
        }

        refreshPlanNutrition(plan);
        return plan;
    }

    private boolean isValidPlan(JsonObject plan) {
        double[] totals = calculateTotals(plan);

        boolean proteinOk = totals[1] >= targetProtein && totals[1] <= targetProtein + 25;
        boolean fatOk = totals[3] >= targetFat - 2 && totals[3] <= targetFat + 2;
        boolean calOk = totals[0] >= targetCal - 30 && totals[0] <= targetCal + 30;

        return proteinOk && fatOk && calOk;
    }

    private void showAllPlans() {
        fillFallbackPlansIfNeeded();

        if (validPlans.isEmpty()) {
            showError("Couldn't generate valid plans. Try different targets.");
            return;
        }

        plansContainer.removeAllViews();

        for (JsonObject plan : validPlans) {
            addPlanCard(plan);
        }

        showResults();

        if (validPlans.size() < TARGET_PLAN_COUNT) {
            Toast.makeText(this, "Generated " + validPlans.size() + " valid plans", Toast.LENGTH_LONG).show();
        }
    }

    private void fillFallbackPlansIfNeeded() {
        int safety = 0;

        while (validPlans.size() < TARGET_PLAN_COUNT && safety < 30) {
            JsonObject fallback = createFallbackPlan(validPlans.size() + 1 + safety);
            JsonObject repaired = repairPlan(fallback);

            if (isValidPlan(repaired)) {
                validPlans.add(repaired);
            }

            safety++;
        }
    }

    private JsonObject createFallbackPlan(int index) {
        JsonObject plan = new JsonObject();

        String[] titles = {
                "Balanced AI Plan",
                "Classic Fitness Plan",
                "Lean Protein Plan",
                "Athletic Day Plan",
                "Simple Raw Foods Plan"
        };

        plan.addProperty("title", titles[(index - 1) % titles.length] + " " + index);

        String[][] mealPatterns = {
                {"Breakfast", "Snack 1", "Lunch", "Snack 2", "Dinner"},
                {"Breakfast", "Lunch", "Pre-Workout", "Dinner"},
                {"Lunch", "Dinner"},
                {"Lunch", "Snack", "Dinner"},
                {"Breakfast", "Lunch", "Snack", "Dinner"}
        };

        String[] mealNames = mealPatterns[(index - 1) % mealPatterns.length];

        JsonArray meals = new JsonArray();
        for (String mealName : mealNames) {
            JsonObject meal = new JsonObject();
            meal.addProperty("name", mealName);
            meal.add("foods", new JsonArray());
            meals.add(meal);
        }

        plan.add("meals", meals);

        String[] proteinA = {"chicken_breast_raw", "tuna_water", "cod_raw", "beef_sirloin_raw", "salmon_raw"};
        String[] proteinB = {"cod_raw", "chicken_breast_raw", "tuna_water", "greek_yogurt_0", "cottage_cheese_2"};
        String[] carbs = {"brown_rice_raw", "pasta_raw", "oats_raw", "quinoa_raw", "potato_raw", "sweet_potato_raw"};

        String p1 = proteinA[(index - 1) % proteinA.length];
        String p2 = proteinB[(index) % proteinB.length];
        String c1 = carbs[(index - 1) % carbs.length];

        int breakfastIndex = findMealIndex(plan, "Breakfast", 0);
        int lunchIndex = findMealIndex(plan, "Lunch", 0);
        int snackIndex = findMealIndex(plan, "Snack", Math.min(1, meals.size() - 1));
        int dinnerIndex = findMealIndex(plan, "Dinner", meals.size() - 1);

        if (breakfastIndex >= 0 && mealNames[0].equals("Breakfast")) {
            addKnownFoodToMeal(plan, breakfastIndex, "oats_raw", 35 + ((index % 3) * 10));
            if (index % 2 == 0) {
                addKnownFoodToMeal(plan, breakfastIndex, "egg_whole_raw", 80);
            } else {
                addKnownFoodToMeal(plan, breakfastIndex, "greek_yogurt_0", 150);
            }
        }

        double p1Grams = (targetProtein * 0.35) / FoodCatalog.proteinFor(p1, 1);
        double p2Grams = (targetProtein * 0.25) / FoodCatalog.proteinFor(p2, 1);
        double wheyGrams = (targetProtein * 0.15) / FoodCatalog.proteinFor("whey_isolate", 1);

        addKnownFoodToMeal(plan, lunchIndex, p1, p1Grams);
        addKnownFoodToMeal(plan, dinnerIndex, p2, p2Grams);
        addKnownFoodToMeal(plan, snackIndex, "whey_isolate", wheyGrams);

        addKnownFoodToMeal(plan, lunchIndex, c1, 25 + ((index % 4) * 10));

        refreshPlanNutrition(plan);
        return plan;
    }

    private void addPlanCard(JsonObject plan) {
        refreshPlanNutrition(plan);

        View card = LayoutInflater.from(this).inflate(R.layout.item_ai_plan, plansContainer, false);

        TextView tvTitle = card.findViewById(R.id.tvPlanTitle);
        TextView tvMacros = card.findViewById(R.id.tvPlanMacros);
        TextView tvExpandHint = card.findViewById(R.id.tvExpandHint);
        LinearLayout headerRow = card.findViewById(R.id.headerRow);
        LinearLayout mealsBox = card.findViewById(R.id.mealsBox);
        Button btnSave = card.findViewById(R.id.btnSavePlan);

        String title = plan.has("title") ? plan.get("title").getAsString() : "Plan";

        int totalCal = plan.get("totalCalories").getAsInt();
        int totalP = plan.get("totalProtein").getAsInt();
        int totalC = plan.get("totalCarbs").getAsInt();
        int totalF = plan.get("totalFat").getAsInt();

        tvTitle.setText(title);
        tvMacros.setText(totalCal + " kcal · P:" + totalP + "g · C:" + totalC + "g · F:" + totalF + "g");

        JsonArray meals = plan.getAsJsonArray("meals");
        for (int i = 0; i < meals.size(); i++) {
            addMealView(meals.get(i).getAsJsonObject(), mealsBox);
        }

        headerRow.setOnClickListener(v -> {
            if (mealsBox.getVisibility() == View.GONE) {
                mealsBox.setVisibility(View.VISIBLE);
                btnSave.setVisibility(View.VISIBLE);
                tvExpandHint.setText("Tap to collapse ▲");
            } else {
                mealsBox.setVisibility(View.GONE);
                btnSave.setVisibility(View.GONE);
                tvExpandHint.setText("Tap to expand ▼");
            }
        });

        btnSave.setOnClickListener(v -> askNameAndSave(plan));

        plansContainer.addView(card);
    }

    private void addMealView(JsonObject meal, LinearLayout mealsBox) {
        TextView mealTitle = new TextView(this);
        mealTitle.setText(meal.get("name").getAsString());
        mealTitle.setTextColor(0xFF000000);
        mealTitle.setTextSize(14);
        mealTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        mealTitle.setPadding(0, dp(8), 0, dp(4));
        mealsBox.addView(mealTitle);

        JsonArray foods = meal.getAsJsonArray("foods");

        for (int i = 0; i < foods.size(); i++) {
            JsonObject food = foods.get(i).getAsJsonObject();

            TextView foodLine = new TextView(this);

            String name = food.get("name").getAsString();
            int grams = food.get("grams").getAsInt();
            int kcal = food.get("calories").getAsInt();
            double p = food.get("protein").getAsDouble();
            double c = food.get("carbs").getAsDouble();
            double f = food.get("fat").getAsDouble();

            foodLine.setText("• " + grams + "g " + name + " (" + kcal + " kcal, P:" + round1(p) + " C:" + round1(c) + " F:" + round1(f) + ")");
            foodLine.setTextColor(0xFF555555);
            foodLine.setTextSize(13);
            foodLine.setPadding(dp(8), dp(2), 0, dp(2));

            mealsBox.addView(foodLine);
        }
    }

    private void refreshPlanNutrition(JsonObject plan) {
        if (!plan.has("meals")) return;

        JsonArray meals = plan.getAsJsonArray("meals");

        for (int i = 0; i < meals.size(); i++) {
            JsonObject meal = meals.get(i).getAsJsonObject();
            if (!meal.has("foods")) continue;

            JsonArray foods = meal.getAsJsonArray("foods");

            for (int j = foods.size() - 1; j >= 0; j--) {
                JsonObject food = foods.get(j).getAsJsonObject();

                if (!food.has("foodId")) {
                    foods.remove(j);
                    continue;
                }

                String foodId = food.get("foodId").getAsString();

                if (!FoodCatalog.exists(foodId)) {
                    foods.remove(j);
                    continue;
                }

                double grams = getDouble(food, "grams", 0);

                if (grams <= 0) {
                    foods.remove(j);
                    continue;
                }

                FoodCatalog.Food catalogFood = FoodCatalog.get(foodId);

                double protein = FoodCatalog.proteinFor(foodId, grams);
                double carbs = FoodCatalog.carbsFor(foodId, grams);
                double fat = FoodCatalog.fatFor(foodId, grams);
                double calories = FoodCatalog.caloriesFor(foodId, grams);

                food.addProperty("name", catalogFood.displayName);
                food.addProperty("grams", (int) Math.round(grams));
                food.addProperty("protein", round1(protein));
                food.addProperty("carbs", round1(carbs));
                food.addProperty("fat", round1(fat));
                food.addProperty("calories", (int) Math.round(calories));
            }
        }

        cleanupEmptyMeals(plan);

        double[] totals = calculateTotals(plan);

        plan.addProperty("totalCalories", (int) Math.round(totals[0]));
        plan.addProperty("totalProtein", (int) Math.round(totals[1]));
        plan.addProperty("totalCarbs", (int) Math.round(totals[2]));
        plan.addProperty("totalFat", (int) Math.round(totals[3]));
    }

    private double[] calculateTotals(JsonObject plan) {
        double totalCal = 0;
        double totalP = 0;
        double totalC = 0;
        double totalF = 0;

        if (!plan.has("meals")) {
            return new double[]{0, 0, 0, 0};
        }

        JsonArray meals = plan.getAsJsonArray("meals");

        for (int i = 0; i < meals.size(); i++) {
            JsonObject meal = meals.get(i).getAsJsonObject();
            if (!meal.has("foods")) continue;

            JsonArray foods = meal.getAsJsonArray("foods");

            for (int j = 0; j < foods.size(); j++) {
                JsonObject food = foods.get(j).getAsJsonObject();

                if (!food.has("foodId")) continue;

                String foodId = food.get("foodId").getAsString();
                double grams = getDouble(food, "grams", 0);

                if (!FoodCatalog.exists(foodId) || grams <= 0) continue;

                totalP += FoodCatalog.proteinFor(foodId, grams);
                totalC += FoodCatalog.carbsFor(foodId, grams);
                totalF += FoodCatalog.fatFor(foodId, grams);
                totalCal += FoodCatalog.caloriesFor(foodId, grams);
            }
        }

        return new double[]{totalCal, totalP, totalC, totalF};
    }

    private JsonObject createFoodObject(String foodId, double grams) {
        JsonObject food = new JsonObject();
        food.addProperty("foodId", foodId);
        food.addProperty("grams", (int) Math.round(grams));
        return food;
    }

    private void addKnownFoodToMeal(JsonObject plan, int mealIndex, String foodId, double grams) {
        if (!FoodCatalog.exists(foodId)) return;
        if (!plan.has("meals")) return;

        JsonArray meals = plan.getAsJsonArray("meals");
        if (meals.size() == 0) return;

        int safeIndex = Math.max(0, Math.min(mealIndex, meals.size() - 1));

        JsonObject meal = meals.get(safeIndex).getAsJsonObject();

        if (!meal.has("foods")) {
            meal.add("foods", new JsonArray());
        }

        JsonArray foods = meal.getAsJsonArray("foods");
        foods.add(createFoodObject(foodId, clamp(grams, 1, 1000)));
        refreshPlanNutrition(plan);
    }

    private void reduceFat(JsonObject plan, double fatToReduce) {
        double remaining = fatToReduce;

        remaining = reduceByFat(plan, remaining, new String[]{"olive_oil", "butter", "walnuts_raw", "almonds_raw", "peanut_butter"});

        if (remaining > 0.5) {
            reduceByFat(plan, remaining, new String[]{"egg_whole_raw", "salmon_raw", "chicken_thigh_raw", "beef_sirloin_raw"});
        }

        refreshPlanNutrition(plan);
    }

    private double reduceByFat(JsonObject plan, double fatToReduce, String[] foodIds) {
        double remaining = fatToReduce;

        JsonArray meals = plan.getAsJsonArray("meals");

        for (int i = 0; i < meals.size(); i++) {
            JsonObject meal = meals.get(i).getAsJsonObject();
            JsonArray foods = meal.getAsJsonArray("foods");

            for (int j = foods.size() - 1; j >= 0; j--) {
                JsonObject food = foods.get(j).getAsJsonObject();
                String foodId = food.get("foodId").getAsString();

                if (!contains(foodIds, foodId)) continue;

                double grams = getDouble(food, "grams", 0);
                double fatPerGram = FoodCatalog.fatFor(foodId, 1);

                if (grams <= 0 || fatPerGram <= 0) continue;

                double minGrams = foodId.equals("olive_oil") || foodId.equals("butter") ? 0 : 20;
                double maxReducible = Math.max(0, grams - minGrams);

                if (maxReducible <= 0) continue;

                double reduceGrams = Math.min(maxReducible, remaining / fatPerGram);
                double newGrams = grams - reduceGrams;

                food.addProperty("grams", (int) Math.round(newGrams));

                remaining -= reduceGrams * fatPerGram;

                if (remaining <= 0.5) {
                    cleanupZeroFoods(plan);
                    return 0;
                }
            }
        }

        cleanupZeroFoods(plan);
        return remaining;
    }

    private void reduceCalories(JsonObject plan, double caloriesToReduce) {
        double remaining = caloriesToReduce;

        remaining = reduceByCalories(plan, remaining, new String[]{
                "brown_rice_raw", "pasta_raw", "oats_raw", "quinoa_raw", "potato_raw", "sweet_potato_raw", "banana"
        });

        if (remaining > 30) {
            reduceByCalories(plan, remaining, new String[]{
                    "olive_oil", "butter", "almonds_raw", "walnuts_raw", "peanut_butter"
            });
        }

        refreshPlanNutrition(plan);
    }

    private double reduceByCalories(JsonObject plan, double caloriesToReduce, String[] foodIds) {
        double remaining = caloriesToReduce;

        JsonArray meals = plan.getAsJsonArray("meals");

        for (int i = 0; i < meals.size(); i++) {
            JsonObject meal = meals.get(i).getAsJsonObject();
            JsonArray foods = meal.getAsJsonArray("foods");

            for (int j = foods.size() - 1; j >= 0; j--) {
                JsonObject food = foods.get(j).getAsJsonObject();
                String foodId = food.get("foodId").getAsString();

                if (!contains(foodIds, foodId)) continue;

                double grams = getDouble(food, "grams", 0);
                double caloriesPerGram = FoodCatalog.caloriesFor(foodId, 1);

                if (grams <= 0 || caloriesPerGram <= 0) continue;

                double minGrams = foodId.equals("olive_oil") || foodId.equals("butter") ? 0 : 20;
                double maxReducible = Math.max(0, grams - minGrams);

                if (maxReducible <= 0) continue;

                double reduceGrams = Math.min(maxReducible, remaining / caloriesPerGram);
                double newGrams = grams - reduceGrams;

                food.addProperty("grams", (int) Math.round(newGrams));

                remaining -= reduceGrams * caloriesPerGram;

                if (remaining <= 20) {
                    cleanupZeroFoods(plan);
                    return 0;
                }
            }
        }

        cleanupZeroFoods(plan);
        return remaining;
    }

    private void cleanupZeroFoods(JsonObject plan) {
        if (!plan.has("meals")) return;

        JsonArray meals = plan.getAsJsonArray("meals");

        for (int i = 0; i < meals.size(); i++) {
            JsonObject meal = meals.get(i).getAsJsonObject();
            if (!meal.has("foods")) continue;

            JsonArray foods = meal.getAsJsonArray("foods");

            for (int j = foods.size() - 1; j >= 0; j--) {
                JsonObject food = foods.get(j).getAsJsonObject();
                double grams = getDouble(food, "grams", 0);

                if (grams < 1) {
                    foods.remove(j);
                }
            }
        }
    }

    private void cleanupEmptyMeals(JsonObject plan) {
        if (!plan.has("meals")) return;

        JsonArray meals = plan.getAsJsonArray("meals");

        for (int i = meals.size() - 1; i >= 0; i--) {
            JsonObject meal = meals.get(i).getAsJsonObject();

            if (!meal.has("foods") || meal.getAsJsonArray("foods").size() == 0) {
                meals.remove(i);
            }
        }
    }

    private String chooseCarbSource(int loop) {
        String[] carbs = {"brown_rice_raw", "pasta_raw", "potato_raw", "sweet_potato_raw", "oats_raw", "quinoa_raw"};
        return carbs[Math.abs(loop) % carbs.length];
    }

    private int findMealIndex(JsonObject plan, String keyword, int fallback) {
        JsonArray meals = plan.getAsJsonArray("meals");

        for (int i = 0; i < meals.size(); i++) {
            String name = meals.get(i).getAsJsonObject().get("name").getAsString().toLowerCase();

            if (name.contains(keyword.toLowerCase())) {
                return i;
            }
        }

        return Math.max(0, Math.min(fallback, meals.size() - 1));
    }

    private int getLastMealIndex(JsonObject plan) {
        if (!plan.has("meals")) return 0;
        return Math.max(0, plan.getAsJsonArray("meals").size() - 1);
    }

    private String mapNameToFoodId(String name) {
        String n = name.toLowerCase();

        if (n.contains("chicken breast")) return "chicken_breast_raw";
        if (n.contains("chicken thigh")) return "chicken_thigh_raw";
        if (n.contains("beef")) return "beef_sirloin_raw";
        if (n.contains("salmon")) return "salmon_raw";
        if (n.contains("cod")) return "cod_raw";
        if (n.contains("tuna")) return "tuna_water";
        if (n.contains("egg")) return "egg_whole_raw";
        if (n.contains("whey")) return "whey_isolate";
        if (n.contains("greek yogurt")) return "greek_yogurt_0";
        if (n.contains("cottage")) return "cottage_cheese_2";

        if (n.contains("oats")) return "oats_raw";
        if (n.contains("rice")) return "brown_rice_raw";
        if (n.contains("pasta")) return "pasta_raw";
        if (n.contains("quinoa")) return "quinoa_raw";
        if (n.contains("sweet potato")) return "sweet_potato_raw";
        if (n.contains("potato")) return "potato_raw";
        if (n.contains("banana")) return "banana";

        if (n.contains("olive oil")) return "olive_oil";
        if (n.contains("butter")) return "butter";
        if (n.contains("almond")) return "almonds_raw";
        if (n.contains("walnut")) return "walnuts_raw";
        if (n.contains("peanut butter")) return "peanut_butter";

        return null;
    }

    private boolean contains(String[] arr, String value) {
        for (String s : arr) {
            if (s.equals(value)) return true;
        }
        return false;
    }

    private double getDouble(JsonObject obj, String key, double fallback) {
        try {
            if (!obj.has(key)) return fallback;
            return obj.get(key).getAsDouble();
        } catch (Exception e) {
            return fallback;
        }
    }

    private double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private double round1(double value) {
        return Math.round(value * 10.0) / 10.0;
    }

    private void askNameAndSave(JsonObject plan) {
        refreshPlanNutrition(plan);

        EditText input = new EditText(this);
        input.setHint("e.g. Bulk Day 1");
        input.setPadding(dp(20), dp(20), dp(20), dp(20));

        new AlertDialog.Builder(this)
                .setTitle("Name your plan")
                .setView(input)
                .setPositiveButton("Save", (dialog, which) -> {
                    String name = input.getText().toString().trim();

                    if (TextUtils.isEmpty(name)) {
                        Toast.makeText(this, "Name is required", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    savePlanToFirestore(plan, name);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void savePlanToFirestore(JsonObject plan, String name) {
        refreshPlanNutrition(plan);

        Map<String, Object> data = new Gson().fromJson(plan, HashMap.class);
        data.put("name", name);
        data.put("type", "ai");
        data.put("createdAt", System.currentTimeMillis());

        String userId = mAuth.getCurrentUser().getUid();

        db.collection("users").document(userId)
                .collection("nutritionPlans")
                .add(data)
                .addOnSuccessListener(ref ->
                        Toast.makeText(this, "Plan saved", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void handleEnd(String msg) {
        if (validPlans.isEmpty()) {
            showError(msg);
        } else {
            showAllPlans();
        }
    }

    private void updateLoadingStatus(String text) {
        if (tvLoadingStatus != null) tvLoadingStatus.setText(text);
    }

    private void showLoading() {
        inputBox.setVisibility(View.GONE);
        resultsBox.setVisibility(View.GONE);
        loadingBox.setVisibility(View.VISIBLE);
    }

    private void showResults() {
        loadingBox.setVisibility(View.GONE);
        inputBox.setVisibility(View.GONE);
        resultsBox.setVisibility(View.VISIBLE);
    }

    private void showError(String msg) {
        loadingBox.setVisibility(View.GONE);
        inputBox.setVisibility(View.VISIBLE);
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }
}