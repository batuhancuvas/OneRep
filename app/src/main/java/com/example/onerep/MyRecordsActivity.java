package com.example.onerep;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MyRecordsActivity extends AppCompatActivity {

    private LinearLayout recordsContainer;
    private TextView tvEmpty;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private final SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_records);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        TextView btnBack = findViewById(R.id.btnBack);
        recordsContainer = findViewById(R.id.recordsContainer);
        tvEmpty = findViewById(R.id.tvEmpty);

        btnBack.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRecords();
    }

    private void loadRecords() {
        if (mAuth.getCurrentUser() == null) return;
        String userId = mAuth.getCurrentUser().getUid();

        db.collection("users").document(userId)
                .collection("prRecords")
                .orderBy("date", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(this::renderRecords)
                .addOnFailureListener(e -> Toast.makeText(this,
                        "Load failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void renderRecords(QuerySnapshot snap) {
        recordsContainer.removeAllViews();

        if (snap == null || snap.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            return;
        }

        Map<String, List<DocumentSnapshot>> byExercise = new LinkedHashMap<>();
        for (DocumentSnapshot doc : snap.getDocuments()) {
            String name = doc.getString("exerciseName");
            if (name == null) continue;
            byExercise.computeIfAbsent(name, k -> new ArrayList<>()).add(doc);
        }

        if (byExercise.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            return;
        }

        tvEmpty.setVisibility(View.GONE);

        for (Map.Entry<String, List<DocumentSnapshot>> entry : byExercise.entrySet()) {
            addExerciseCard(entry.getKey(), entry.getValue());
        }
    }

    private void addExerciseCard(String exerciseName, List<DocumentSnapshot> allRecords) {
        Collections.sort(allRecords, (a, b) -> {
            Long da = a.getLong("date");
            Long db_ = b.getLong("date");
            if (da == null || db_ == null) return 0;
            return Long.compare(db_, da);
        });

        DocumentSnapshot latest = allRecords.get(0);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundColor(0xFFFFE0CC);
        card.setPadding(dp(16), dp(16), dp(16), dp(16));
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        cardParams.bottomMargin = dp(12);
        card.setLayoutParams(cardParams);
        card.setClickable(true);
        card.setFocusable(true);

        LinearLayout headerRow = new LinearLayout(this);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(android.view.Gravity.CENTER_VERTICAL);

        TextView tvName = new TextView(this);
        tvName.setText(exerciseName);
        tvName.setTextColor(0xFF000000);
        tvName.setTextSize(17);
        tvName.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tvName.setLayoutParams(nameParams);
        headerRow.addView(tvName);

        TextView tvCount = new TextView(this);
        tvCount.setText(allRecords.size() + " entries");
        tvCount.setTextColor(0xFFFF6B1A);
        tvCount.setTextSize(12);
        tvCount.setTypeface(null, android.graphics.Typeface.BOLD);
        headerRow.addView(tvCount);

        card.addView(headerRow);

        Long dateMs = latest.getLong("date");
        Double weight = latest.getDouble("weight");
        Long reps = latest.getLong("reps");
        String rir = latest.getString("rir");

        TextView tvLatest = new TextView(this);
        String dateStr = dateMs != null ? sdf.format(new Date(dateMs)) : "-";
        String summary = "Latest: " + dateStr + "  •  " +
                (weight != null ? weight + " kg" : "-") + " × " +
                (reps != null ? reps : "-") + "  •  RIR " +
                (rir != null ? rir : "-");
        tvLatest.setText(summary);
        tvLatest.setTextColor(0xFF555555);
        tvLatest.setTextSize(13);
        LinearLayout.LayoutParams latestParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        latestParams.topMargin = dp(6);
        tvLatest.setLayoutParams(latestParams);
        card.addView(tvLatest);

        TextView tvHint = new TextView(this);
        tvHint.setText("Tap to view history ▼");
        tvHint.setTextColor(0xFFFF6B1A);
        tvHint.setTextSize(12);
        tvHint.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams hintParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        hintParams.topMargin = dp(6);
        tvHint.setLayoutParams(hintParams);
        card.addView(tvHint);

        card.setOnClickListener(v -> showHistory(exerciseName, allRecords));

        recordsContainer.addView(card);
    }

    private void showHistory(String exerciseName, List<DocumentSnapshot> records) {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(dp(16), dp(8), dp(16), dp(8));

        for (DocumentSnapshot doc : records) {
            addHistoryRow(container, doc, exerciseName);
        }

        new AlertDialog.Builder(this)
                .setTitle(exerciseName + " — History")
                .setView(container)
                .setPositiveButton("CLOSE", null)
                .show();
    }

    private void addHistoryRow(LinearLayout parent, DocumentSnapshot doc, String exerciseName) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setBackgroundColor(0xFFFFE0CC);
        row.setPadding(dp(12), dp(10), dp(12), dp(10));
        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rowParams.bottomMargin = dp(8);
        row.setLayoutParams(rowParams);

        Long dateMs = doc.getLong("date");
        Double weight = doc.getDouble("weight");
        Long reps = doc.getLong("reps");
        String rir = doc.getString("rir");

        String dateStr = dateMs != null ? sdf.format(new Date(dateMs)) : "-";

        TextView tvDate = new TextView(this);
        tvDate.setText(dateStr);
        tvDate.setTextColor(0xFF000000);
        tvDate.setTextSize(14);
        tvDate.setTypeface(null, android.graphics.Typeface.BOLD);
        row.addView(tvDate);

        TextView tvInfo = new TextView(this);
        tvInfo.setText((weight != null ? weight + " kg" : "-") + " × " +
                (reps != null ? reps : "-") + "  •  RIR " + (rir != null ? rir : "-"));
        tvInfo.setTextColor(0xFF555555);
        tvInfo.setTextSize(13);
        row.addView(tvInfo);

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams btnRowParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        btnRowParams.topMargin = dp(8);
        btnRow.setLayoutParams(btnRowParams);

        TextView btnEdit = new TextView(this);
        btnEdit.setText("EDIT");
        btnEdit.setTextColor(0xFFFFFFFF);
        btnEdit.setTextSize(12);
        btnEdit.setTypeface(null, android.graphics.Typeface.BOLD);
        btnEdit.setGravity(android.view.Gravity.CENTER);
        btnEdit.setBackgroundColor(0xFFFF6B1A);
        btnEdit.setPadding(dp(14), dp(8), dp(14), dp(8));
        btnEdit.setClickable(true);
        btnEdit.setFocusable(true);
        LinearLayout.LayoutParams editParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        editParams.setMarginEnd(dp(6));
        btnEdit.setLayoutParams(editParams);
        btnEdit.setOnClickListener(v -> editRecord(doc, exerciseName));
        btnRow.addView(btnEdit);

        TextView btnDelete = new TextView(this);
        btnDelete.setText("DELETE");
        btnDelete.setTextColor(0xFFFFFFFF);
        btnDelete.setTextSize(12);
        btnDelete.setTypeface(null, android.graphics.Typeface.BOLD);
        btnDelete.setGravity(android.view.Gravity.CENTER);
        btnDelete.setBackgroundColor(0xFF000000);
        btnDelete.setPadding(dp(14), dp(8), dp(14), dp(8));
        btnDelete.setClickable(true);
        btnDelete.setFocusable(true);
        LinearLayout.LayoutParams delParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        btnDelete.setLayoutParams(delParams);
        btnDelete.setOnClickListener(v -> deleteRecord(doc.getId(), dateStr));
        btnRow.addView(btnDelete);

        row.addView(btnRow);
        parent.addView(row);
    }

    private void editRecord(DocumentSnapshot doc, String exerciseName) {
        Long dateMs = doc.getLong("date");
        Double weight = doc.getDouble("weight");
        Long reps = doc.getLong("reps");
        String rir = doc.getString("rir");

        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(dp(24), dp(16), dp(24), dp(8));

        TextView lblDate = new TextView(this);
        lblDate.setText("Date");
        lblDate.setTextSize(13);
        lblDate.setTextColor(0xFF666666);
        container.addView(lblDate);

        final Calendar cal = Calendar.getInstance();
        if (dateMs != null) cal.setTimeInMillis(dateMs);
        final SimpleDateFormat dialogSdf = new SimpleDateFormat("dd MMMM yyyy", Locale.ENGLISH);

        TextView tvDate = new TextView(this);
        tvDate.setText(dialogSdf.format(cal.getTime()));
        tvDate.setTextSize(16);
        tvDate.setTextColor(0xFF000000);
        tvDate.setPadding(dp(12), dp(14), dp(12), dp(14));
        tvDate.setBackgroundColor(0xFFFFE0CC);
        tvDate.setClickable(true);
        tvDate.setFocusable(true);
        tvDate.setOnClickListener(v -> {
            DatePickerDialog dpd = new DatePickerDialog(this,
                    (view, year, month, day) -> {
                        cal.set(year, month, day);
                        tvDate.setText(dialogSdf.format(cal.getTime()));
                    },
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH),
                    cal.get(Calendar.DAY_OF_MONTH));
            dpd.show();
        });
        container.addView(tvDate);

        TextView lblWeight = new TextView(this);
        lblWeight.setText("Weight (kg)");
        lblWeight.setTextSize(13);
        lblWeight.setTextColor(0xFF666666);
        LinearLayout.LayoutParams m1 = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        m1.topMargin = dp(14);
        lblWeight.setLayoutParams(m1);
        container.addView(lblWeight);

        EditText etWeight = new EditText(this);
        etWeight.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        etWeight.setTextSize(16);
        if (weight != null) etWeight.setText(String.valueOf(weight));
        container.addView(etWeight);

        TextView lblReps = new TextView(this);
        lblReps.setText("Reps");
        lblReps.setTextSize(13);
        lblReps.setTextColor(0xFF666666);
        LinearLayout.LayoutParams m2 = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        m2.topMargin = dp(14);
        lblReps.setLayoutParams(m2);
        container.addView(lblReps);

        EditText etReps = new EditText(this);
        etReps.setInputType(InputType.TYPE_CLASS_NUMBER);
        etReps.setTextSize(16);
        if (reps != null) etReps.setText(String.valueOf(reps));
        container.addView(etReps);

        TextView lblRir = new TextView(this);
        lblRir.setText("RIR (Reps in Reserve)");
        lblRir.setTextSize(13);
        lblRir.setTextColor(0xFF666666);
        LinearLayout.LayoutParams m3 = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        m3.topMargin = dp(14);
        lblRir.setLayoutParams(m3);
        container.addView(lblRir);

        LinearLayout rirRow = new LinearLayout(this);
        rirRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rirRowParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rirRowParams.topMargin = dp(6);
        rirRow.setLayoutParams(rirRowParams);

        final String[] rirOptions = {"0.5", "1", "1.5", "2"};
        final String[] selectedRir = {rir != null ? rir : "1"};
        final TextView[] rirChips = new TextView[4];

        for (int i = 0; i < rirOptions.length; i++) {
            final String val = rirOptions[i];
            TextView chip = new TextView(this);
            chip.setText(val);
            chip.setTextSize(15);
            chip.setTypeface(null, android.graphics.Typeface.BOLD);
            chip.setGravity(android.view.Gravity.CENTER);
            chip.setPadding(0, dp(12), 0, dp(12));
            chip.setClickable(true);
            chip.setFocusable(true);

            LinearLayout.LayoutParams chipParams = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            chipParams.setMargins(i == 0 ? 0 : dp(4), 0, 0, 0);
            chip.setLayoutParams(chipParams);

            chip.setOnClickListener(v -> {
                selectedRir[0] = val;
                refreshRirChips(rirChips, rirOptions, selectedRir[0]);
            });

            rirChips[i] = chip;
            rirRow.addView(chip);
        }
        refreshRirChips(rirChips, rirOptions, selectedRir[0]);
        container.addView(rirRow);

        new AlertDialog.Builder(this)
                .setTitle("Edit PR: " + exerciseName)
                .setView(container)
                .setPositiveButton("UPDATE", (dialog, which) -> {
                    String wStr = etWeight.getText().toString().trim();
                    String rStr = etReps.getText().toString().trim();
                    if (TextUtils.isEmpty(wStr) || TextUtils.isEmpty(rStr)) {
                        Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    double newWeight = Double.parseDouble(wStr);
                    int newReps = Integer.parseInt(rStr);

                    Map<String, Object> updates = new HashMap<>();
                    updates.put("date", cal.getTimeInMillis());
                    updates.put("weight", newWeight);
                    updates.put("reps", newReps);
                    updates.put("rir", selectedRir[0]);

                    String userId = mAuth.getCurrentUser().getUid();
                    db.collection("users").document(userId)
                            .collection("prRecords").document(doc.getId())
                            .update(updates)
                            .addOnSuccessListener(v -> {
                                Toast.makeText(this, "Updated", Toast.LENGTH_SHORT).show();
                                loadRecords();
                            })
                            .addOnFailureListener(e -> Toast.makeText(this,
                                    "Update failed", Toast.LENGTH_SHORT).show());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void refreshRirChips(TextView[] chips, String[] options, String selected) {
        for (int i = 0; i < chips.length; i++) {
            if (options[i].equals(selected)) {
                chips[i].setBackgroundColor(0xFFFF6B1A);
                chips[i].setTextColor(0xFFFFFFFF);
            } else {
                chips[i].setBackgroundColor(0xFFFFE0CC);
                chips[i].setTextColor(0xFF666666);
            }
        }
    }

    private void deleteRecord(String docId, String dateStr) {
        new AlertDialog.Builder(this)
                .setTitle("Delete record?")
                .setMessage("Delete the PR from " + dateStr + "?")
                .setPositiveButton("DELETE", (dialog, which) -> {
                    String userId = mAuth.getCurrentUser().getUid();
                    db.collection("users").document(userId)
                            .collection("prRecords").document(docId)
                            .delete()
                            .addOnSuccessListener(v -> {
                                Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show();
                                loadRecords();
                            })
                            .addOnFailureListener(e -> Toast.makeText(this,
                                    "Delete failed", Toast.LENGTH_SHORT).show());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }
}