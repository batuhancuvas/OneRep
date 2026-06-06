package com.example.onerep;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

import java.io.IOException;
import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ExerciseDetailActivity extends AppCompatActivity {

    private TextView btnBack, tvExerciseTitle, tvTarget, tvEquipment, tvDifficulty,
            tvDescription, tvInstructions;
    private ImageView ivGif;
    private LinearLayout loadingBox;
    private ScrollView contentScroll;
    private Button btnAddToDay;

    private String exerciseName;
    private String dayName;
    private Exercise loadedExercise;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_exercise_detail);

        exerciseName = getIntent().getStringExtra("exerciseName");
        dayName = getIntent().getStringExtra("day");

        if (exerciseName == null) {
            finish();
            return;
        }

        btnBack = findViewById(R.id.btnBack);
        tvExerciseTitle = findViewById(R.id.tvExerciseTitle);
        tvTarget = findViewById(R.id.tvTarget);
        tvEquipment = findViewById(R.id.tvEquipment);
        tvDifficulty = findViewById(R.id.tvDifficulty);
        tvDescription = findViewById(R.id.tvDescription);
        tvInstructions = findViewById(R.id.tvInstructions);
        ivGif = findViewById(R.id.ivGif);
        loadingBox = findViewById(R.id.loadingBox);
        contentScroll = findViewById(R.id.contentScroll);
        btnAddToDay = findViewById(R.id.btnAddToDay);

        tvExerciseTitle.setText(exerciseName);

        btnBack.setOnClickListener(v -> finish());
        btnAddToDay.setOnClickListener(v -> askSetsRepsAndAdd());

        loadExerciseDetails();
    }

    private void loadExerciseDetails() {
        ExerciseDbApiService api = RetrofitClient.getExerciseDbClient().create(ExerciseDbApiService.class);

        String query;
        if (ExerciseLibrary.SEARCH_OVERRIDES.containsKey(exerciseName)) {
            query = ExerciseLibrary.SEARCH_OVERRIDES.get(exerciseName);
        } else {
            query = exerciseName.toLowerCase().replace("-", " ").replace("'", "");
        }

        final String finalQuery = query;
        api.searchExercisesByName(
                RetrofitClient.RAPIDAPI_KEY,
                RetrofitClient.RAPIDAPI_HOST,
                query,
                10,
                0
        ).enqueue(new Callback<List<Exercise>>() {
            @Override
            public void onResponse(@NonNull Call<List<Exercise>> call,
                                   @NonNull Response<List<Exercise>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    loadedExercise = response.body().get(0);
                    showDetails(loadedExercise);
                    loadGif(loadedExercise.id);
                } else {
                    android.util.Log.w("EXERCISE_DEBUG", "No match for: " + exerciseName + " (query was: " + finalQuery + ")");
                    fallbackKeywordSearch();
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Exercise>> call, @NonNull Throwable t) {
                Toast.makeText(ExerciseDetailActivity.this,
                        "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                showFallback();
            }
        });
    }

    private void fallbackKeywordSearch() {
        String[] words = exerciseName.toLowerCase()
                .replace("-", " ")
                .replace("'", "")
                .split("\\s+");
        String keyword = words[words.length - 1];

        if (words.length >= 2 && (keyword.equals("fly") || keyword.equals("press")
                || keyword.equals("row") || keyword.equals("curl")
                || keyword.equals("raise") || keyword.equals("pulldown")
                || keyword.equals("pushdown") || keyword.equals("extension")
                || keyword.equals("pull") || keyword.equals("pullover")
                || keyword.equals("hold") || keyword.equals("up"))) {
            keyword = words[words.length - 2] + " " + keyword;
        }

        final String searchKeyword = keyword;
        android.util.Log.d("EXERCISE_DEBUG", ">>> Trying keyword: '" + searchKeyword + "' for: " + exerciseName);

        ExerciseDbApiService api = RetrofitClient.getExerciseDbClient().create(ExerciseDbApiService.class);

        api.searchExercisesByName(
                RetrofitClient.RAPIDAPI_KEY,
                RetrofitClient.RAPIDAPI_HOST,
                keyword,
                10,
                0
        ).enqueue(new Callback<List<Exercise>>() {
            @Override
            public void onResponse(@NonNull Call<List<Exercise>> call,
                                   @NonNull Response<List<Exercise>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    List<Exercise> results = response.body();
                    android.util.Log.d("EXERCISE_DEBUG",
                            "=== CANDIDATES for '" + exerciseName + "' (keyword: " + searchKeyword + ") ===");
                    for (int i = 0; i < Math.min(results.size(), 10); i++) {
                        Exercise ex = results.get(i);
                        android.util.Log.d("EXERCISE_DEBUG",
                                "  [" + i + "] " + ex.name + " | target=" + ex.target + " | eq=" + ex.equipment);
                    }
                    android.util.Log.d("EXERCISE_DEBUG", "=== END ===");

                    loadedExercise = results.get(0);
                    showDetails(loadedExercise);
                    loadGif(loadedExercise.id);
                } else {
                    android.util.Log.w("EXERCISE_DEBUG",
                            "Fallback keyword '" + searchKeyword + "' also returned empty for: " + exerciseName);
                    showFallback();
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Exercise>> call, @NonNull Throwable t) {
                showFallback();
            }
        });
    }

    private void loadGif(String exerciseId) {
        if (exerciseId == null || exerciseId.isEmpty()) return;

        ExerciseDbApiService api = RetrofitClient.getExerciseDbClient().create(ExerciseDbApiService.class);

        api.getExerciseImage(
                RetrofitClient.RAPIDAPI_KEY,
                RetrofitClient.RAPIDAPI_HOST,
                exerciseId,
                "180"
        ).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(@NonNull Call<ResponseBody> call,
                                   @NonNull Response<ResponseBody> response) {
                if (response.isSuccessful() && response.body() != null) {
                    try {
                        byte[] gifBytes = response.body().bytes();
                        Glide.with(ExerciseDetailActivity.this)
                                .asGif()
                                .load(gifBytes)
                                .into(ivGif);
                    } catch (IOException e) {
                        android.util.Log.e("GIF_DEBUG", "Failed to read bytes", e);
                    }
                } else {
                    android.util.Log.w("GIF_DEBUG", "GIF endpoint returned " + response.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                android.util.Log.e("GIF_DEBUG", "GIF load failed", t);
            }
        });
    }

    private void showDetails(Exercise ex) {
        loadingBox.setVisibility(View.GONE);
        contentScroll.setVisibility(View.VISIBLE);

        tvTarget.setText(ex.target != null ? ex.target.toUpperCase() : "");
        tvEquipment.setText(ex.equipment != null ? ex.equipment : "");
        tvDifficulty.setText(ex.difficulty != null ? ex.difficulty : "");
        tvDescription.setText(ex.description != null ? ex.description : "No description available.");

        if (ex.instructions != null && !ex.instructions.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < ex.instructions.size(); i++) {
                sb.append(i + 1).append(". ").append(ex.instructions.get(i));
                if (i < ex.instructions.size() - 1) sb.append("\n\n");
            }
            tvInstructions.setText(sb.toString());
        } else {
            tvInstructions.setText("No instructions available.");
        }
    }

    private void showFallback() {
        loadingBox.setVisibility(View.GONE);
        contentScroll.setVisibility(View.VISIBLE);
        tvTarget.setText("");
        tvEquipment.setText("");
        tvDifficulty.setText("");
        tvDescription.setText("Detailed information not available for this exercise.");
        tvInstructions.setText("You can still add it to your workout plan.");
    }

    private void askSetsRepsAndAdd() {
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

        new AlertDialog.Builder(this)
                .setTitle("Add " + exerciseName)
                .setView(container)
                .setPositiveButton("Add", (dialog, which) -> {
                    String setsStr = etSets.getText().toString().trim();
                    String repsStr = etReps.getText().toString().trim();

                    if (TextUtils.isEmpty(setsStr) || TextUtils.isEmpty(repsStr)) {
                        Toast.makeText(this, "Please fill both fields", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int sets = Integer.parseInt(setsStr);
                    String reps = repsStr;

                    WorkoutDraft.DayExercise dayEx =
                            new WorkoutDraft.DayExercise(exerciseName, sets, reps);
                    WorkoutDraft.getInstance().days.get(dayName).add(dayEx);

                    Toast.makeText(this,
                            "Added to " + dayName, Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }
}