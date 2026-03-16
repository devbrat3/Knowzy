package com.knowzy.app.summary;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.knowzy.app.R;
import com.knowzy.app.scanner.ScannerActivity;
import com.knowzy.app.utils.AIHelper;
import com.knowzy.app.utils.AIResponseCallback;
import com.knowzy.app.data.AppDatabase;
import com.knowzy.app.data.HistoryItem;
import com.knowzy.app.utils.TextStreamer;

import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import java.util.concurrent.Executors;

public class SummaryActivity extends AppCompatActivity {

    private TextView scannedText;
    private TextView summaryText;
    private Button copyButton;
    private Button scanAgainButton;

    private String generatedSummary = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_summary);

        scannedText = findViewById(R.id.scannedText);
        summaryText = findViewById(R.id.summaryText);
        copyButton = findViewById(R.id.copySummary);
        scanAgainButton = findViewById(R.id.scanAgain);

        String temp = getIntent().getStringExtra("SCANNED_TEXT");
        if (temp == null) temp = "No text received";

        final String text = temp;

        scannedText.setText(text);
        summaryText.setText("Generating summary...");

        AIHelper.generateSummary(text, new AIResponseCallback() {

            @Override
            public void onSuccess(String result) {

                runOnUiThread(() -> {

                    generatedSummary = result;

                    TextStreamer.stream(summaryText, result, 8);

                    saveToHistory(text, result);
                });
            }

            @Override
            public void onError(String error) {

                runOnUiThread(() ->
                        summaryText.setText("AI Error: " + error)
                );
            }
        });

        copyButton.setOnClickListener(v -> copySummary(generatedSummary));

        scanAgainButton.setOnClickListener(v -> {

            Intent intent = new Intent(this, ScannerActivity.class);
            intent.putExtra("MODE", "SUMMARY");
            startActivity(intent);
            finish();
        });
    }

    private void saveToHistory(String text, String summary) {

        Executors.newSingleThreadExecutor().execute(() -> {

            HistoryItem item = new HistoryItem(
                    "Summary",
                    text,
                    summary,
                    System.currentTimeMillis()
            );

            AppDatabase db = AppDatabase.getInstance(getApplicationContext());

            db.historyDao().insert(item);
            db.historyDao().trimHistory(100);
        });
    }

    private void copySummary(String text) {

        if (text == null || text.isEmpty()) {
            Toast.makeText(this, "Nothing to copy", Toast.LENGTH_SHORT).show();
            return;
        }

        ClipboardManager clipboard =
                (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);

        ClipData clip = ClipData.newPlainText("summary", text);
        clipboard.setPrimaryClip(clip);

        Toast.makeText(this, "Summary copied", Toast.LENGTH_SHORT).show();
    }
}