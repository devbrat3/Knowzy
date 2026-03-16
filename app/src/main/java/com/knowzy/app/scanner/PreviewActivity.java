package com.knowzy.app.scanner;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.knowzy.app.R;
import com.knowzy.app.summary.SummaryActivity;
import com.knowzy.app.explanation.ExplanationActivity;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

import java.io.InputStream;

public class PreviewActivity extends AppCompatActivity {

    private ImageView previewImage;
    private Button confirmButton;
    private Button retakeButton;

    private String imagePath;
    private String mode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_preview);

        previewImage = findViewById(R.id.previewImage);
        confirmButton = findViewById(R.id.btnConfirm);
        retakeButton = findViewById(R.id.btnRetake);

        imagePath = getIntent().getStringExtra("IMAGE_PATH");
        mode = getIntent().getStringExtra("MODE");

        if (imagePath == null) {
            Toast.makeText(this, "Image not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Uri uri = Uri.parse(imagePath);
        loadPreviewImage(uri);

        confirmButton.setOnClickListener(v -> processOCR(uri));
        retakeButton.setOnClickListener(v -> finish());
    }

    private void loadPreviewImage(Uri uri) {

        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);

            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = 2; // reduce memory usage

            Bitmap bitmap = BitmapFactory.decodeStream(inputStream, null, options);

            previewImage.setImageBitmap(bitmap);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void processOCR(Uri uri){

        try {

            InputImage image = InputImage.fromFilePath(this, uri);

            TextRecognizer recognizer =
                    TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);

            recognizer.process(image)
                    .addOnSuccessListener(result -> {

                        String text = result.getText();

                        if(text == null || text.trim().isEmpty()){
                            Toast.makeText(this,"No text detected",Toast.LENGTH_SHORT).show();
                            return;
                        }

                        if("SUMMARY".equals(mode)){

                            Intent intent = new Intent(this, SummaryActivity.class);
                            intent.putExtra("SCANNED_TEXT", text);
                            startActivity(intent);

                        } else {

                            Intent intent = new Intent(this, ExplanationActivity.class);
                            intent.putExtra("QUESTION_TEXT", text);
                            startActivity(intent);
                        }

                        finish();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this,"OCR failed",Toast.LENGTH_SHORT).show()
                    );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}