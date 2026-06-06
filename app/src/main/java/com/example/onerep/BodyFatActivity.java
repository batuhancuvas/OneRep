package com.example.onerep;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class BodyFatActivity extends AppCompatActivity {

    private RadioGroup rgGender;
    private EditText etHeight, etWaist, etNeck, etHip;
    private Button btnCalculate, btnSaveToProfile;
    private LinearLayout resultBox;
    private TextView tvResult, tvCategory, btnBack;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private double lastBodyFat = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_body_fat);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        btnBack = findViewById(R.id.btnBack);
        rgGender = findViewById(R.id.rgGender);
        etHeight = findViewById(R.id.etHeight);
        etWaist = findViewById(R.id.etWaist);
        etNeck = findViewById(R.id.etNeck);
        etHip = findViewById(R.id.etHip);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnSaveToProfile = findViewById(R.id.btnSaveToProfile);
        resultBox = findViewById(R.id.resultBox);
        tvResult = findViewById(R.id.tvResult);
        tvCategory = findViewById(R.id.tvCategory);

        btnBack.setOnClickListener(v -> finish());

        rgGender.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbFemale) {
                etHip.setVisibility(View.VISIBLE);
            } else {
                etHip.setVisibility(View.GONE);
            }
        });

        btnCalculate.setOnClickListener(v -> calculate());
        btnSaveToProfile.setOnClickListener(v -> saveToProfile());
    }

    private void calculate() {
        int checkedId = rgGender.getCheckedRadioButtonId();
        if (checkedId == -1) {
            Toast.makeText(this, "Please select gender", Toast.LENGTH_SHORT).show();
            return;
        }

        String heightStr = etHeight.getText().toString().trim();
        String waistStr = etWaist.getText().toString().trim();
        String neckStr = etNeck.getText().toString().trim();

        if (TextUtils.isEmpty(heightStr) || TextUtils.isEmpty(waistStr) || TextUtils.isEmpty(neckStr)) {
            Toast.makeText(this, "Please fill all measurements", Toast.LENGTH_SHORT).show();
            return;
        }

        double height = Double.parseDouble(heightStr);
        double waist = Double.parseDouble(waistStr);
        double neck = Double.parseDouble(neckStr);

        boolean isMale = (checkedId == R.id.rbMale);
        double bodyFat;

        if (isMale) {
            if (waist - neck <= 0) {
                Toast.makeText(this, "Waist must be greater than neck", Toast.LENGTH_SHORT).show();
                return;
            }
            bodyFat = 86.010 * Math.log10(waist - neck) - 70.041 * Math.log10(height) + 30.30;
        } else {
            String hipStr = etHip.getText().toString().trim();
            if (TextUtils.isEmpty(hipStr)) {
                Toast.makeText(this, "Hip measurement required for women", Toast.LENGTH_SHORT).show();
                return;
            }
            double hip = Double.parseDouble(hipStr);
            if (waist + hip - neck <= 0) {
                Toast.makeText(this, "Invalid measurements", Toast.LENGTH_SHORT).show();
                return;
            }
            bodyFat = 163.205 * Math.log10(waist + hip - neck) - 97.684 * Math.log10(height) - 104.912;
        }

        if (bodyFat < 0 || bodyFat > 60) {
            Toast.makeText(this, "Measurements seem off, please check", Toast.LENGTH_SHORT).show();
            return;
        }

        lastBodyFat = Math.round(bodyFat * 10.0) / 10.0;
        tvResult.setText(lastBodyFat + " %");
        tvCategory.setText(getCategory(lastBodyFat, isMale));
        resultBox.setVisibility(View.VISIBLE);
    }

    private String getCategory(double bf, boolean isMale) {
        if (isMale) {
            if (bf < 6) return "Essential fat";
            if (bf < 14) return "Athlete";
            if (bf < 18) return "Fitness";
            if (bf < 25) return "Average";
            return "Obese";
        } else {
            if (bf < 14) return "Essential fat";
            if (bf < 21) return "Athlete";
            if (bf < 25) return "Fitness";
            if (bf < 32) return "Average";
            return "Obese";
        }
    }

    private void saveToProfile() {
        if (lastBodyFat < 0) {
            Toast.makeText(this, "Calculate first", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();
        db.collection("users").document(userId)
                .update("bodyFat", lastBodyFat)
                .addOnSuccessListener(aVoid ->
                        Toast.makeText(this, "Saved to profile", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }
}