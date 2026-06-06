package com.example.onerep;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CreateNutritionActivity extends AppCompatActivity {

    private EditText etPlanName;
    private TextView tvTotalCal, tvTotalMacros, btnBack;
    private LinearLayout mealsContainer;
    private Button btnSave;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private final String[] MEAL_NAMES = {"Breakfast", "Snack 1", "Lunch", "Snack 2", "Dinner"};
    private final List<List<MealItem>> allMeals = new ArrayList<>();
    private final List<LinearLayout> foodsListViews = new ArrayList<>();

    private String editDocId = null;
    private String editType = null;

    static class MealItem {
        String name;
        double grams;
        double caloriesPer100;
        double proteinPer100;
        double carbsPer100;
        double fatPer100;

        Double absoluteCalories;
        Double absoluteProtein;
        Double absoluteCarbs;
        Double absoluteFat;

        double totalCal() {
            if (absoluteCalories != null) return absoluteCalories;
            return caloriesPer100 * grams / 100.0;
        }

        double totalProtein() {
            if (absoluteProtein != null) return absoluteProtein;
            return proteinPer100 * grams / 100.0;
        }

        double totalCarbs() {
            if (absoluteCarbs != null) return absoluteCarbs;
            return carbsPer100 * grams / 100.0;
        }

        double totalFat() {
            if (absoluteFat != null) return absoluteFat;
            return fatPer100 * grams / 100.0;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_nutrition);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        btnBack = findViewById(R.id.btnBack);
        etPlanName = findViewById(R.id.etPlanName);
        tvTotalCal = findViewById(R.id.tvTotalCal);
        tvTotalMacros = findViewById(R.id.tvTotalMacros);
        mealsContainer = findViewById(R.id.mealsContainer);
        btnSave = findViewById(R.id.btnSave);

        editDocId = getIntent().getStringExtra("editDocId");
        editType = getIntent().getStringExtra("editType");

        btnBack.setOnClickListener(v -> finish());
        btnSave.setOnClickListener(v -> savePlan());

        for (int i = 0; i < MEAL_NAMES.length; i++) {
            allMeals.add(new ArrayList<>());
            buildMealCard(i);
        }

        if (editDocId != null) {
            btnSave.setText("UPDATE PLAN");
            loadExistingPlan();
        }
    }

    @SuppressWarnings("unchecked")
    private void loadExistingPlan() {
        String userId = mAuth.getCurrentUser().getUid();
        db.collection("users").document(userId)
                .collection("nutritionPlans")
                .document(editDocId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (!doc.exists()) return;

                    String name = doc.getString("name");
                    if (name != null) etPlanName.setText(name);

                    Object mealsObj = doc.get("meals");
                    if (!(mealsObj instanceof List)) return;

                    List<Map<String, Object>> meals = (List<Map<String, Object>>) mealsObj;

                    for (int i = 0; i < Math.min(meals.size(), MEAL_NAMES.length); i++) {
                        Map<String, Object> meal = meals.get(i);
                        Object foodsObj = meal.get("foods");
                        if (!(foodsObj instanceof List)) continue;

                        List<Map<String, Object>> foods = (List<Map<String, Object>>) foodsObj;
                        for (Map<String, Object> food : foods) {
                            MealItem item = new MealItem();
                            Object nameObj = food.get("name");
                            Object gramsObj = food.get("grams");
                            Object calObj = food.get("calories");
                            Object protObj = food.get("protein");
                            Object carbObj = food.get("carbs");
                            Object fatObj = food.get("fat");

                            item.name = nameObj != null ? nameObj.toString() : "Food";
                            item.grams = gramsObj instanceof Number ?
                                    ((Number) gramsObj).doubleValue() : 100.0;

                            item.absoluteCalories = calObj instanceof Number ?
                                    ((Number) calObj).doubleValue() : 0.0;
                            item.absoluteProtein = protObj instanceof Number ?
                                    ((Number) protObj).doubleValue() : 0.0;
                            item.absoluteCarbs = carbObj instanceof Number ?
                                    ((Number) carbObj).doubleValue() : 0.0;
                            item.absoluteFat = fatObj instanceof Number ?
                                    ((Number) fatObj).doubleValue() : 0.0;

                            if (item.grams > 0) {
                                item.caloriesPer100 = item.absoluteCalories * 100.0 / item.grams;
                                item.proteinPer100 = item.absoluteProtein * 100.0 / item.grams;
                                item.carbsPer100 = item.absoluteCarbs * 100.0 / item.grams;
                                item.fatPer100 = item.absoluteFat * 100.0 / item.grams;
                            }

                            allMeals.get(i).add(item);
                            addFoodRow(item, i, foodsListViews.get(i));
                        }
                    }
                    updateTotal();
                })
                .addOnFailureListener(e -> Toast.makeText(this,
                        "Load failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void buildMealCard(int mealIndex) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(16), dp(16), dp(16));
        card.setBackgroundColor(0xFFFFFFFF);

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardParams.bottomMargin = dp(12);
        card.setLayoutParams(cardParams);
        card.setBackground(getDrawable(android.R.drawable.dialog_holo_light_frame));

        TextView title = new TextView(this);
        title.setText(MEAL_NAMES[mealIndex]);
        title.setTextSize(16);
        title.setTextColor(0xFF000000);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        card.addView(title);

        LinearLayout foodsList = new LinearLayout(this);
        foodsList.setOrientation(LinearLayout.VERTICAL);
        foodsList.setTag("foodsList_" + mealIndex);
        card.addView(foodsList);
        foodsListViews.add(foodsList);

        Button addBtn = new Button(this);
        addBtn.setText("+ Add Food");
        addBtn.setTextColor(0xFFFFFFFF);
        addBtn.setBackgroundTintList(getColorStateList(android.R.color.holo_orange_dark));

        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        btnParams.topMargin = dp(10);
        addBtn.setLayoutParams(btnParams);

        addBtn.setOnClickListener(v -> openSearchDialog(mealIndex, foodsList));
        card.addView(addBtn);

        mealsContainer.addView(card);
    }

    private void openSearchDialog(int mealIndex, LinearLayout foodsList) {
        EditText input = new EditText(this);
        input.setHint("Search food (e.g. chicken breast, egg, milk)");
        input.setPadding(dp(20), dp(20), dp(20), dp(20));

        new AlertDialog.Builder(this)
                .setTitle("Add food to " + MEAL_NAMES[mealIndex])
                .setView(input)
                .setPositiveButton("Search", (dialog, which) -> {
                    String query = input.getText().toString().trim();

                    if (!TextUtils.isEmpty(query)) {
                        searchFood(query, mealIndex, foodsList);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void searchFood(String query, int mealIndex, LinearLayout foodsList) {
        Toast.makeText(this, "Searching...", Toast.LENGTH_SHORT).show();

        List<UsdaFood> recommended = FoodSearchHelper.buildRecommendedResults(query);

        UsdaApiService api = RetrofitClient.getUsdaClient().create(UsdaApiService.class);
        Call<UsdaSearchResponse> call = api.searchFoods(
                query,
                "SR Legacy",
                50,
                RetrofitClient.USDA_API_KEY
        );

        call.enqueue(new Callback<UsdaSearchResponse>() {
            @Override
            public void onResponse(@NonNull Call<UsdaSearchResponse> call,
                                   @NonNull Response<UsdaSearchResponse> response) {

                List<UsdaFood> usdaFoods = new ArrayList<>();

                if (response.isSuccessful()
                        && response.body() != null
                        && response.body().foods != null) {
                    usdaFoods = response.body().foods;
                }

                List<UsdaFood> finalFoods = FoodSearchHelper.mergeCleanResults(recommended, usdaFoods, query, 15);

                if (finalFoods.isEmpty()) {
                    Toast.makeText(CreateNutritionActivity.this,
                            "No clean results found", Toast.LENGTH_SHORT).show();
                } else {
                    showFoodPicker(finalFoods, mealIndex, foodsList);
                }
            }

            @Override
            public void onFailure(@NonNull Call<UsdaSearchResponse> call, @NonNull Throwable t) {
                if (recommended.isEmpty()) {
                    Toast.makeText(CreateNutritionActivity.this,
                            "Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                } else {
                    showFoodPicker(recommended, mealIndex, foodsList);
                }
            }
        });
    }

    private void showFoodPicker(List<UsdaFood> foods, int mealIndex, LinearLayout foodsList) {
        String[] names = new String[foods.size()];

        for (int i = 0; i < foods.size(); i++) {
            UsdaFood food = foods.get(i);

            int kcal = (int) Math.round(food.getCalories());
            double protein = round1(food.getProtein());
            double carbs = round1(food.getCarbs());
            double fat = round1(food.getFat());

            String source = "";
            if (food.dataType != null && food.dataType.equalsIgnoreCase("Recommended")) {
                source = " · Recommended";
            }

            names[i] = food.description
                    + "\n"
                    + kcal + " kcal · P:" + protein + "g · C:" + carbs + "g · F:" + fat + "g /100g"
                    + source;
        }

        new AlertDialog.Builder(this)
                .setTitle("Select food")
                .setItems(names, (dialog, which) -> {
                    UsdaFood selected = foods.get(which);
                    askGrams(selected, mealIndex, foodsList);
                })
                .show();
    }

    private void askGrams(UsdaFood food, int mealIndex, LinearLayout foodsList) {
        EditText input = new EditText(this);
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        input.setHint("e.g. 150");
        input.setPadding(dp(20), dp(20), dp(20), dp(20));

        new AlertDialog.Builder(this)
                .setTitle(food.description)
                .setMessage("Enter grams:")
                .setView(input)
                .setPositiveButton("Next", (dialog, which) -> {
                    String gramsStr = input.getText().toString().trim();

                    if (TextUtils.isEmpty(gramsStr)) return;

                    double grams = Double.parseDouble(gramsStr);
                    showNutritionPreview(food, grams, mealIndex, foodsList);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showNutritionPreview(UsdaFood food, double grams, int mealIndex, LinearLayout foodsList) {
        double factor = grams / 100.0;

        int kcal = (int) Math.round(food.getCalories() * factor);
        double protein = Math.round(food.getProtein() * factor * 10) / 10.0;
        double carbs = Math.round(food.getCarbs() * factor * 10) / 10.0;
        double fat = Math.round(food.getFat() * factor * 10) / 10.0;

        String preview = "For " + (int) grams + "g:\n\n"
                + "🔥 " + kcal + " kcal\n"
                + "🥩 Protein: " + protein + "g\n"
                + "🍚 Carbs: " + carbs + "g\n"
                + "🥑 Fat: " + fat + "g";

        new AlertDialog.Builder(this)
                .setTitle(food.description)
                .setMessage(preview)
                .setPositiveButton("Add", (dialog, which) -> {
                    MealItem item = new MealItem();

                    item.name = food.description;
                    item.grams = grams;
                    item.caloriesPer100 = food.getCalories();
                    item.proteinPer100 = food.getProtein();
                    item.carbsPer100 = food.getCarbs();
                    item.fatPer100 = food.getFat();

                    allMeals.get(mealIndex).add(item);
                    addFoodRow(item, mealIndex, foodsList);
                    updateTotal();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void addFoodRow(MealItem item, int mealIndex, LinearLayout foodsList) {
        View row = LayoutInflater.from(this).inflate(R.layout.item_meal_food, foodsList, false);

        TextView tvName = row.findViewById(R.id.tvFoodName);
        TextView tvInfo = row.findViewById(R.id.tvFoodInfo);
        TextView btnRemove = row.findViewById(R.id.btnRemove);
        TextView btnEdit = row.findViewById(R.id.btnEdit);

        refreshFoodRow(item, tvName, tvInfo);

        btnEdit.setOnClickListener(v -> editGrams(item, tvName, tvInfo));

        btnRemove.setOnClickListener(v -> {
            allMeals.get(mealIndex).remove(item);
            foodsList.removeView(row);
            updateTotal();
        });

        foodsList.addView(row);
    }

    private void refreshFoodRow(MealItem item, TextView tvName, TextView tvInfo) {
        tvName.setText(item.name);
        tvInfo.setText((int) item.grams + "g · "
                + (int) Math.round(item.totalCal()) + " kcal · P:"
                + round1(item.totalProtein()) + "g · C:"
                + round1(item.totalCarbs()) + "g · F:"
                + round1(item.totalFat()) + "g");
    }

    private void editGrams(MealItem item, TextView tvName, TextView tvInfo) {
        EditText input = new EditText(this);
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        input.setHint("e.g. 50");
        input.setText(String.valueOf((int) item.grams));
        input.setPadding(dp(20), dp(20), dp(20), dp(20));

        new AlertDialog.Builder(this)
                .setTitle(item.name)
                .setMessage("Edit grams:")
                .setView(input)
                .setPositiveButton("Update", (dialog, which) -> {
                    String gramsStr = input.getText().toString().trim();
                    if (TextUtils.isEmpty(gramsStr)) return;

                    double newGrams = Double.parseDouble(gramsStr);
                    if (newGrams <= 0) {
                        Toast.makeText(this, "Grams must be greater than 0", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    item.grams = newGrams;
                    item.absoluteCalories = item.caloriesPer100 * newGrams / 100.0;
                    item.absoluteProtein = item.proteinPer100 * newGrams / 100.0;
                    item.absoluteCarbs = item.carbsPer100 * newGrams / 100.0;
                    item.absoluteFat = item.fatPer100 * newGrams / 100.0;

                    refreshFoodRow(item, tvName, tvInfo);
                    updateTotal();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void updateTotal() {
        double totalCal = 0;
        double totalP = 0;
        double totalC = 0;
        double totalF = 0;

        for (List<MealItem> meal : allMeals) {
            for (MealItem item : meal) {
                totalCal += item.totalCal();
                totalP += item.totalProtein();
                totalC += item.totalCarbs();
                totalF += item.totalFat();
            }
        }

        tvTotalCal.setText((int) Math.round(totalCal) + " kcal");
        tvTotalMacros.setText("P: " + (int) Math.round(totalP) + "g  ·  C: "
                + (int) Math.round(totalC) + "g  ·  F: " + (int) Math.round(totalF) + "g");
    }

    private void savePlan() {
        String planName = etPlanName.getText().toString().trim();

        if (TextUtils.isEmpty(planName)) {
            Toast.makeText(this, "Plan name is required", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean hasAnyFood = false;

        for (List<MealItem> meal : allMeals) {
            if (!meal.isEmpty()) {
                hasAnyFood = true;
                break;
            }
        }

        if (!hasAnyFood) {
            Toast.makeText(this, "Add at least one food", Toast.LENGTH_SHORT).show();
            return;
        }

        List<Map<String, Object>> mealsData = new ArrayList<>();

        double totalCal = 0;
        double totalP = 0;
        double totalC = 0;
        double totalF = 0;

        for (int i = 0; i < MEAL_NAMES.length; i++) {
            List<Map<String, Object>> foods = new ArrayList<>();

            for (MealItem item : allMeals.get(i)) {
                Map<String, Object> f = new HashMap<>();

                f.put("name", item.name);
                f.put("grams", item.grams);
                f.put("calories", Math.round(item.totalCal()));
                f.put("protein", Math.round(item.totalProtein() * 10) / 10.0);
                f.put("carbs", Math.round(item.totalCarbs() * 10) / 10.0);
                f.put("fat", Math.round(item.totalFat() * 10) / 10.0);

                foods.add(f);

                totalCal += item.totalCal();
                totalP += item.totalProtein();
                totalC += item.totalCarbs();
                totalF += item.totalFat();
            }

            Map<String, Object> meal = new HashMap<>();

            meal.put("name", MEAL_NAMES[i]);
            meal.put("foods", foods);
            mealsData.add(meal);
        }

        Map<String, Object> plan = new HashMap<>();

        plan.put("name", planName);
        plan.put("type", editType != null ? editType : "custom");
        plan.put("meals", mealsData);
        plan.put("totalCalories", Math.round(totalCal));
        plan.put("totalProtein", Math.round(totalP));
        plan.put("totalCarbs", Math.round(totalC));
        plan.put("totalFat", Math.round(totalF));

        String userId = mAuth.getCurrentUser().getUid();

        if (editDocId != null) {
            plan.put("updatedAt", System.currentTimeMillis());

            db.collection("users").document(userId)
                    .collection("nutritionPlans")
                    .document(editDocId)
                    .update(plan)
                    .addOnSuccessListener(v -> {
                        Toast.makeText(this, "Plan updated", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> Toast.makeText(this,
                            "Failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
        } else {
            plan.put("createdAt", System.currentTimeMillis());

            db.collection("users").document(userId)
                    .collection("nutritionPlans")
                    .add(plan)
                    .addOnSuccessListener(ref -> {
                        Toast.makeText(this, "Plan saved", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> Toast.makeText(this,
                            "Failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
        }
    }

    private double round1(double value) {
        return Math.round(value * 10.0) / 10.0;
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }
}