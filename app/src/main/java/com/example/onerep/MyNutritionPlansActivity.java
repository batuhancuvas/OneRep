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

public class MyNutritionPlansActivity extends AppCompatActivity {

    private LinearLayout plansContainer;
    private TextView tvEmptyMessage, btnBack;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_nutrition_plans);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        btnBack = findViewById(R.id.btnBack);
        plansContainer = findViewById(R.id.plansContainer);
        tvEmptyMessage = findViewById(R.id.tvEmptyMessage);

        btnBack.setOnClickListener(v -> finish());
    }

    @Override
    protected void onStart() {
        super.onStart();
        loadPlans();
    }

    private void loadPlans() {
        plansContainer.removeAllViews();
        tvEmptyMessage.setVisibility(View.GONE);

        String userId = mAuth.getCurrentUser().getUid();
        db.collection("users").document(userId)
                .collection("nutritionPlans")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.isEmpty()) {
                        tvEmptyMessage.setVisibility(View.VISIBLE);
                        return;
                    }
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        addPlanCard(doc);
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(this,
                        "Load failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    @SuppressWarnings("unchecked")
    private void addPlanCard(DocumentSnapshot doc) {
        View card = LayoutInflater.from(this).inflate(R.layout.item_nutrition_plan, plansContainer, false);

        TextView tvName = card.findViewById(R.id.tvPlanName);
        TextView tvType = card.findViewById(R.id.tvPlanType);
        TextView tvSummary = card.findViewById(R.id.tvPlanSummary);
        TextView tvExpandHint = card.findViewById(R.id.tvExpandHint);
        TextView btnEdit = card.findViewById(R.id.btnEdit);
        TextView btnDelete = card.findViewById(R.id.btnDelete);
        LinearLayout headerRow = card.findViewById(R.id.headerRow);
        LinearLayout mealsBox = card.findViewById(R.id.mealsBox);

        String name = doc.getString("name");
        String type = doc.getString("type");
        Long totalCal = doc.getLong("totalCalories");
        Long totalP = doc.getLong("totalProtein");
        Long totalC = doc.getLong("totalCarbs");
        Long totalF = doc.getLong("totalFat");

        tvName.setText(name != null ? name : "Untitled");
        tvType.setText("ai".equals(type) ? "AI GENERATED" : "CUSTOM");

        StringBuilder summary = new StringBuilder();
        if (totalCal != null) summary.append(totalCal).append(" kcal");
        if (totalP != null) summary.append(" · P:").append(totalP).append("g");
        if (totalC != null) summary.append(" · C:").append(totalC).append("g");
        if (totalF != null) summary.append(" · F:").append(totalF).append("g");
        tvSummary.setText(summary.toString());

        Object mealsObj = doc.get("meals");
        if (mealsObj instanceof List) {
            List<Map<String, Object>> meals = (List<Map<String, Object>>) mealsObj;
            for (Map<String, Object> meal : meals) {
                addMealView(meal, mealsBox);
            }
        }

        headerRow.setOnClickListener(v -> {
            if (mealsBox.getVisibility() == View.GONE) {
                mealsBox.setVisibility(View.VISIBLE);
                tvExpandHint.setText("Tap to collapse ▲");
            } else {
                mealsBox.setVisibility(View.GONE);
                tvExpandHint.setText("Tap to expand ▼");
            }
        });

        btnEdit.setOnClickListener(v -> openEditMode(doc));
        btnDelete.setOnClickListener(v -> confirmDelete(doc.getId(), name, card));

        plansContainer.addView(card);
    }

    @SuppressWarnings("unchecked")
    private void addMealView(Map<String, Object> meal, LinearLayout mealsBox) {
        Object foodsObj = meal.get("foods");
        if (!(foodsObj instanceof List)) return;
        List<Map<String, Object>> foods = (List<Map<String, Object>>) foodsObj;
        if (foods.isEmpty()) return;

        Object mealNameObj = meal.get("name");
        String mealName = mealNameObj != null ? mealNameObj.toString() : "Meal";

        TextView title = new TextView(this);
        title.setText(mealName);
        title.setTextColor(0xFF000000);
        title.setTextSize(14);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setPadding(0, dp(8), 0, dp(4));
        mealsBox.addView(title);

        for (Map<String, Object> food : foods) {
            TextView line = new TextView(this);
            Object nameObj = food.get("name");
            Object gramsObj = food.get("grams");
            Object calObj = food.get("calories");

            String foodName = nameObj != null ? nameObj.toString() : "Food";
            String grams = gramsObj instanceof Number ?
                    String.valueOf(((Number) gramsObj).intValue()) : "0";
            String cal = calObj instanceof Number ?
                    String.valueOf(((Number) calObj).intValue()) : "0";

            line.setText("• " + foodName + "  (" + grams + "g · " + cal + " kcal)");
            line.setTextColor(0xFF555555);
            line.setTextSize(13);
            line.setPadding(dp(8), dp(2), 0, dp(2));
            mealsBox.addView(line);
        }
    }

    private void openEditMode(DocumentSnapshot doc) {
        Intent intent = new Intent(this, CreateNutritionActivity.class);
        intent.putExtra("editDocId", doc.getId());
        intent.putExtra("editType", doc.getString("type"));
        startActivity(intent);
    }

    private void confirmDelete(String docId, String name, View card) {
        new AlertDialog.Builder(this)
                .setTitle("Delete plan")
                .setMessage("Delete \"" + (name != null ? name : "this plan") + "\"?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    String userId = mAuth.getCurrentUser().getUid();
                    db.collection("users").document(userId)
                            .collection("nutritionPlans")
                            .document(docId)
                            .delete()
                            .addOnSuccessListener(aVoid -> {
                                plansContainer.removeView(card);
                                Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show();
                                if (plansContainer.getChildCount() == 0) {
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