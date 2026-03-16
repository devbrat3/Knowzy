package com.knowzy.app.explanation;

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

public class ExplanationActivity extends AppCompatActivity {

    private TextView questionText;
    private TextView explanationText;
    private Button copyButton;
    private Button askNewButton;

    private String generatedExplanation = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_explanation);

        questionText = findViewById(R.id.questionText);
        explanationText = findViewById(R.id.explanationText);
        copyButton = findViewById(R.id.copyExplanation);
        askNewButton = findViewById(R.id.askNew);

        String q = getIntent().getStringExtra("QUESTION_TEXT");
        if (q == null) q = "No question received";

        final String question = q;

        questionText.setText(question);
        explanationText.setText("Generating explanation...");

        AIHelper.generateExplanation(question, new AIResponseCallback() {

            @Override
            public void onSuccess(String result) {

                runOnUiThread(() -> {

                    generatedExplanation = result;

                    TextStreamer.stream(explanationText, result, 8);

                    saveToHistory(question, result);
                });
            }

            @Override
            public void onError(String error) {

                runOnUiThread(() ->
                        explanationText.setText("AI Error: " + error)
                );
            }
        });

        copyButton.setOnClickListener(v -> copyExplanation(generatedExplanation));

        askNewButton.setOnClickListener(v -> {

            Intent intent = new Intent(this, ScannerActivity.class);
            intent.putExtra("MODE", "EXPLAIN");
            startActivity(intent);
            finish();
        });
    }

    private void saveToHistory(String question, String explanation) {

        Executors.newSingleThreadExecutor().execute(() -> {

            HistoryItem item = new HistoryItem(
                    "Explanation",
                    question,
                    explanation,
                    System.currentTimeMillis()
            );

            AppDatabase db = AppDatabase.getInstance(getApplicationContext());

            db.historyDao().insert(item);
            db.historyDao().trimHistory(100);
        });
    }

    private void copyExplanation(String text) {

        if (text == null || text.isEmpty()) {
            Toast.makeText(this, "Nothing to copy", Toast.LENGTH_SHORT).show();
            return;
        }

        ClipboardManager clipboard =
                (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);

        ClipData clip = ClipData.newPlainText("explanation", text);
        clipboard.setPrimaryClip(clip);

        Toast.makeText(this, "Explanation copied", Toast.LENGTH_SHORT).show();
    }
}