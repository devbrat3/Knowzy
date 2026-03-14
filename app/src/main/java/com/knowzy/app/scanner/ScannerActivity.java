package com.knowzy.app.scanner;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.*;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.common.util.concurrent.ListenableFuture;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;
import com.google.mlkit.vision.text.Text;
import com.knowzy.app.R;
import com.knowzy.app.summary.SummaryActivity;
import com.knowzy.app.explanation.ExplanationActivity;

import java.io.File;
import java.util.concurrent.ExecutionException;

public class ScannerActivity extends AppCompatActivity {

    private PreviewView previewView;
    private Button captureButton;
    private ImageCapture imageCapture;

    private String mode;

    private static final int CAMERA_PERMISSION_CODE = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scanner);

        previewView = findViewById(R.id.cameraPreview);
        captureButton = findViewById(R.id.captureButton);

        mode = getIntent().getStringExtra("MODE");

        if(mode == null) mode = "SUMMARY";

        if(checkPermission()){
            startCamera();
        } else {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.CAMERA},
                    CAMERA_PERMISSION_CODE
            );
        }

        captureButton.setOnClickListener(v -> takePhoto());
    }

    private boolean checkPermission(){
        return ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED;
    }

    private void startCamera(){

        ListenableFuture<ProcessCameraProvider> cameraProviderFuture =
                ProcessCameraProvider.getInstance(this);

        cameraProviderFuture.addListener(() -> {

            try {

                ProcessCameraProvider cameraProvider =
                        cameraProviderFuture.get();

                Preview preview =
                        new Preview.Builder().build();

                preview.setSurfaceProvider(
                        previewView.getSurfaceProvider()
                );

                imageCapture =
                        new ImageCapture.Builder().build();

                CameraSelector cameraSelector =
                        CameraSelector.DEFAULT_BACK_CAMERA;

                cameraProvider.unbindAll();

                cameraProvider.bindToLifecycle(
                        this,
                        cameraSelector,
                        preview,
                        imageCapture
                );

            } catch (ExecutionException | InterruptedException e) {
                e.printStackTrace();
            }

        }, ContextCompat.getMainExecutor(this));
    }

    private void takePhoto(){

        File photoFile = new File(
                getExternalFilesDir(null),
                "scan.jpg"
        );

        ImageCapture.OutputFileOptions outputOptions =
                new ImageCapture.OutputFileOptions.Builder(photoFile).build();

        imageCapture.takePicture(
                outputOptions,
                ContextCompat.getMainExecutor(this),
                new ImageCapture.OnImageSavedCallback() {

                    @Override
                    public void onImageSaved(
                            @NonNull ImageCapture.OutputFileResults outputFileResults
                    ) {

                        processImage(photoFile);
                    }

                    @Override
                    public void onError(
                            @NonNull ImageCaptureException exception
                    ) {

                        Toast.makeText(
                                ScannerActivity.this,
                                "Capture failed",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );
    }

    private void processImage(File file){

        try{

            InputImage image =
                    InputImage.fromFilePath(this,
                            android.net.Uri.fromFile(file));

            var recognizer =
                    TextRecognition.getClient(
                            TextRecognizerOptions.DEFAULT_OPTIONS
                    );

            recognizer.process(image)
                    .addOnSuccessListener(this::handleText)
                    .addOnFailureListener(e ->
                            Toast.makeText(this,"OCR failed",Toast.LENGTH_SHORT).show()
                    );

        } catch (Exception e){
            e.printStackTrace();
        }
    }

    private void handleText(Text result){

        String text = result.getText();

        if(text.isEmpty()){
            Toast.makeText(this,"No text detected",Toast.LENGTH_SHORT).show();
            return;
        }

        if(mode.equals("SUMMARY")){

            Intent intent =
                    new Intent(this, SummaryActivity.class);

            intent.putExtra("SCANNED_TEXT", text);

            startActivity(intent);

        } else {

            Intent intent =
                    new Intent(this, ExplanationActivity.class);

            intent.putExtra("QUESTION_TEXT", text);

            startActivity(intent);
        }
    }
}