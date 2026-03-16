package com.knowzy.app.scanner;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Size;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.Camera;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageCapture;
import androidx.camera.core.ImageCaptureException;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.common.util.concurrent.ListenableFuture;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;
import com.google.mlkit.vision.text.Text;

import com.knowzy.app.R;
import com.knowzy.app.summary.SummaryActivity;
import com.knowzy.app.explanation.ExplanationActivity;

import java.io.File;
import java.util.concurrent.ExecutionException;

public class ScannerActivity extends AppCompatActivity {

    private PreviewView previewView;
    private ImageButton captureButton;
    private ImageButton flashButton;
    private ImageButton galleryButton;
    private ProgressBar processingIndicator;

    private ImageCapture imageCapture;
    private Camera camera;

    private boolean flashEnabled = false;
    private String mode;

    private static final int CAMERA_PERMISSION_CODE = 100;

    private ActivityResultLauncher<Intent> galleryLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scanner);

        previewView = findViewById(R.id.cameraPreview);
        captureButton = findViewById(R.id.captureButton);
        flashButton = findViewById(R.id.btnFlash);
        galleryButton = findViewById(R.id.btnGallery);
        processingIndicator = findViewById(R.id.processingIndicator);

        mode = getIntent().getStringExtra("MODE");
        if (mode == null) mode = "SUMMARY";

        clearOldScans();

        if (checkPermission()) {
            startCamera();
        } else {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.CAMERA},
                    CAMERA_PERMISSION_CODE
            );
        }

        captureButton.setOnClickListener(v -> takePhoto());
        flashButton.setOnClickListener(v -> toggleFlash());
        galleryButton.setOnClickListener(v -> openGallery());

        setupGalleryLauncher();
    }

    private boolean checkPermission() {
        return ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED;
    }

    private void startCamera() {

        ListenableFuture<ProcessCameraProvider> cameraProviderFuture =
                ProcessCameraProvider.getInstance(this);

        cameraProviderFuture.addListener(() -> {

            try {

                ProcessCameraProvider cameraProvider =
                        cameraProviderFuture.get();

                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(previewView.getSurfaceProvider());

                imageCapture =
                        new ImageCapture.Builder()
                                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                                .setTargetResolution(new Size(1280, 720))
                                .setJpegQuality(85)
                                .build();

                CameraSelector cameraSelector =
                        CameraSelector.DEFAULT_BACK_CAMERA;

                cameraProvider.unbindAll();

                camera = cameraProvider.bindToLifecycle(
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

    private void toggleFlash() {

        if (camera == null) return;

        flashEnabled = !flashEnabled;

        camera.getCameraControl().enableTorch(flashEnabled);
    }

    private void takePhoto() {

        if (imageCapture == null) return;

        processingIndicator.setVisibility(View.VISIBLE);

        File photoFile = new File(
                getExternalFilesDir(null),
                "scan_temp.jpg"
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

                        processingIndicator.setVisibility(View.GONE);

                        Intent intent =
                                new Intent(ScannerActivity.this, PreviewActivity.class);

                        intent.putExtra("IMAGE_PATH", photoFile.toURI().toString());
                        intent.putExtra("MODE", mode);

                        startActivity(intent);
                    }

                    @Override
                    public void onError(
                            @NonNull ImageCaptureException exception
                    ) {

                        processingIndicator.setVisibility(View.GONE);

                        Toast.makeText(
                                ScannerActivity.this,
                                "Capture failed",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );
    }

    private void openGallery() {

        Intent intent = new Intent(
                Intent.ACTION_PICK,
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        );

        galleryLauncher.launch(intent);
    }

    private void setupGalleryLauncher() {

        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {

                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {

                        Uri imageUri = result.getData().getData();

                        if (imageUri != null) {

                            processingIndicator.setVisibility(View.VISIBLE);

                            try {

                                InputImage image =
                                        InputImage.fromFilePath(this, imageUri);

                                TextRecognizer recognizer =
                                        TextRecognition.getClient(
                                                TextRecognizerOptions.DEFAULT_OPTIONS
                                        );

                                recognizer.process(image)
                                        .addOnSuccessListener(this::handleText)
                                        .addOnFailureListener(e -> {

                                            processingIndicator.setVisibility(View.GONE);

                                            Toast.makeText(
                                                    this,
                                                    "OCR failed",
                                                    Toast.LENGTH_SHORT
                                            ).show();
                                        });

                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    }
                }
        );
    }

    private void handleText(Text result) {

        processingIndicator.setVisibility(View.GONE);

        String text = result.getText();

        if (text == null || text.trim().isEmpty()) {
            Toast.makeText(this, "No text detected", Toast.LENGTH_SHORT).show();
            return;
        }

        if ("SUMMARY".equals(mode)) {

            Intent intent = new Intent(this, SummaryActivity.class);
            intent.putExtra("SCANNED_TEXT", text);
            startActivity(intent);

        } else {

            Intent intent = new Intent(this, ExplanationActivity.class);
            intent.putExtra("QUESTION_TEXT", text);
            startActivity(intent);
        }
    }

    private void clearOldScans() {

        File dir = getExternalFilesDir(null);
        if (dir == null) return;

        File[] files = dir.listFiles();
        if (files == null) return;

        for (File file : files) {

            if (file.getName().startsWith("scan_")
                    || file.getName().equals("scan_temp.jpg")) {

                file.delete();
            }
        }
    }
}