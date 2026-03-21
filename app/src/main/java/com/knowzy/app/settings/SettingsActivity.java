package com.knowzy.app.settings;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SwitchCompat;

import com.knowzy.app.R;
import com.knowzy.app.data.AppDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SettingsActivity extends AppCompatActivity {

    // UI
    private SwitchCompat darkModeSwitch, voiceSwitch, streamingSwitch, autoCleanSwitch;
    private Button exportButton, shareButton, clearHistoryButton;

    // Storage
    private SharedPreferences prefs;
    private ExecutorService executor;

    // PREF KEYS
    public static final String PREFS_NAME = "knowzy_settings";

    public static final String KEY_DARK_MODE = "dark_mode";
    public static final String KEY_VOICE = "voice_enabled";
    public static final String KEY_STREAMING = "streaming_enabled";
    public static final String KEY_AUTO_CLEAN = "auto_clean_enabled";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        executor = Executors.newSingleThreadExecutor();

        initViews();
        loadSettings();
        setupListeners();
    }

    private void initViews() {

        darkModeSwitch = findViewById(R.id.switchDarkMode);
        voiceSwitch = findViewById(R.id.switchVoice);
        streamingSwitch = findViewById(R.id.switchStreaming);
        autoCleanSwitch = findViewById(R.id.switchAutoClean);

        exportButton = findViewById(R.id.btnExport);
        shareButton = findViewById(R.id.btnShare);
        clearHistoryButton = findViewById(R.id.btnClearHistory);

        // SAFETY CHECK (prevents silent crash)
        if (darkModeSwitch == null || voiceSwitch == null ||
                streamingSwitch == null || autoCleanSwitch == null) {

            throw new RuntimeException("One or more Switch views not found. Check XML IDs.");
        }
    }

    private void loadSettings() {

        darkModeSwitch.setChecked(getBool(KEY_DARK_MODE));
        voiceSwitch.setChecked(getBool(KEY_VOICE));
        streamingSwitch.setChecked(getBool(KEY_STREAMING));
        autoCleanSwitch.setChecked(getBool(KEY_AUTO_CLEAN));
    }

    private void setupListeners() {

        // DARK MODE
        darkModeSwitch.setOnCheckedChangeListener((v, isChecked) -> {

            saveBool(KEY_DARK_MODE, isChecked);

            try {
                AppCompatDelegate.setDefaultNightMode(
                        isChecked
                                ? AppCompatDelegate.MODE_NIGHT_YES
                                : AppCompatDelegate.MODE_NIGHT_NO
                );
            } catch (Exception e) {
                e.printStackTrace();
                toast("Theme change failed");
            }
        });

        // VOICE MODE
        voiceSwitch.setOnCheckedChangeListener((v, isChecked) ->
                saveBool(KEY_VOICE, isChecked)
        );

        // STREAMING MODE
        streamingSwitch.setOnCheckedChangeListener((v, isChecked) ->
                saveBool(KEY_STREAMING, isChecked)
        );

        // AUTO CLEAN IMAGES
        autoCleanSwitch.setOnCheckedChangeListener((v, isChecked) ->
                saveBool(KEY_AUTO_CLEAN, isChecked)
        );

        // EXPORT (future feature)
        exportButton.setOnClickListener(v ->
                toast("PDF export coming soon 🚀")
        );

        // SHARE APP
        shareButton.setOnClickListener(v -> shareApp());

        // CLEAR HISTORY
        clearHistoryButton.setOnClickListener(v -> clearHistory());
    }

    /*
     * =========================
     * UTIL METHODS
     * =========================
     */

    private void saveBool(String key, boolean value) {
        prefs.edit().putBoolean(key, value).apply();
    }

    public static boolean getSetting(Context context, String key) {
        return context
                .getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                .getBoolean(key, false);
    }

    private boolean getBool(String key) {
        return prefs.getBoolean(key, false);
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    private void shareApp() {

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT,
                "Check out Knowzy - AI Study Scanner 🚀");

        startActivity(Intent.createChooser(intent, "Share via"));
    }

    private void clearHistory() {

        executor.execute(() -> {

            AppDatabase.getInstance(getApplicationContext())
                    .historyDao()
                    .clearAll();

            runOnUiThread(() ->
                    toast("History cleared ✅")
            );
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}