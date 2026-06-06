package com.example.onerep;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FoodSearchActivity extends AppCompatActivity {

    private EditText etSearch;
    private Button btnSearch;
    private TextView tvStatus, btnBack;
    private RecyclerView rvFoods;

    private FoodAdapter adapter;
    private final List<UsdaFood> foodList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_food_search);

        btnBack = findViewById(R.id.btnBack);
        etSearch = findViewById(R.id.etSearch);
        btnSearch = findViewById(R.id.btnSearch);
        tvStatus = findViewById(R.id.tvStatus);
        rvFoods = findViewById(R.id.rvFoods);

        rvFoods.setLayoutManager(new LinearLayoutManager(this));
        adapter = new FoodAdapter(foodList, this::showAmountDialog);
        rvFoods.setAdapter(adapter);

        btnBack.setOnClickListener(v -> finish());
        btnSearch.setOnClickListener(v -> searchFood());
    }

    private void searchFood() {
        String query = etSearch.getText().toString().trim();

        if (TextUtils.isEmpty(query)) {
            Toast.makeText(this, "Type a food name", Toast.LENGTH_SHORT).show();
            return;
        }

        foodList.clear();

        List<UsdaFood> recommended = FoodSearchHelper.buildRecommendedResults(query);
        foodList.addAll(recommended);
        adapter.notifyDataSetChanged();

        if (foodList.isEmpty()) {
            showStatus("Searching...");
        } else {
            hideStatus();
        }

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

                foodList.clear();
                foodList.addAll(FoodSearchHelper.mergeCleanResults(recommended, usdaFoods, query, 15));
                adapter.notifyDataSetChanged();

                if (foodList.isEmpty()) {
                    showStatus("No clean results found");
                } else {
                    hideStatus();
                }
            }

            @Override
            public void onFailure(@NonNull Call<UsdaSearchResponse> call, @NonNull Throwable t) {
                if (foodList.isEmpty()) {
                    showStatus("Error: " + t.getMessage());
                } else {
                    hideStatus();
                }
            }
        });
    }

    private void showAmountDialog(UsdaFood food) {
        EditText input = new EditText(this);
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        input.setHint("e.g. 150");
        input.setPadding(40, 40, 40, 40);

        new AlertDialog.Builder(this)
                .setTitle(food.description)
                .setMessage("Enter grams:")
                .setView(input)
                .setPositiveButton("Calculate", (dialog, which) -> {
                    String gramsStr = input.getText().toString().trim();
                    if (TextUtils.isEmpty(gramsStr)) return;

                    double grams = Double.parseDouble(gramsStr);
                    double factor = grams / 100.0;

                    int kcal = (int) Math.round(food.getCalories() * factor);
                    double protein = Math.round(food.getProtein() * factor * 10) / 10.0;
                    double carbs = Math.round(food.getCarbs() * factor * 10) / 10.0;
                    double fat = Math.round(food.getFat() * factor * 10) / 10.0;

                    String result = "For " + (int) grams + "g:\n\n"
                            + "🔥 " + kcal + " kcal\n"
                            + "🥩 Protein: " + protein + "g\n"
                            + "🍚 Carbs: " + carbs + "g\n"
                            + "🥑 Fat: " + fat + "g";

                    new AlertDialog.Builder(this)
                            .setTitle(food.description)
                            .setMessage(result)
                            .setPositiveButton("OK", null)
                            .show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showStatus(String text) {
        tvStatus.setText(text);
        tvStatus.setVisibility(View.VISIBLE);
    }

    private void hideStatus() {
        tvStatus.setVisibility(View.GONE);
    }
}