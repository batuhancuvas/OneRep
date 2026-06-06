package com.example.onerep;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CreateWorkoutActivity extends AppCompatActivity {

    private EditText etProgramName;
    private LinearLayout daysContainer;
    private Button btnSaveProgram;
    private TextView btnBack, tvHeaderTitle;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private String editDocId = null;
    private String editType = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_workout);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        btnBack = findViewById(R.id.btnBack);
        etProgramName = findViewById(R.id.etProgramName);
        daysContainer = findViewById(R.id.daysContainer);
        btnSaveProgram = findViewById(R.id.btnSaveProgram);
        tvHeaderTitle = findViewById(R.id.tvHeaderTitle);

        editDocId = getIntent().getStringExtra("editDocId");
        editType = getIntent().getStringExtra("editType");

        if (editDocId == null) {
            WorkoutDraft.reset();
        } else {
            if (tvHeaderTitle != null) {
                tvHeaderTitle.setText("Edit program");
            }
            etProgramName.setText(WorkoutDraft.getInstance().programName);
            btnSaveProgram.setText("UPDATE PROGRAM");
        }

        btnBack.setOnClickListener(v -> confirmExit());
        btnSaveProgram.setOnClickListener(v -> saveProgram());

        renderDays();
    }

    @Override
    protected void onResume() {
        super.onResume();
        renderDays();
    }

    private void renderDays() {
        daysContainer.removeAllViews();

        WorkoutDraft draft = WorkoutDraft.getInstance();

        for (String dayName : WorkoutDraft.DAY_ORDER) {
            View card = LayoutInflater.from(this).inflate(R.layout.item_day_card, daysContainer, false);

            TextView tvDayName = card.findViewById(R.id.tvDayName);
            TextView tvDayCount = card.findViewById(R.id.tvDayCount);
            TextView tvDaySummary = card.findViewById(R.id.tvDaySummary);

            List<WorkoutDraft.DayExercise> exercises = draft.days.get(dayName);
            int count = exercises != null ? exercises.size() : 0;

            tvDayName.setText(dayName);
            tvDayCount.setText(count + (count == 1 ? " exercise" : " exercises"));

            tvDaySummary.setSingleLine(false);
            tvDaySummary.setMaxLines(20);

            if (count == 0) {
                tvDaySummary.setText("Rest day · Tap to add exercises");
                tvDaySummary.setTextColor(0xFF888888);
            } else {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < exercises.size(); i++) {
                    WorkoutDraft.DayExercise ex = exercises.get(i);
                    if (i > 0) sb.append("\n");
                    sb.append(ex.name).append(" ").append(ex.sets).append("x").append(ex.reps);
                }
                tvDaySummary.setText(sb.toString());
                tvDaySummary.setTextColor(0xFF555555);
            }

            card.setOnClickListener(v -> {
                Intent intent = new Intent(this, DaySelectionActivity.class);
                intent.putExtra("day", dayName);
                startActivity(intent);
            });

            daysContainer.addView(card);
        }
    }

    private void saveProgram() {
        String name = etProgramName.getText().toString().trim();
        if (TextUtils.isEmpty(name)) {
            Toast.makeText(this, "Please enter a program name", Toast.LENGTH_SHORT).show();
            return;
        }

        WorkoutDraft draft = WorkoutDraft.getInstance();
        boolean hasAny = false;
        for (List<WorkoutDraft.DayExercise> list : draft.days.values()) {
            if (!list.isEmpty()) {
                hasAny = true;
                break;
            }
        }
        if (!hasAny) {
            Toast.makeText(this, "Add at least one exercise to any day", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> data = new HashMap<>();
        data.put("name", name);

        if (editDocId != null && editType != null) {
            data.put("type", editType);
        } else {
            data.put("type", "custom");
        }

        data.put("createdAt", System.currentTimeMillis());

        List<Map<String, Object>> daysList = new ArrayList<>();
        for (String dayName : WorkoutDraft.DAY_ORDER) {
            List<WorkoutDraft.DayExercise> exs = draft.days.get(dayName);
            Map<String, Object> dayData = new HashMap<>();
            dayData.put("name", dayName);

            List<Map<String, Object>> exList = new ArrayList<>();
            for (WorkoutDraft.DayExercise ex : exs) {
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

        if (editDocId != null) {
            db.collection("users").document(userId)
                    .collection("workoutPrograms")
                    .document(editDocId)
                    .set(data)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Program updated", Toast.LENGTH_SHORT).show();
                        WorkoutDraft.reset();
                        finish();
                    })
                    .addOnFailureListener(e -> Toast.makeText(this,
                            "Update failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
        } else {
            db.collection("users").document(userId)
                    .collection("workoutPrograms")
                    .add(data)
                    .addOnSuccessListener(ref -> {
                        Toast.makeText(this, "Program saved", Toast.LENGTH_SHORT).show();
                        WorkoutDraft.reset();
                        finish();
                    })
                    .addOnFailureListener(e -> Toast.makeText(this,
                            "Save failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
        }
    }

    private void confirmExit() {
        WorkoutDraft draft = WorkoutDraft.getInstance();
        boolean hasAny = false;
        for (List<WorkoutDraft.DayExercise> list : draft.days.values()) {
            if (!list.isEmpty()) {
                hasAny = true;
                break;
            }
        }

        if (!hasAny) {
            WorkoutDraft.reset();
            finish();
            return;
        }

        String title = editDocId != null ? "Discard changes?" : "Discard program?";
        String message = editDocId != null
                ? "Your changes will not be saved. Continue?"
                : "You have unsaved exercises. Discard them?";

        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("Discard", (d, w) -> {
                    WorkoutDraft.reset();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}