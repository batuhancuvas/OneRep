package com.example.onerep;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class MainActivity extends AppCompatActivity {

    private TextView tvUserName;
    private LinearLayout cardWorkout, cardNutrition, cardPR, cardProfile;
    private LinearLayout navHome, navWorkout, navNutrition, navProfile;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        tvUserName = findViewById(R.id.tvUserName);

        cardWorkout = findViewById(R.id.cardWorkout);
        cardNutrition = findViewById(R.id.cardNutrition);
        cardPR = findViewById(R.id.cardPR);
        cardProfile = findViewById(R.id.cardProfile);

        navHome = findViewById(R.id.navHome);
        navWorkout = findViewById(R.id.navWorkout);
        navNutrition = findViewById(R.id.navNutrition);
        navProfile = findViewById(R.id.navProfile);

        loadUserName();

        cardWorkout.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, WorkoutActivity.class)));
        cardNutrition.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, NutritionActivity.class)));
        cardPR.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, PRActivity.class)));
        cardProfile.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, ProfileActivity.class)));

        navHome.setOnClickListener(v -> { });
        navWorkout.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, WorkoutActivity.class)));
        navNutrition.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, NutritionActivity.class)));
        navProfile.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, ProfileActivity.class)));
    }

    private void loadUserName() {
        String userId = mAuth.getCurrentUser().getUid();
        db.collection("users").document(userId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String name = documentSnapshot.getString("name");
                        if (name != null && !name.isEmpty()) {
                            String firstName = name.split(" ")[0];
                            tvUserName.setText(firstName);
                        }
                    }
                });
    }
}