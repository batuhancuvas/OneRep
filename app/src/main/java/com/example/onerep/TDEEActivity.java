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

public class TDEEActivity extends AppCompatActivity {

    private RadioGroup rgGender, rgActivity;
    private EditText etAge, etHeight, etWeight;
    private Button btnCalculate;
    private LinearLayout resultBox;
    private TextView tvTDEE, tvBMR, tvCut, tvMaintain, tvBulk, btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tdeeactivity);

        btnBack = findViewById(R.id.btnBack);
        rgGender = findViewById(R.id.rgGender);
        rgActivity = findViewById(R.id.rgActivity);
        etAge = findViewById(R.id.etAge);
        etHeight = findViewById(R.id.etHeight);
        etWeight = findViewById(R.id.etWeight);
        btnCalculate = findViewById(R.id.btnCalculate);
        resultBox = findViewById(R.id.resultBox);
        tvTDEE = findViewById(R.id.tvTDEE);
        tvBMR = findViewById(R.id.tvBMR);
        tvCut = findViewById(R.id.tvCut);
        tvMaintain = findViewById(R.id.tvMaintain);
        tvBulk = findViewById(R.id.tvBulk);

        btnBack.setOnClickListener(v -> finish());
        btnCalculate.setOnClickListener(v -> calculate());
    }

    private void calculate() {
        int genderId = rgGender.getCheckedRadioButtonId();
        if (genderId == -1) {
            Toast.makeText(this, "Please select gender", Toast.LENGTH_SHORT).show();
            return;
        }

        int activityId = rgActivity.getCheckedRadioButtonId();
        if (activityId == -1) {
            Toast.makeText(this, "Please select activity level", Toast.LENGTH_SHORT).show();
            return;
        }

        String ageStr = etAge.getText().toString().trim();
        String heightStr = etHeight.getText().toString().trim();
        String weightStr = etWeight.getText().toString().trim();

        if (TextUtils.isEmpty(ageStr) || TextUtils.isEmpty(heightStr) || TextUtils.isEmpty(weightStr)) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        int age = Integer.parseInt(ageStr);
        double height = Double.parseDouble(heightStr);
        double weight = Double.parseDouble(weightStr);

        boolean isMale = (genderId == R.id.rbMale);

        double bmr;
        if (isMale) {
            bmr = 10 * weight + 6.25 * height - 5 * age + 5;
        } else {
            bmr = 10 * weight + 6.25 * height - 5 * age - 161;
        }

        double multiplier;
        if (activityId == R.id.rbSedentary) multiplier = 1.2;
        else if (activityId == R.id.rbLight) multiplier = 1.375;
        else if (activityId == R.id.rbModerate) multiplier = 1.55;
        else if (activityId == R.id.rbActive) multiplier = 1.725;
        else multiplier = 1.9;

        double tdee = bmr * multiplier;

        int tdeeRounded = (int) Math.round(tdee);
        int bmrRounded = (int) Math.round(bmr);
        int cutCalories = tdeeRounded - 400;
        int bulkCalories = tdeeRounded + 300;

        tvTDEE.setText(tdeeRounded + " kcal");
        tvBMR.setText("BMR: " + bmrRounded + " kcal");
        tvCut.setText(cutCalories + " kcal");
        tvMaintain.setText(tdeeRounded + " kcal");
        tvBulk.setText(bulkCalories + " kcal");

        resultBox.setVisibility(View.VISIBLE);
    }
}