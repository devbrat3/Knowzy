package com.knowzy.app.scanner;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.knowzy.app.R;
import com.knowzy.app.summary.SummaryActivity;
import com.knowzy.app.explanation.ExplanationActivity;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

public class PreviewActivity extends AppCompatActivity {

    ImageView previewImage;
    Button confirmButton;
    Button retakeButton;

    String imagePath;
    String mode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_preview);

        previewImage = findViewById(R.id.previewImage);
        confirmButton = findViewById(R.id.btnConfirm);
        retakeButton = findViewById(R.id.btnRetake);

        imagePath = getIntent().getStringExtra("IMAGE_PATH");
        mode = getIntent().getStringExtra("MODE");

        Uri uri = Uri.parse(imagePath);
        previewImage.setImageURI(uri);

        confirmButton.setOnClickListener(v -> processOCR(uri));

        retakeButton.setOnClickListener(v -> finish());
    }

    private void processOCR(Uri uri){

        try {

            InputImage image = InputImage.fromFilePath(this, uri);

            TextRecognizer recognizer =
                    TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);

            recognizer.process(image)
                    .addOnSuccessListener(result -> {

                        String text = result.getText();

                        if(mode.equals("SUMMARY")){

                            Intent intent = new Intent(this, SummaryActivity.class);
                            intent.putExtra("SCANNED_TEXT", text);
                            startActivity(intent);

                        } else {

                            Intent intent = new Intent(this, ExplanationActivity.class);
                            intent.putExtra("QUESTION_TEXT", text);
                            startActivity(intent);
                        }

                        finish();
                    });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}