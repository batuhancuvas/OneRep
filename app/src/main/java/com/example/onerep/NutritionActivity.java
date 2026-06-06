package com.example.onerep;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class NutritionActivity extends AppCompatActivity {

    private LinearLayout cardBodyFat, cardTDEE, cardFoodSearch, cardCreateNutrition, cardAINutrition, cardMyPlans;
    private TextView btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nutrition);

        btnBack = findViewById(R.id.btnBack);
        cardBodyFat = findViewById(R.id.cardBodyFat);
        cardTDEE = findViewById(R.id.cardTDEE);
        cardFoodSearch = findViewById(R.id.cardFoodSearch);
        cardCreateNutrition = findViewById(R.id.cardCreateNutrition);
        cardAINutrition = findViewById(R.id.cardAINutrition);
        cardMyPlans = findViewById(R.id.cardMyPlans);

        btnBack.setOnClickListener(v -> finish());

        cardBodyFat.setOnClickListener(v ->
                startActivity(new Intent(NutritionActivity.this, BodyFatActivity.class)));

        cardTDEE.setOnClickListener(v ->
                startActivity(new Intent(NutritionActivity.this, TDEEActivity.class)));

        cardFoodSearch.setOnClickListener(v ->
                startActivity(new Intent(NutritionActivity.this, FoodSearchActivity.class)));

        cardCreateNutrition.setOnClickListener(v ->
                startActivity(new Intent(NutritionActivity.this, CreateNutritionActivity.class)));

        cardAINutrition.setOnClickListener(v ->
                startActivity(new Intent(NutritionActivity.this, AINutritionActivity.class)));

        cardMyPlans.setOnClickListener(v ->
                startActivity(new Intent(NutritionActivity.this, MyNutritionPlansActivity.class)));
    }
}