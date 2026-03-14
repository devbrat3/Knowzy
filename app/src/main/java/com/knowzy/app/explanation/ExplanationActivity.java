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
import com.knowzy.app.data.AppDatabase;
import com.knowzy.app.data.HistoryItem;

import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class ExplanationActivity extends AppCompatActivity {

    TextView questionText;
    TextView explanationText;
    Button copyButton;
    Button askNewButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_explanation);

        questionText = findViewById(R.id.questionText);
        explanationText = findViewById(R.id.explanationText);
        copyButton = findViewById(R.id.copyExplanation);
        askNewButton = findViewById(R.id.askNew);

        String question = getIntent().getStringExtra("QUESTION_TEXT");

        if(question == null) question = "No question received";

        questionText.setText(question);

        // Generate explanation using AIHelper
        String explanation = AIHelper.generateExplanation(question);

        explanationText.setText(explanation);

        // Save to Room database
        HistoryItem item = new HistoryItem();
        item.type = "Explanation";
        item.text = question;
        item.result = explanation;
        item.timestamp = System.currentTimeMillis();

        AppDatabase.getInstance(this)
                .historyDao()
                .insert(item);

        copyButton.setOnClickListener(v -> copyExplanation(explanation));

        askNewButton.setOnClickListener(v -> {

            Intent intent = new Intent(this, ScannerActivity.class);
            intent.putExtra("MODE","EXPLAIN");
            startActivity(intent);

            finish();
        });
    }

    private void copyExplanation(String text){

        ClipboardManager clipboard =
                (ClipboardManager)getSystemService(Context.CLIPBOARD_SERVICE);

        ClipData clip = ClipData.newPlainText("explanation", text);
        clipboard.setPrimaryClip(clip);

        Toast.makeText(this,"Explanation copied",Toast.LENGTH_SHORT).show();
    }
}