package com.knowzy.app.home;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.knowzy.app.R;
import com.knowzy.app.scanner.ScannerActivity;
import com.knowzy.app.history.HistoryActivity;
import com.knowzy.app.settings.SettingsActivity;
import com.google.android.material.card.MaterialCardView;

public class HomeActivity extends AppCompatActivity {

    private MaterialCardView scanDocument;
    private MaterialCardView scanQuestion;
    private MaterialCardView history;
    private MaterialCardView settings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        initViews();
        initListeners();
    }

    private void initViews() {

        scanDocument = findViewById(R.id.btnScanDocument);
        scanQuestion = findViewById(R.id.btnScanQuestion);
        history = findViewById(R.id.btnHistory);
        settings = findViewById(R.id.btnSettings);
    }

    private void initListeners() {

        scanDocument.setOnClickListener(v -> openScanner("SUMMARY"));

        scanQuestion.setOnClickListener(v -> openScanner("EXPLAIN"));

        history.setOnClickListener(v ->
                startActivity(new Intent(this, HistoryActivity.class))
        );

        settings.setOnClickListener(v ->
                startActivity(new Intent(this, SettingsActivity.class))
        );
    }

    private void openScanner(String mode) {

        Intent intent = new Intent(this, ScannerActivity.class);
        intent.putExtra("MODE", mode);
        startActivity(intent);
    }
}