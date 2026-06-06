package com.example.onerep;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class EditProfileActivity extends AppCompatActivity {

    private RadioGroup rgGender;
    private RadioButton rbMale, rbFemale;
    private EditText etAge, etHeight, etWeight, etBodyFat;
    private Button btnSave;
    private TextView btnBack;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        btnBack = findViewById(R.id.btnBack);
        rgGender = findViewById(R.id.rgGender);
        rbMale = findViewById(R.id.rbMale);
        rbFemale = findViewById(R.id.rbFemale);
        etAge = findViewById(R.id.etAge);
        etHeight = findViewById(R.id.etHeight);
        etWeight = findViewById(R.id.etWeight);
        etBodyFat = findViewById(R.id.etBodyFat);
        btnSave = findViewById(R.id.btnSave);

        btnBack.setOnClickListener(v -> finish());

        loadExistingData();

        btnSave.setOnClickListener(v -> saveProfile());
    }

    private void loadExistingData() {
        String userId = mAuth.getCurrentUser().getUid();
        db.collection("users").document(userId).get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        String gender = doc.getString("gender");
                        if ("Male".equals(gender)) rbMale.setChecked(true);
                        else if ("Female".equals(gender)) rbFemale.setChecked(true);

                        Long age = doc.getLong("age");
                        if (age != null) etAge.setText(String.valueOf(age));

                        Long height = doc.getLong("height");
                        if (height != null) etHeight.setText(String.valueOf(height));

                        Double weight = doc.getDouble("weight");
                        if (weight != null) etWeight.setText(String.valueOf(weight));

                        Double bodyFat = doc.getDouble("bodyFat");
                        if (bodyFat != null) etBodyFat.setText(String.valueOf(bodyFat));
                    }
                });
    }

    private void saveProfile() {
        String gender = null;
        int checkedId = rgGender.getCheckedRadioButtonId();
        if (checkedId == R.id.rbMale) gender = "Male";
        else if (checkedId == R.id.rbFemale) gender = "Female";

        String ageStr = etAge.getText().toString().trim();
        String heightStr = etHeight.getText().toString().trim();
        String weightStr = etWeight.getText().toString().trim();
        String bodyFatStr = etBodyFat.getText().toString().trim();

        if (gender == null) {
            Toast.makeText(this, "Please select gender", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(ageStr) || TextUtils.isEmpty(heightStr) || TextUtils.isEmpty(weightStr)) {
            Toast.makeText(this, "Age, height and weight are required", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> data = new HashMap<>();
        data.put("gender", gender);
        data.put("age", Long.parseLong(ageStr));
        data.put("height", Long.parseLong(heightStr));
        data.put("weight", Double.parseDouble(weightStr));
        if (!TextUtils.isEmpty(bodyFatStr)) {
            data.put("bodyFat", Double.parseDouble(bodyFatStr));
        }

        String userId = mAuth.getCurrentUser().getUid();
        db.collection("users").document(userId)
                .update(data)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Profile updated", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }
}