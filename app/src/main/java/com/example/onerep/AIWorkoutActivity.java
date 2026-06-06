package com.example.onerep;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AIWorkoutActivity extends AppCompatActivity {

    private LinearLayout daysSelector, musclesSelector, loadingBox, daysContainer;
    private ScrollView formBox, resultsBox;
    private Button btnGenerate, btnSaveProgram;
    private TextView btnBack, tvLoadingStatus;
    private EditText etProgramName;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private int selectedDays = 4;
    private final Map<String, Boolean> selectedMuscles = new LinkedHashMap<>();
    private final Map<Integer, TextView> dayChips = new HashMap<>();
    private final Map<String, TextView> muscleChips = new HashMap<>();

    private List<DayPlan> currentProgram;
    private List<String> dayNames;

    private static final List<String> MUSCLES = Arrays.asList(
            "Chest", "Back", "Shoulders", "Legs", "Biceps", "Triceps", "Abs");

    private static final Map<String, MuscleInfo> MUSCLE_DATA = new HashMap<String, MuscleInfo>() {{
        put("Chest", new MuscleInfo(14, Arrays.asList(
                new Ex("Bench Press", "8-10"),
                new Ex("Incline Dumbbell Press", "8-10"),
                new Ex("Cable Fly", "12-15"))));
        put("Shoulders", new MuscleInfo(15, Arrays.asList(
                new Ex("Machine Shoulder Press", "8-10"),
                new Ex("Lateral Raise", "12-15"),
                new Ex("Rear Delt Fly", "12-15"))));
        put("Back", new MuscleInfo(18, Arrays.asList(
                new Ex("Lat Pulldown", "8-10"),
                new Ex("Chest Supported Row", "8-10"),
                new Ex("Seated Cable Row", "12-15"),
                new Ex("Cable Pullover", "12-15"))));
        put("Legs", new MuscleInfo(20, Arrays.asList(
                new Ex("Barbell Squat", "8-10"),
                new Ex("Leg Extension", "8-10"),
                new Ex("Lying Leg Curl", "8-10"),
                new Ex("Hip Thrust", "8-10"))));
        put("Biceps", new MuscleInfo(10, Arrays.asList(
                new Ex("Preacher Curl", "8-10"),
                new Ex("Cable Curl", "8-10"))));
        put("Triceps", new MuscleInfo(10, Arrays.asList(
                new Ex("EZ Bar Triceps Extension", "8-10"),
                new Ex("Cable Triceps Pushdown", "8-10"))));
        put("Abs", new MuscleInfo(12, Arrays.asList(
                new Ex("Crunch", "12-15"),
                new Ex("Leg Raise", "12-15"))));
    }};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_aiworkout);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        btnBack = findViewById(R.id.btnBack);
        daysSelector = findViewById(R.id.daysSelector);
        musclesSelector = findViewById(R.id.musclesSelector);
        formBox = findViewById(R.id.formBox);
        loadingBox = findViewById(R.id.loadingBox);
        resultsBox = findViewById(R.id.resultsBox);
        daysContainer = findViewById(R.id.daysContainer);
        btnGenerate = findViewById(R.id.btnGenerate);
        btnSaveProgram = findViewById(R.id.btnSaveProgram);
        tvLoadingStatus = findViewById(R.id.tvLoadingStatus);
        etProgramName = findViewById(R.id.etProgramName);

        Button btnRegen = findViewById(R.id.btnRegenerate);
        if (btnRegen != null) btnRegen.setVisibility(View.GONE);

        for (String m : MUSCLES) selectedMuscles.put(m, true);

        buildDaysSelector();
        buildMusclesSelector();

        btnBack.setOnClickListener(v -> finish());
        btnGenerate.setOnClickListener(v -> generateProgram());
        btnSaveProgram.setOnClickListener(v -> saveProgram());
    }

    private void buildDaysSelector() {
        for (int day = 3; day <= 6; day++) {
            final int dayValue = day;
            TextView chip = new TextView(this);
            chip.setText(String.valueOf(day));
            chip.setTextSize(16);
            chip.setTypeface(null, android.graphics.Typeface.BOLD);
            chip.setGravity(android.view.Gravity.CENTER);
            chip.setPadding(dp(20), dp(14), dp(20), dp(14));
            chip.setClickable(true);
            chip.setFocusable(true);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            params.setMargins(dp(4), 0, dp(4), 0);
            chip.setLayoutParams(params);

            chip.setOnClickListener(v -> {
                selectedDays = dayValue;
                refreshDayChips();
            });

            dayChips.put(day, chip);
            daysSelector.addView(chip);
        }
        refreshDayChips();
    }

    private void refreshDayChips() {
        for (Map.Entry<Integer, TextView> entry : dayChips.entrySet()) {
            TextView chip = entry.getValue();
            if (entry.getKey() == selectedDays) {
                chip.setBackgroundColor(0xFFFF6B1A);
                chip.setTextColor(0xFFFFFFFF);
            } else {
                chip.setBackgroundColor(0xFFFFE0CC);
                chip.setTextColor(0xFF666666);
            }
        }
    }

    private void buildMusclesSelector() {
        for (String muscle : MUSCLES) {
            final String m = muscle;
            TextView chip = new TextView(this);
            chip.setText(muscle);
            chip.setTextSize(15);
            chip.setTypeface(null, android.graphics.Typeface.BOLD);
            chip.setPadding(dp(18), dp(14), dp(18), dp(14));
            chip.setClickable(true);
            chip.setFocusable(true);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            params.setMargins(0, 0, 0, dp(8));
            chip.setLayoutParams(params);

            chip.setOnClickListener(v -> {
                boolean current = selectedMuscles.get(m);
                selectedMuscles.put(m, !current);
                refreshMuscleChips();
            });

            muscleChips.put(muscle, chip);
            musclesSelector.addView(chip);
        }
        refreshMuscleChips();
    }

    private void refreshMuscleChips() {
        for (Map.Entry<String, TextView> entry : muscleChips.entrySet()) {
            TextView chip = entry.getValue();
            if (selectedMuscles.get(entry.getKey())) {
                chip.setBackgroundColor(0xFFFF6B1A);
                chip.setTextColor(0xFFFFFFFF);
                chip.setText("✓ " + entry.getKey());
            } else {
                chip.setBackgroundColor(0xFFFFE0CC);
                chip.setTextColor(0xFF666666);
                chip.setText(entry.getKey());
            }
        }
    }

    private void generateProgram() {
        List<String> chosenMuscles = new ArrayList<>();
        for (Map.Entry<String, Boolean> entry : selectedMuscles.entrySet()) {
            if (entry.getValue()) chosenMuscles.add(entry.getKey());
        }

        if (chosenMuscles.isEmpty()) {
            Toast.makeText(this, "Please select at least one muscle group", Toast.LENGTH_SHORT).show();
            return;
        }

        showLoading();

        currentProgram = buildProgramAlgorithm(selectedDays, chosenMuscles);
        fetchDayNamesFromAI(selectedDays, currentProgram);
    }

    private List<DayPlan> buildProgramAlgorithm(int days, List<String> chosenMuscles) {
        List<List<String>> split = decideSplit(days, chosenMuscles);

        Map<String, Integer> muscleDayCount = new HashMap<>();
        for (List<String> dayMuscles : split) {
            for (String m : dayMuscles) {
                muscleDayCount.merge(m, 1, Integer::sum);
            }
        }

        List<DayPlan> program = new ArrayList<>();
        Map<String, Integer> muscleVisitCount = new HashMap<>();

        for (List<String> dayMuscles : split) {
            DayPlan day = new DayPlan();
            for (String muscle : dayMuscles) {
                MuscleInfo info = MUSCLE_DATA.get(muscle);
                if (info == null) continue;

                int totalDays = muscleDayCount.get(muscle);
                int currentVisit = muscleVisitCount.getOrDefault(muscle, 0);
                muscleVisitCount.put(muscle, currentVisit + 1);

                int setsThisDay = info.weeklySets / totalDays;
                int remainder = info.weeklySets % totalDays;
                if (currentVisit < remainder) setsThisDay++;

                List<ExerciseSet> exForDay = distributeSetsToExercises(info.exercises, setsThisDay);
                day.exercises.addAll(exForDay);
            }
            program.add(day);
        }

        return program;
    }


    private List<List<String>> decideSplit(int days, List<String> chosen) {
        boolean hasChest = chosen.contains("Chest");
        boolean hasShoulders = chosen.contains("Shoulders");
        boolean hasTriceps = chosen.contains("Triceps");
        boolean hasBack = chosen.contains("Back");
        boolean hasBiceps = chosen.contains("Biceps");
        boolean hasLegs = chosen.contains("Legs");
        boolean hasAbs = chosen.contains("Abs");

        List<String> push = new ArrayList<>();
        if (hasChest) push.add("Chest");
        if (hasShoulders) push.add("Shoulders");
        if (hasTriceps) push.add("Triceps");

        List<String> pull = new ArrayList<>();
        if (hasBack) pull.add("Back");
        if (hasBiceps) pull.add("Biceps");

        List<String> legs = new ArrayList<>();
        if (hasLegs) legs.add("Legs");

        boolean hasPushGroup = !push.isEmpty();
        boolean hasPullGroup = !pull.isEmpty();
        boolean hasLegsGroup = hasLegs;

        int mainCount = (hasPushGroup ? 1 : 0) + (hasPullGroup ? 1 : 0) + (hasLegsGroup ? 1 : 0);

        List<List<String>> split = new ArrayList<>();

        if (mainCount == 0) {
            for (int i = 0; i < days; i++) split.add(new ArrayList<>(Arrays.asList("Abs")));
            return split;
        }

        if (mainCount == 3) {
            if (days == 3) {
                split.add(new ArrayList<>(push));
                split.add(new ArrayList<>(pull));
                split.add(new ArrayList<>(legs));
            } else if (days == 4) {
                List<String> day1 = new ArrayList<>();
                if (hasChest) day1.add("Chest");
                if (hasTriceps) day1.add("Triceps");

                List<String> day2 = new ArrayList<>();
                if (hasBack) day2.add("Back");
                if (hasBiceps) day2.add("Biceps");

                List<String> day3 = new ArrayList<>(legs);

                List<String> day4 = new ArrayList<>();
                if (hasShoulders) day4.add("Shoulders");

                if (day1.isEmpty()) {
                    if (!day4.isEmpty()) {
                        day1 = new ArrayList<>(day4);
                        day4 = new ArrayList<>();
                    } else {
                        day1 = new ArrayList<>(push);
                    }
                }
                if (day2.isEmpty()) day2 = new ArrayList<>(pull);
                if (day4.isEmpty()) {
                    day4 = !push.isEmpty() ? new ArrayList<>(push) : new ArrayList<>(pull);
                }

                split.add(day1);
                split.add(day2);
                split.add(day3);
                split.add(day4);
            } else if (days == 5) {
                if (hasChest && hasShoulders && hasTriceps && hasBack && hasBiceps && hasLegs) {
                    split.add(new ArrayList<>(Arrays.asList("Chest")));
                    split.add(new ArrayList<>(Arrays.asList("Back")));
                    split.add(new ArrayList<>(Arrays.asList("Legs")));
                    split.add(new ArrayList<>(Arrays.asList("Shoulders")));
                    split.add(new ArrayList<>(Arrays.asList("Biceps", "Triceps")));
                } else {
                    split.add(new ArrayList<>(push));
                    split.add(new ArrayList<>(pull));
                    split.add(new ArrayList<>(legs));
                    split.add(new ArrayList<>(push));
                    split.add(new ArrayList<>(pull));
                }
            } else if (days == 6) {
                split.add(new ArrayList<>(push));
                split.add(new ArrayList<>(pull));
                split.add(new ArrayList<>(legs));
                split.add(new ArrayList<>(push));
                split.add(new ArrayList<>(pull));
                split.add(new ArrayList<>(legs));
            }
        }
        else if (mainCount == 2) {
            List<List<String>> groups = new ArrayList<>();
            if (hasPushGroup) groups.add(push);
            if (hasPullGroup) groups.add(pull);
            if (hasLegsGroup) groups.add(legs);

            List<String> g1 = groups.get(0);
            List<String> g2 = groups.get(1);

            for (int i = 0; i < days; i++) {
                split.add(new ArrayList<>(i % 2 == 0 ? g1 : g2));
            }
        }
        else if (mainCount == 1) {
            List<String> base = hasPushGroup ? push : (hasPullGroup ? pull : legs);
            for (int i = 0; i < days; i++) {
                split.add(new ArrayList<>(base));
            }
        }

        if (hasAbs) {
            int[] targetIndices;
            if (days == 3) targetIndices = new int[]{0, 2};
            else if (days == 4) targetIndices = new int[]{0, 2};
            else if (days == 5) targetIndices = new int[]{0, 2, 4};
            else targetIndices = new int[]{0, 2, 4};

            for (int idx : targetIndices) {
                if (idx < split.size() && !split.get(idx).contains("Abs")) {
                    split.get(idx).add("Abs");
                }
            }
        }

        return split;
    }


    private List<ExerciseSet> distributeSetsToExercises(List<Ex> exercises, int totalSets) {
        List<ExerciseSet> result = new ArrayList<>();
        int numEx = exercises.size();
        if (totalSets <= 0) return result;

        int base = totalSets / numEx;
        int remainder = totalSets % numEx;

        for (int i = 0; i < numEx; i++) {
            int sets = base;
            if (i < remainder) sets++;
            if (sets > 0) {
                result.add(new ExerciseSet(exercises.get(i).name, sets, exercises.get(i).reps));
            }
        }
        return result;
    }


    private void fetchDayNamesFromAI(int days, List<DayPlan> program) {
        StringBuilder summary = new StringBuilder();
        for (int i = 0; i < program.size(); i++) {
            summary.append("Day ").append(i + 1).append(": ");
            List<String> muscles = new ArrayList<>();
            for (ExerciseSet ex : program.get(i).exercises) {
                String muscle = findMuscleForExercise(ex.name);
                if (muscle != null && !muscles.contains(muscle)) {
                    muscles.add(muscle);
                }
            }
            summary.append(String.join(", ", muscles)).append("\n");
        }

        String prompt = "I have a " + days + "-day workout split. Give me a short professional name " +
                "for each day based on the muscle groups (e.g. 'Push Day', 'Pull Day', 'Leg Day', " +
                "'Chest & Triceps', 'Upper Body', 'Arm Day').\n\n" +
                "Program:\n" + summary.toString() + "\n" +
                "Return ONLY valid JSON, no markdown:\n" +
                "{\n  \"names\": [\"Push Day\", \"Pull Day\", \"Leg Day\"]\n}\n" +
                "Generate exactly " + days + " names in order. Keep each name SHORT (2-3 words max).";

        GeminiApiService api = RetrofitClient.getGeminiClient().create(GeminiApiService.class);
        GeminiRequest request = GeminiRequest.fromPrompt(prompt);

        api.generate(RetrofitClient.GEMINI_API_KEY, request)
                .enqueue(new Callback<GeminiResponse>() {
                    @Override
                    public void onResponse(@NonNull Call<GeminiResponse> call,
                                           @NonNull Response<GeminiResponse> response) {
                        dayNames = new ArrayList<>();
                        if (response.isSuccessful() && response.body() != null) {
                            String json = response.body().getText();
                            if (json != null) {
                                try {
                                    JsonElement root = JsonParser.parseString(json);
                                    JsonArray names = root.getAsJsonObject().getAsJsonArray("names");
                                    for (int i = 0; i < names.size(); i++) {
                                        dayNames.add(names.get(i).getAsString());
                                    }
                                } catch (Exception ignored) {}
                            }
                        }
                        while (dayNames.size() < program.size()) {
                            dayNames.add("Day " + (dayNames.size() + 1));
                        }
                        renderProgram();
                        showResults();
                    }

                    @Override
                    public void onFailure(@NonNull Call<GeminiResponse> call, @NonNull Throwable t) {
                        dayNames = new ArrayList<>();
                        for (int i = 0; i < program.size(); i++) {
                            dayNames.add("Day " + (i + 1));
                        }
                        renderProgram();
                        showResults();
                    }
                });
    }

    private String findMuscleForExercise(String exName) {
        for (Map.Entry<String, MuscleInfo> entry : MUSCLE_DATA.entrySet()) {
            for (Ex ex : entry.getValue().exercises) {
                if (ex.name.equals(exName)) return entry.getKey();
            }
        }
        return null;
    }

    private void renderProgram() {
        daysContainer.removeAllViews();
        for (int i = 0; i < currentProgram.size(); i++) {
            DayPlan day = currentProgram.get(i);
            String dayName = i < dayNames.size() ? dayNames.get(i) : "Day " + (i + 1);
            addDayCard("Day " + (i + 1) + " — " + dayName, day);
        }
    }

    private void addDayCard(String title, DayPlan day) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundColor(0xFFFFE0CC);
        card.setPadding(dp(16), dp(16), dp(16), dp(16));

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        cardParams.bottomMargin = dp(12);
        card.setLayoutParams(cardParams);

        TextView dayTitle = new TextView(this);
        dayTitle.setText(title);
        dayTitle.setTextColor(0xFF000000);
        dayTitle.setTextSize(18);
        dayTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        dayTitle.setPadding(0, 0, 0, dp(8));
        card.addView(dayTitle);

        if (day.exercises.isEmpty()) {
            TextView rest = new TextView(this);
            rest.setText("Rest day");
            rest.setTextColor(0xFF888888);
            rest.setTextSize(13);
            card.addView(rest);
        } else {
            for (ExerciseSet ex : day.exercises) {
                TextView line = new TextView(this);
                line.setText("• " + ex.name + "  (" + ex.sets + " x " + ex.reps + ")");
                line.setTextColor(0xFF555555);
                line.setTextSize(14);
                line.setPadding(dp(4), dp(3), 0, dp(3));
                card.addView(line);
            }
        }

        daysContainer.addView(card);
    }

    private void saveProgram() {
        String name = etProgramName.getText().toString().trim();
        if (TextUtils.isEmpty(name)) {
            Toast.makeText(this, "Please enter a program name", Toast.LENGTH_SHORT).show();
            return;
        }

        if (currentProgram == null || currentProgram.isEmpty()) {
            Toast.makeText(this, "No program to save", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> data = new HashMap<>();
        data.put("name", name);
        data.put("type", "ai");
        data.put("createdAt", System.currentTimeMillis());

        List<Map<String, Object>> daysList = new ArrayList<>();
        for (int i = 0; i < currentProgram.size(); i++) {
            DayPlan day = currentProgram.get(i);
            Map<String, Object> dayData = new HashMap<>();
            String dayLabel = i < dayNames.size() ? dayNames.get(i) : "Day " + (i + 1);
            dayData.put("name", "Day " + (i + 1) + " — " + dayLabel);

            List<Map<String, Object>> exList = new ArrayList<>();
            for (ExerciseSet ex : day.exercises) {
                Map<String, Object> exMap = new HashMap<>();
                exMap.put("name", ex.name);
                exMap.put("sets", ex.sets);
                exMap.put("reps", ex.reps);
                exList.add(exMap);
            }
            dayData.put("exercises", exList);
            daysList.add(dayData);
        }
        data.put("days", daysList);

        String userId = mAuth.getCurrentUser().getUid();
        db.collection("users").document(userId)
                .collection("workoutPrograms")
                .add(data)
                .addOnSuccessListener(ref -> {
                    Toast.makeText(this, "Program saved", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> Toast.makeText(this,
                        "Save failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void showLoading() {
        formBox.setVisibility(View.GONE);
        resultsBox.setVisibility(View.GONE);
        loadingBox.setVisibility(View.VISIBLE);
        tvLoadingStatus.setText("AI is building your program...");
    }

    private void showResults() {
        formBox.setVisibility(View.GONE);
        loadingBox.setVisibility(View.GONE);
        resultsBox.setVisibility(View.VISIBLE);
    }

    private void showError(String msg) {
        loadingBox.setVisibility(View.GONE);
        formBox.setVisibility(View.VISIBLE);
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    static class Ex {
        String name;
        String reps;
        Ex(String name, String reps) {
            this.name = name;
            this.reps = reps;
        }
    }

    static class MuscleInfo {
        int weeklySets;
        List<Ex> exercises;
        MuscleInfo(int weeklySets, List<Ex> exercises) {
            this.weeklySets = weeklySets;
            this.exercises = exercises;
        }
    }

    static class ExerciseSet {
        String name;
        int sets;
        String reps;
        ExerciseSet(String name, int sets, String reps) {
            this.name = name;
            this.sets = sets;
            this.reps = reps;
        }
    }

    static class DayPlan {
        List<ExerciseSet> exercises = new ArrayList<>();
    }
}