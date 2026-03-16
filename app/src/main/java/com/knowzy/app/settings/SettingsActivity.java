package com.knowzy.app.settings;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Switch;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.knowzy.app.R;
import com.knowzy.app.data.AppDatabase;

import java.io.File;
import java.util.concurrent.Executors;

public class SettingsActivity extends AppCompatActivity {

    private Switch darkModeSwitch;
    private Switch voiceSwitch;

    private Button exportButton;
    private Button shareButton;
    private Button clearHistoryButton;

    private SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        darkModeSwitch = findViewById(R.id.switchDarkMode);
        voiceSwitch = findViewById(R.id.switchVoice);

        exportButton = findViewById(R.id.btnExport);
        shareButton = findViewById(R.id.btnShare);
        clearHistoryButton = findViewById(R.id.btnClearHistory);

        preferences = getSharedPreferences("knowzy_settings", MODE_PRIVATE);

        loadSettings();

        darkModeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {

            preferences.edit().putBoolean("dark_mode", isChecked).apply();

            AppCompatDelegate.setDefaultNightMode(
                    isChecked ?
                            AppCompatDelegate.MODE_NIGHT_YES :
                            AppCompatDelegate.MODE_NIGHT_NO
            );
        });

        voiceSwitch.setOnCheckedChangeListener((buttonView, isChecked) ->
                preferences.edit().putBoolean("voice_enabled", isChecked).apply()
        );

        exportButton.setOnClickListener(v ->
                Toast.makeText(this,"Export feature coming soon",Toast.LENGTH_SHORT).show()
        );

        shareButton.setOnClickListener(v -> shareApp());

        clearHistoryButton.setOnClickListener(v -> clearHistory());
    }

    private void loadSettings(){

        boolean darkMode = preferences.getBoolean("dark_mode", false);
        boolean voice = preferences.getBoolean("voice_enabled", false);

        darkModeSwitch.setChecked(darkMode);
        voiceSwitch.setChecked(voice);
    }

    private void shareApp(){

        Intent intent = new Intent(Intent.ACTION_SEND);

        intent.setType("text/plain");

        intent.putExtra(Intent.EXTRA_TEXT,
                "Check out Knowzy - AI Study Scanner!");

        startActivity(Intent.createChooser(intent,"Share via"));
    }

    private void clearHistory(){

        Executors.newSingleThreadExecutor().execute(() -> {

            AppDatabase
                    .getInstance(getApplicationContext())
                    .historyDao()
                    .clearAll();

            clearScanCache();

            runOnUiThread(() ->
                    Toast.makeText(this,"History cleared",Toast.LENGTH_SHORT).show()
            );
        });
    }

    private void clearScanCache(){

        File dir = getExternalFilesDir(null);

        if(dir == null) return;

        File[] files = dir.listFiles();

        if(files == null) return;

        for(File file : files){

            if(file.getName().startsWith("scan_")){
                file.delete();
            }
        }
    }
}