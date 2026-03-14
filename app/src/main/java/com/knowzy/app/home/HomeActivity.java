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

    MaterialCardView scanDocument;
    MaterialCardView scanQuestion;
    MaterialCardView history;
    MaterialCardView settings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        scanDocument = findViewById(R.id.btnScanDocument);
        scanQuestion = findViewById(R.id.btnScanQuestion);
        history = findViewById(R.id.btnHistory);
        settings = findViewById(R.id.btnSettings);

        scanDocument.setOnClickListener(v -> {

            Intent intent = new Intent(this, ScannerActivity.class);
            intent.putExtra("MODE", "SUMMARY");
            startActivity(intent);

        });

        scanQuestion.setOnClickListener(v -> {

            Intent intent = new Intent(this, ScannerActivity.class);
            intent.putExtra("MODE", "EXPLAIN");
            startActivity(intent);

        });

        history.setOnClickListener(v ->
                startActivity(new Intent(this, HistoryActivity.class))
        );

        settings.setOnClickListener(v ->
                startActivity(new Intent(this, SettingsActivity.class))
        );
    }
}