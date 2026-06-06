package com.example.onerep;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DaySelectionActivity extends AppCompatActivity {

    private LinearLayout tabsContainer, exercisesContainer;
    private ScrollView exercisesScroll;
    private TextView btnBack, tvDayTitle;

    private final Map<String, TextView> tabViews = new HashMap<>();
    private String activeTab = null;
    private String currentDay;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_day_selection);

        currentDay = getIntent().getStringExtra("day");
        if (currentDay == null) currentDay = "Monday";

        btnBack = findViewById(R.id.btnBack);
        tvDayTitle = findViewById(R.id.tvDayTitle);
        tabsContainer = findViewById(R.id.tabsContainer);
        exercisesContainer = findViewById(R.id.exercisesContainer);
        exercisesScroll = findViewById(R.id.exercisesScroll);

        tvDayTitle.setText(currentDay.toUpperCase());

        btnBack.setOnClickListener(v -> finish());

        buildTabs();
        selectTab("Chest");
    }

    private void buildTabs() {
        for (String groupName : ExerciseLibrary.EXERCISES.keySet()) {
            TextView tab = new TextView(this);
            tab.setText(groupName);
            tab.setTextSize(14);
            tab.setPadding(dp(20), dp(10), dp(20), dp(10));
            tab.setClickable(true);
            tab.setFocusable(true);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            params.setMargins(0, 0, dp(8), 0);
            tab.setLayoutParams(params);

            tab.setOnClickListener(v -> selectTab(groupName));

            tabsContainer.addView(tab);
            tabViews.put(groupName, tab);
        }
    }

    private void selectTab(String groupName) {
        activeTab = groupName;

        for (Map.Entry<String, TextView> entry : tabViews.entrySet()) {
            TextView tab = entry.getValue();

            if (entry.getKey().equals(groupName)) {
                tab.setBackgroundColor(0xFFFF6B1A);
                tab.setTextColor(0xFFFFFFFF);
                tab.setTypeface(null, android.graphics.Typeface.BOLD);
            } else {
                tab.setBackgroundColor(0xFFFFE0CC);
                tab.setTextColor(0xFF666666);
                tab.setTypeface(null, android.graphics.Typeface.NORMAL);
            }
        }

        renderExercises(ExerciseLibrary.EXERCISES.get(groupName));
    }

    private void renderExercises(List<String> exercises) {
        exercisesContainer.removeAllViews();

        if (exercises == null || exercises.isEmpty()) return;

        for (String exerciseName : exercises) {
            View card = LayoutInflater.from(this).inflate(R.layout.item_exercise, exercisesContainer, false);

            TextView tvName = card.findViewById(R.id.tvExerciseName);
            TextView tvMeta = card.findViewById(R.id.tvExerciseMeta);
            TextView btnAdd = card.findViewById(R.id.btnAdd);
            TextView btnEdit = card.findViewById(R.id.btnEdit);
            TextView btnDelete = card.findViewById(R.id.btnDelete);
            TextView tvArrow = card.findViewById(R.id.tvArrow);

            tvName.setText(exerciseName);

            int existingIndex = findExerciseIndex(exerciseName);

            if (existingIndex >= 0) {
                WorkoutDraft.DayExercise existingExercise =
                        WorkoutDraft.getInstance().days.get(currentDay).get(existingIndex);

                btnAdd.setVisibility(View.GONE);
                btnEdit.setVisibility(View.VISIBLE);
                btnDelete.setVisibility(View.VISIBLE);
                tvArrow.setVisibility(View.GONE);

                tvMeta.setVisibility(View.VISIBLE);
                tvMeta.setText(existingExercise.sets + "x" + existingExercise.reps);

                btnEdit.setOnClickListener(v -> showSetsRepsDialog(exerciseName, existingIndex));

                btnDelete.setOnClickListener(v -> confirmDeleteExercise(exerciseName, existingIndex));
            } else {
                btnAdd.setVisibility(View.VISIBLE);
                btnEdit.setVisibility(View.GONE);
                btnDelete.setVisibility(View.GONE);
                tvArrow.setVisibility(View.VISIBLE);

                tvMeta.setVisibility(View.GONE);

                btnAdd.setOnClickListener(v -> showSetsRepsDialog(exerciseName, -1));
            }

            tvName.setOnClickListener(v -> openDetail(exerciseName));
            card.setOnClickListener(v -> openDetail(exerciseName));

            exercisesContainer.addView(card);
        }

        exercisesScroll.scrollTo(0, 0);
    }

    private int findExerciseIndex(String exerciseName) {
        List<WorkoutDraft.DayExercise> dayList = WorkoutDraft.getInstance().days.get(currentDay);

        if (dayList == null) return -1;

        for (int i = 0; i < dayList.size(); i++) {
            WorkoutDraft.DayExercise ex = dayList.get(i);

            if (ex.name.equalsIgnoreCase(exerciseName)) {
                return i;
            }
        }

        return -1;
    }

    private void openDetail(String exerciseName) {
        Intent intent = new Intent(this, ExerciseDetailActivity.class);
        intent.putExtra("exerciseName", exerciseName);
        intent.putExtra("day", currentDay);
        startActivity(intent);
    }

    private void showSetsRepsDialog(String exerciseName, int editIndex) {
        boolean isEdit = editIndex >= 0;

        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(dp(24), dp(16), dp(24), dp(8));

        TextView lblSets = new TextView(this);
        lblSets.setText("Sets");
        lblSets.setTextSize(13);
        lblSets.setTextColor(0xFF666666);
        container.addView(lblSets);

        EditText etSets = new EditText(this);
        etSets.setHint("e.g. 4");
        etSets.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        etSets.setTextSize(16);
        container.addView(etSets);

        TextView lblReps = new TextView(this);
        lblReps.setText("Reps");
        lblReps.setTextSize(13);
        lblReps.setTextColor(0xFF666666);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(16);
        lblReps.setLayoutParams(lp);
        container.addView(lblReps);

        EditText etReps = new EditText(this);
        etReps.setHint("e.g. 10 or 6-8");
        etReps.setInputType(android.text.InputType.TYPE_CLASS_TEXT);
        etReps.setTextSize(16);
        container.addView(etReps);

        if (isEdit) {
            List<WorkoutDraft.DayExercise> dayList = WorkoutDraft.getInstance().days.get(currentDay);

            if (dayList != null && editIndex < dayList.size()) {
                WorkoutDraft.DayExercise existingExercise = dayList.get(editIndex);

                etSets.setText(String.valueOf(existingExercise.sets));
                etReps.setText(existingExercise.reps);
            }
        }

        new AlertDialog.Builder(this)
                .setTitle((isEdit ? "Edit " : "Add ") + exerciseName)
                .setView(container)
                .setPositiveButton(isEdit ? "Update" : "Add", (dialog, which) -> {
                    String setsStr = etSets.getText().toString().trim();
                    String repsStr = etReps.getText().toString().trim();

                    if (TextUtils.isEmpty(setsStr) || TextUtils.isEmpty(repsStr)) {
                        Toast.makeText(this, "Please fill both fields", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int sets;

                    try {
                        sets = Integer.parseInt(setsStr);
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Sets must be a number", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    List<WorkoutDraft.DayExercise> dayList =
                            WorkoutDraft.getInstance().days.get(currentDay);

                    if (dayList == null) return;

                    WorkoutDraft.DayExercise updatedExercise =
                            new WorkoutDraft.DayExercise(exerciseName, sets, repsStr);

                    if (isEdit) {
                        if (editIndex < dayList.size()) {
                            dayList.set(editIndex, updatedExercise);
                            Toast.makeText(this, "Exercise updated", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        if (findExerciseIndex(exerciseName) >= 0) {
                            Toast.makeText(this, "This exercise is already added", Toast.LENGTH_SHORT).show();
                            refreshCurrentTab();
                            return;
                        }

                        dayList.add(updatedExercise);
                        Toast.makeText(this, "Added to " + currentDay, Toast.LENGTH_SHORT).show();
                    }

                    refreshCurrentTab();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void confirmDeleteExercise(String exerciseName, int index) {
        new AlertDialog.Builder(this)
                .setTitle("Delete exercise")
                .setMessage("Remove " + exerciseName + " from " + currentDay + "?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    List<WorkoutDraft.DayExercise> dayList =
                            WorkoutDraft.getInstance().days.get(currentDay);

                    if (dayList != null && index >= 0 && index < dayList.size()) {
                        dayList.remove(index);
                        Toast.makeText(this, "Exercise deleted", Toast.LENGTH_SHORT).show();
                        refreshCurrentTab();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void refreshCurrentTab() {
        if (activeTab != null) {
            renderExercises(ExerciseLibrary.EXERCISES.get(activeTab));
        }
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }
}