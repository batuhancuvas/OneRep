package com.example.onerep;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class PRActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pr);

        TextView btnBack = findViewById(R.id.btnBack);
        LinearLayout cardAddPr = findViewById(R.id.cardAddPr);
        LinearLayout cardMyRecords = findViewById(R.id.cardMyRecords);

        btnBack.setOnClickListener(v -> finish());
        cardAddPr.setOnClickListener(v ->
                startActivity(new Intent(this, AddPRActivity.class)));
        cardMyRecords.setOnClickListener(v ->
                startActivity(new Intent(this, MyRecordsActivity.class)));
    }
}