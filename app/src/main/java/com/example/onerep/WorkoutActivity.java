package com.example.onerep;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class WorkoutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_workout);

        TextView btnBack = findViewById(R.id.btnBack);
        LinearLayout cardCreateWorkout = findViewById(R.id.cardCreateWorkout);
        LinearLayout cardAIWorkout = findViewById(R.id.cardAIWorkout);
        LinearLayout cardMyWorkouts = findViewById(R.id.cardMyWorkouts);

        btnBack.setOnClickListener(v -> finish());

        cardCreateWorkout.setOnClickListener(v ->
                startActivity(new Intent(this, CreateWorkoutActivity.class)));

        cardAIWorkout.setOnClickListener(v ->
                startActivity(new Intent(this, AIWorkoutActivity.class)));

        cardMyWorkouts.setOnClickListener(v ->
                startActivity(new Intent(this, MyWorkoutsActivity.class)));
    }
}