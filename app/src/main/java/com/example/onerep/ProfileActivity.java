package com.example.onerep;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvName, tvEmail, tvGender, tvAge, tvHeight, tvWeight, tvBodyFat, btnBack;
    private Button btnEditProfile, btnLogout;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        btnBack = findViewById(R.id.btnBack);
        tvName = findViewById(R.id.tvName);
        tvEmail = findViewById(R.id.tvEmail);
        tvGender = findViewById(R.id.tvGender);
        tvAge = findViewById(R.id.tvAge);
        tvHeight = findViewById(R.id.tvHeight);
        tvWeight = findViewById(R.id.tvWeight);
        tvBodyFat = findViewById(R.id.tvBodyFat);
        btnEditProfile = findViewById(R.id.btnEditProfile);
        btnLogout = findViewById(R.id.btnLogout);

        btnBack.setOnClickListener(v -> finish());

        btnEditProfile.setOnClickListener(v ->
                startActivity(new Intent(ProfileActivity.this, EditProfileActivity.class)));

        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            Intent i = new Intent(ProfileActivity.this, LoginActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            finish();
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        loadProfile();
    }

    private void loadProfile() {
        String userId = mAuth.getCurrentUser().getUid();
        db.collection("users").document(userId).get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        tvName.setText(doc.getString("name") != null ? doc.getString("name") : "-");
                        tvEmail.setText(doc.getString("email") != null ? doc.getString("email") : "-");
                        tvGender.setText(doc.getString("gender") != null ? doc.getString("gender") : "-");

                        Long age = doc.getLong("age");
                        tvAge.setText(age != null ? age + " yrs" : "-");

                        Long height = doc.getLong("height");
                        tvHeight.setText(height != null ? height + " cm" : "-");

                        Double weight = doc.getDouble("weight");
                        tvWeight.setText(weight != null ? weight + " kg" : "-");

                        Double bodyFat = doc.getDouble("bodyFat");
                        tvBodyFat.setText(bodyFat != null ? bodyFat + " %" : "-");
                    }
                });
    }
}