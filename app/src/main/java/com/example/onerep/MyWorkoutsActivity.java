package com.example.onerep;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.List;
import java.util.Map;

public class MyWorkoutsActivity extends AppCompatActivity {

    private LinearLayout programsContainer;
    private TextView tvEmptyMessage, btnBack;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_workouts);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        btnBack = findViewById(R.id.btnBack);
        programsContainer = findViewById(R.id.programsContainer);
        tvEmptyMessage = findViewById(R.id.tvEmptyMessage);

        btnBack.setOnClickListener(v -> finish());
    }

    @Override
    protected void onStart() {
        super.onStart();
        loadPrograms();
    }

    private void loadPrograms() {
        programsContainer.removeAllViews();
        tvEmptyMessage.setVisibility(View.GONE);

        String userId = mAuth.getCurrentUser().getUid();
        db.collection("users").document(userId)
                .collection("workoutPrograms")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.isEmpty()) {
                        tvEmptyMessage.setVisibility(View.VISIBLE);
                        return;
                    }
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        addProgramCard(doc);
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(this,
                        "Load failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    @SuppressWarnings("unchecked")
    private void addProgramCard(DocumentSnapshot doc) {
        View card = LayoutInflater.from(this).inflate(R.layout.item_workout_program, programsContainer, false);

        TextView tvName = card.findViewById(R.id.tvProgramName);
        TextView tvType = card.findViewById(R.id.tvProgramType);
        TextView tvSummary = card.findViewById(R.id.tvProgramSummary);
        TextView tvExpandHint = card.findViewById(R.id.tvExpandHint);
        TextView btnEdit = card.findViewById(R.id.btnEdit);
        TextView btnDelete = card.findViewById(R.id.btnDelete);
        LinearLayout headerRow = card.findViewById(R.id.headerRow);
        LinearLayout daysBox = card.findViewById(R.id.daysBox);

        String name = doc.getString("name");
        String type = doc.getString("type");

        tvName.setText(name != null ? name : "Untitled");
        tvType.setText("ai".equals(type) ? "AI GENERATED" : "CUSTOM");

        Object daysObj = doc.get("days");
        int activeDayCount = 0;
        int totalExercises = 0;

        if (daysObj instanceof List) {
            List<Map<String, Object>> days = (List<Map<String, Object>>) daysObj;
            for (Map<String, Object> day : days) {
                Object exObj = day.get("exercises");
                if (exObj instanceof List) {
                    List<Map<String, Object>> exs = (List<Map<String, Object>>) exObj;
                    if (!exs.isEmpty()) {
                        activeDayCount++;
                        totalExercises += exs.size();
                    }
                    addDayView(day, daysBox);
                }
            }
        }

        tvSummary.setText(activeDayCount + (activeDayCount == 1 ? " day · " : " days · ")
                + totalExercises + (totalExercises == 1 ? " exercise" : " exercises"));

        headerRow.setOnClickListener(v -> {
            if (daysBox.getVisibility() == View.GONE) {
                daysBox.setVisibility(View.VISIBLE);
                tvExpandHint.setText("Tap to collapse ▲");
            } else {
                daysBox.setVisibility(View.GONE);
                tvExpandHint.setText("Tap to expand ▼");
            }
        });

        if ("ai".equals(type)) {
            btnEdit.setVisibility(View.GONE);
        } else {
            btnEdit.setOnClickListener(v -> openEditMode(doc));
        }
        btnDelete.setOnClickListener(v -> confirmDelete(doc.getId(), name, card));

        programsContainer.addView(card);
    }

    private void openEditMode(DocumentSnapshot doc) {
        String name = doc.getString("name");
        String type = doc.getString("type");
        Object daysObj = doc.get("days");

        WorkoutDraft.loadFromFirestore(name, daysObj);

        Intent intent = new Intent(this, CreateWorkoutActivity.class);
        intent.putExtra("editDocId", doc.getId());
        intent.putExtra("editType", type != null ? type : "custom");
        startActivity(intent);
    }

    @SuppressWarnings("unchecked")
    private void addDayView(Map<String, Object> day, LinearLayout daysBox) {
        Object exObj = day.get("exercises");
        if (!(exObj instanceof List)) return;
        List<Map<String, Object>> exs = (List<Map<String, Object>>) exObj;
        if (exs.isEmpty()) return;

        Object dayNameObj = day.get("name");
        String dayName = dayNameObj != null ? dayNameObj.toString() : "Day";

        TextView dayTitle = new TextView(this);
        dayTitle.setText(dayName);
        dayTitle.setTextColor(0xFF000000);
        dayTitle.setTextSize(14);
        dayTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        dayTitle.setPadding(0, dp(8), 0, dp(4));
        daysBox.addView(dayTitle);

        for (Map<String, Object> ex : exs) {
            TextView line = new TextView(this);
            Object exNameObj = ex.get("name");
            Object setsObj = ex.get("sets");
            Object repsObj = ex.get("reps");

            String exName = exNameObj != null ? exNameObj.toString() : "Exercise";
            int sets = setsObj instanceof Number ? ((Number) setsObj).intValue() : 0;
            String reps = repsObj != null ? repsObj.toString() : "0";

            line.setText("• " + exName + "  (" + sets + " x " + reps + ")");
            line.setTextColor(0xFF555555);
            line.setTextSize(13);
            line.setPadding(dp(8), dp(2), 0, dp(2));
            daysBox.addView(line);
        }
    }

    private void confirmDelete(String docId, String name, View card) {
        new AlertDialog.Builder(this)
                .setTitle("Delete program")
                .setMessage("Delete \"" + (name != null ? name : "this program") + "\"?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    String userId = mAuth.getCurrentUser().getUid();
                    db.collection("users").document(userId)
                            .collection("workoutPrograms")
                            .document(docId)
                            .delete()
                            .addOnSuccessListener(aVoid -> {
                                programsContainer.removeView(card);
                                Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show();
                                if (programsContainer.getChildCount() == 0) {
                                    tvEmptyMessage.setVisibility(View.VISIBLE);
                                }
                            })
                            .addOnFailureListener(e -> Toast.makeText(this,
                                    "Failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }
}