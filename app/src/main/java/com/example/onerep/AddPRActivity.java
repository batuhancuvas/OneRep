package com.example.onerep;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AddPRActivity extends AppCompatActivity {

    private LinearLayout tabsContainer, exercisesList;
    private String currentMuscle = "Chest";
    private final Map<String, TextView> tabViews = new LinkedHashMap<>();

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_pr);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        TextView btnBack = findViewById(R.id.btnBack);
        tabsContainer = findViewById(R.id.tabsContainer);
        exercisesList = findViewById(R.id.exercisesList);

        btnBack.setOnClickListener(v -> finish());

        buildTabs();
        renderExercises();
    }

    private void buildTabs() {
        HorizontalScrollView scroll = new HorizontalScrollView(this);
        scroll.setHorizontalScrollBarEnabled(false);
        LinearLayout tabRow = new LinearLayout(this);
        tabRow.setOrientation(LinearLayout.HORIZONTAL);

        for (String muscle : ExerciseLibrary.EXERCISES.keySet()) {
            final String m = muscle;
            TextView tab = new TextView(this);
            tab.setText(muscle);
            tab.setTextSize(14);
            tab.setTypeface(null, android.graphics.Typeface.BOLD);
            tab.setPadding(dp(18), dp(10), dp(18), dp(10));
            tab.setClickable(true);
            tab.setFocusable(true);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            params.setMargins(0, 0, dp(8), 0);
            tab.setLayoutParams(params);

            tab.setOnClickListener(v -> {
                currentMuscle = m;
                refreshTabs();
                renderExercises();
            });

            tabViews.put(muscle, tab);
            tabRow.addView(tab);
        }
        scroll.addView(tabRow);
        tabsContainer.addView(scroll);
        refreshTabs();
    }

    private void refreshTabs() {
        for (Map.Entry<String, TextView> e : tabViews.entrySet()) {
            TextView tab = e.getValue();
            if (e.getKey().equals(currentMuscle)) {
                tab.setBackgroundColor(0xFFFF6B1A);
                tab.setTextColor(0xFFFFFFFF);
            } else {
                tab.setBackgroundColor(0xFFFFE0CC);
                tab.setTextColor(0xFF666666);
            }
        }
    }

    private void renderExercises() {
        exercisesList.removeAllViews();
        List<String> exercises = ExerciseLibrary.EXERCISES.get(currentMuscle);
        if (exercises == null) return;

        for (String exName : exercises) {
            final String name = exName;
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setBackgroundColor(0xFFFFE0CC);
            row.setPadding(dp(16), dp(14), dp(16), dp(14));
            row.setGravity(android.view.Gravity.CENTER_VERTICAL);

            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            rowParams.bottomMargin = dp(8);
            row.setLayoutParams(rowParams);

            TextView tvName = new TextView(this);
            tvName.setText(exName);
            tvName.setTextColor(0xFF000000);
            tvName.setTextSize(15);
            tvName.setTypeface(null, android.graphics.Typeface.BOLD);
            LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            tvName.setLayoutParams(nameParams);
            row.addView(tvName);

            TextView btnAdd = new TextView(this);
            btnAdd.setText("+");
            btnAdd.setTextColor(0xFFFFFFFF);
            btnAdd.setTextSize(26);
            btnAdd.setTypeface(null, android.graphics.Typeface.BOLD);
            btnAdd.setGravity(android.view.Gravity.CENTER);
            btnAdd.setBackgroundColor(0xFFFF6B1A);
            btnAdd.setPadding(dp(20), dp(4), dp(20), dp(4));
            btnAdd.setClickable(true);
            btnAdd.setFocusable(true);
            btnAdd.setOnClickListener(v -> showPrDialog(name));
            row.addView(btnAdd);

            exercisesList.addView(row);
        }
    }

    private void showPrDialog(String exerciseName) {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(dp(24), dp(16), dp(24), dp(8));


        TextView lblDate = new TextView(this);
        lblDate.setText("Date");
        lblDate.setTextSize(13);
        lblDate.setTextColor(0xFF666666);
        container.addView(lblDate);

        final Calendar cal = Calendar.getInstance();
        final SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM yyyy", Locale.ENGLISH);

        TextView tvDate = new TextView(this);
        tvDate.setText(sdf.format(cal.getTime()));
        tvDate.setTextSize(16);
        tvDate.setTextColor(0xFF000000);
        tvDate.setPadding(dp(12), dp(14), dp(12), dp(14));
        tvDate.setBackgroundColor(0xFFFFE0CC);
        tvDate.setClickable(true);
        tvDate.setFocusable(true);
        tvDate.setOnClickListener(v -> {
            DatePickerDialog dpd = new DatePickerDialog(this,
                    (view, year, month, day) -> {
                        cal.set(year, month, day);
                        tvDate.setText(sdf.format(cal.getTime()));
                    },
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH),
                    cal.get(Calendar.DAY_OF_MONTH));
            dpd.show();
        });
        container.addView(tvDate);


        TextView lblWeight = new TextView(this);
        lblWeight.setText("Weight (kg)");
        lblWeight.setTextSize(13);
        lblWeight.setTextColor(0xFF666666);
        LinearLayout.LayoutParams marginTop = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        marginTop.topMargin = dp(14);
        lblWeight.setLayoutParams(marginTop);
        container.addView(lblWeight);

        EditText etWeight = new EditText(this);
        etWeight.setHint("e.g. 80");
        etWeight.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        etWeight.setTextSize(16);
        container.addView(etWeight);


        TextView lblReps = new TextView(this);
        lblReps.setText("Reps");
        lblReps.setTextSize(13);
        lblReps.setTextColor(0xFF666666);
        LinearLayout.LayoutParams marginTop2 = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        marginTop2.topMargin = dp(14);
        lblReps.setLayoutParams(marginTop2);
        container.addView(lblReps);

        EditText etReps = new EditText(this);
        etReps.setHint("e.g. 8");
        etReps.setInputType(InputType.TYPE_CLASS_NUMBER);
        etReps.setTextSize(16);
        container.addView(etReps);


        TextView lblRir = new TextView(this);
        lblRir.setText("RIR (Reps in Reserve)");
        lblRir.setTextSize(13);
        lblRir.setTextColor(0xFF666666);
        LinearLayout.LayoutParams marginTop3 = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        marginTop3.topMargin = dp(14);
        lblRir.setLayoutParams(marginTop3);
        container.addView(lblRir);

        LinearLayout rirRow = new LinearLayout(this);
        rirRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rirRowParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rirRowParams.topMargin = dp(6);
        rirRow.setLayoutParams(rirRowParams);

        final String[] rirOptions = {"0.5", "1", "1.5", "2"};
        final String[] selectedRir = {"1"};
        final TextView[] rirChips = new TextView[4];

        for (int i = 0; i < rirOptions.length; i++) {
            final String val = rirOptions[i];
            final int idx = i;
            TextView chip = new TextView(this);
            chip.setText(val);
            chip.setTextSize(15);
            chip.setTypeface(null, android.graphics.Typeface.BOLD);
            chip.setGravity(android.view.Gravity.CENTER);
            chip.setPadding(0, dp(12), 0, dp(12));
            chip.setClickable(true);
            chip.setFocusable(true);

            LinearLayout.LayoutParams chipParams = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            chipParams.setMargins(i == 0 ? 0 : dp(4), 0, 0, 0);
            chip.setLayoutParams(chipParams);

            chip.setOnClickListener(v -> {
                selectedRir[0] = val;
                refreshRirChips(rirChips, rirOptions, selectedRir[0]);
            });

            rirChips[i] = chip;
            rirRow.addView(chip);
        }
        refreshRirChips(rirChips, rirOptions, selectedRir[0]);
        container.addView(rirRow);

        new AlertDialog.Builder(this)
                .setTitle("Add PR: " + exerciseName)
                .setView(container)
                .setPositiveButton("SAVE", (dialog, which) -> {
                    String wStr = etWeight.getText().toString().trim();
                    String rStr = etReps.getText().toString().trim();

                    if (TextUtils.isEmpty(wStr) || TextUtils.isEmpty(rStr)) {
                        Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    double weight = Double.parseDouble(wStr);
                    int reps = Integer.parseInt(rStr);

                    savePr(exerciseName, cal.getTime(), weight, reps, selectedRir[0]);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void refreshRirChips(TextView[] chips, String[] options, String selected) {
        for (int i = 0; i < chips.length; i++) {
            if (options[i].equals(selected)) {
                chips[i].setBackgroundColor(0xFFFF6B1A);
                chips[i].setTextColor(0xFFFFFFFF);
            } else {
                chips[i].setBackgroundColor(0xFFFFE0CC);
                chips[i].setTextColor(0xFF666666);
            }
        }
    }

    private void savePr(String exerciseName, Date date, double weight, int reps, String rir) {
        if (mAuth.getCurrentUser() == null) return;

        Map<String, Object> data = new HashMap<>();
        data.put("exerciseName", exerciseName);
        data.put("date", date.getTime());
        data.put("weight", weight);
        data.put("reps", reps);
        data.put("rir", rir);
        data.put("createdAt", System.currentTimeMillis());

        String userId = mAuth.getCurrentUser().getUid();
        db.collection("users").document(userId)
                .collection("prRecords")
                .add(data)
                .addOnSuccessListener(ref -> {
                    Toast.makeText(this, "PR saved", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> Toast.makeText(this,
                        "Save failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }
}