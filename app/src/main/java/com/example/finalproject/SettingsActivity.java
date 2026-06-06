package com.example.finalproject;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

public class SettingsActivity extends AppCompatActivity {

    private SharedPreferences prefs;
    private SharedPreferences settingsPrefs;

    private SwitchCompat switchSound;
    private SwitchCompat switchMusic;
    private TextView txtLanguage;
    private EditText edtPlayerName;
    private View resetDialog;
    private View aboutDialog;

    private boolean isKurdish = true;

    // Main texts
    private TextView txtSettingsTitle;
    private TextView txtMusicLabel;
    private TextView txtSoundLabel;
    private TextView txtLanguageLabel;
    private TextView txtPlayerNameLabel;
    private TextView txtResetLabel;
    private TextView txtAboutLabel;

    // Dialog texts
    private TextView txtResetTitle;
    private TextView txtResetMessage;
    private TextView txtConfirmReset;
    private TextView txtCancelReset;

    private TextView txtAboutTitle;
    private TextView txtAboutVersion;
    private TextView txtAboutDesc;
    private TextView txtAboutRights;
    private TextView txtCloseAbout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        );
        setContentView(R.layout.activity_settings);

        prefs = getSharedPreferences("game_prefs", MODE_PRIVATE);
        settingsPrefs = getSharedPreferences("settings_prefs", MODE_PRIVATE);

        initViews();
        loadSettings();
        setupListeners();
    }
    @Override
    protected void onResume() {
        super.onResume();
        MusicManager.playMusic(this, R.raw.menu_music, true);
    }

    private void initViews() {
        switchSound = findViewById(R.id.switchSound);
        switchMusic = findViewById(R.id.switchMusic);
        txtLanguage = findViewById(R.id.txtLanguage);
        edtPlayerName = findViewById(R.id.edtPlayerName);
        resetDialog = findViewById(R.id.resetDialog);
        aboutDialog = findViewById(R.id.aboutDialog);

        txtSettingsTitle = findViewById(R.id.txtSettingsTitle);
        txtMusicLabel = findViewById(R.id.txtMusicLabel);
        txtSoundLabel = findViewById(R.id.txtSoundLabel);
        txtLanguageLabel = findViewById(R.id.txtLanguageLabel);
        txtPlayerNameLabel = findViewById(R.id.txtPlayerNameLabel);
        txtResetLabel = findViewById(R.id.txtResetLabel);
        txtAboutLabel = findViewById(R.id.txtAboutLabel);

        txtResetTitle = findViewById(R.id.txtResetTitle);
        txtResetMessage = findViewById(R.id.txtResetMessage);
        txtConfirmReset = findViewById(R.id.txtConfirmReset);
        txtCancelReset = findViewById(R.id.txtCancelReset);

        txtAboutTitle = findViewById(R.id.txtAboutTitle);
        txtAboutVersion = findViewById(R.id.txtAboutVersion);
        txtAboutDesc = findViewById(R.id.txtAboutDesc);
        txtAboutRights = findViewById(R.id.txtAboutRights);
        txtCloseAbout = findViewById(R.id.txtCloseAbout);
    }

    private void loadSettings() {
        boolean soundOn = settingsPrefs.getBoolean("sound_on", true);
        boolean musicOn = settingsPrefs.getBoolean("music_on", true);
        isKurdish = settingsPrefs.getBoolean("is_kurdish", true);

        String playerName = prefs.getString("player_name", "");

        if (switchSound != null) switchSound.setChecked(soundOn);
        if (switchMusic != null) switchMusic.setChecked(musicOn);
        if (edtPlayerName != null) edtPlayerName.setText(playerName);

        applyLanguage();
    }

    private void setupListeners() {

        if (switchSound != null) {
            switchSound.setOnCheckedChangeListener((buttonView, isOn) -> {
                settingsPrefs.edit()
                        .putBoolean("sound_on", isOn)
                        .apply();

                showToast(isOn
                        ? (isKurdish ? "دەنگ چالاک کرا ✅" : "Sound enabled ✅")
                        : (isKurdish ? "دەنگ ناچالاک کرا ❌" : "Sound disabled ❌"));
            });
        }

        if (switchMusic != null) {
            switchMusic.setOnCheckedChangeListener((buttonView, isOn) -> {
                settingsPrefs.edit()
                        .putBoolean("music_on", isOn)
                        .apply();

                if (isOn) {
                    MusicManager.playMusic(this, R.raw.menu_music, true);
                } else {
                    MusicManager.stopMusic();
                }

                showToast(isOn
                        ? "مووزیک چالاک کرا ✅"
                        : "مووزیک ناچالاک کرا ❌");
            });
        }

        View rowLanguage = findViewById(R.id.rowLanguage);
        if (rowLanguage != null) {
            rowLanguage.setOnClickListener(v -> {
                isKurdish = !isKurdish;

                settingsPrefs.edit()
                        .putBoolean("is_kurdish", isKurdish)
                        .apply();

                applyLanguage();

                showToast(isKurdish
                        ? "زمان گۆڕدرا بۆ کوردی"
                        : "Language changed to English");
            });
        }

        if (edtPlayerName != null) {
            edtPlayerName.setOnFocusChangeListener((v, hasFocus) -> {
                if (!hasFocus) {
                    savePlayerName();
                }
            });
        }

        View rowReset = findViewById(R.id.rowReset);
        if (rowReset != null) {
            rowReset.setOnClickListener(v -> {
                if (resetDialog != null) {
                    resetDialog.setVisibility(View.VISIBLE);
                }
            });
        }

        View btnConfirmReset = findViewById(R.id.btnConfirmReset);
        if (btnConfirmReset != null) {
            btnConfirmReset.setOnClickListener(v -> {
                resetGameProgress();
                if (resetDialog != null) {
                    resetDialog.setVisibility(View.GONE);
                }
                showToast(isKurdish
                        ? "پێشکەوتنەکان سڕایەوە! 🔄"
                        : "Progress reset! 🔄");
            });
        }

        View btnCancelReset = findViewById(R.id.btnCancelReset);
        if (btnCancelReset != null) {
            btnCancelReset.setOnClickListener(v -> {
                if (resetDialog != null) {
                    resetDialog.setVisibility(View.GONE);
                }
            });
        }

        View rowAbout = findViewById(R.id.rowAbout);
        if (rowAbout != null) {
            rowAbout.setOnClickListener(v -> {
                if (aboutDialog != null) {
                    aboutDialog.setVisibility(View.VISIBLE);
                }
            });
        }

        View btnCloseAbout = findViewById(R.id.btnCloseAbout);
        if (btnCloseAbout != null) {
            btnCloseAbout.setOnClickListener(v -> {
                if (aboutDialog != null) {
                    aboutDialog.setVisibility(View.GONE);
                }
            });
        }

        View btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> {
                savePlayerName();
                finish();
            });
        }
    }

    private void applyLanguage() {
        if (txtLanguage != null) {
            txtLanguage.setText(isKurdish ? "کوردی" : "English");
        }

        if (isKurdish) {
            if (txtSettingsTitle != null) txtSettingsTitle.setText("ڕێکخستنەکان");
            if (txtMusicLabel != null) txtMusicLabel.setText("🎵 مۆسیقا");
            if (txtSoundLabel != null) txtSoundLabel.setText("🔊 دەنگ");
            if (txtLanguageLabel != null) txtLanguageLabel.setText("🌐 زمان");
            if (txtPlayerNameLabel != null) txtPlayerNameLabel.setText("👤 ناوی یاریزان");
            if (txtResetLabel != null) txtResetLabel.setText("🔄 سڕینەوەی پێشکەوتن");
            if (txtAboutLabel != null) txtAboutLabel.setText("ℹ️ دەربارەی یاری");

            if (edtPlayerName != null) edtPlayerName.setHint("نمونە: سۆزان");

            if (txtResetTitle != null) txtResetTitle.setText("⚠️ دڵنیایت؟");
            if (txtResetMessage != null) txtResetMessage.setText("هەموو پێشکەوتنەکانت دەسڕێتەوە!");
            if (txtConfirmReset != null) txtConfirmReset.setText("بەڵێ ✅");
            if (txtCancelReset != null) txtCancelReset.setText("نەخێر ❌");

            if (txtAboutTitle != null)
                txtAboutTitle.setText("✈️ جەنگی فڕۆکەکان");
            if (txtAboutVersion != null)
                txtAboutVersion.setText("وەشان: ١.٠");
            if (txtAboutDesc != null)
                txtAboutDesc.setText(
                        "ئەمە یارییەکی دوو ڕەهەندییە بۆ منداڵان بە پاڵپشتی زمانی کوردی، " +
                                "کە تێیدا یاریزان فڕۆکەی دوژمن تێکدەشکێنێت و ئاستە جیاوازەکان تێدەپەڕێنێت.\n\n" +

                                "یارییەکە چێژ و ، فێربوون و پرسیاری فێرکاری تێکەڵ دەکات " +
                                "بۆ ئەوەی منداڵان بە شێوەیەکی کارامە  فێرببن.\n\n" +

                                "ئەم پڕۆژەیە لەلایەن سێ خوێندکاری بەشی ئەندازیاری پڕۆگرامسازی " +
                                "لە زانکۆی کۆیە پەرەپێدراوە " +
                                "(سۆزان، هێلین، سانا)."
                );

            if (txtAboutRights != null)
                txtAboutRights.setText("٢٠٢٥ © هەموو مافەکان پارێزراون");
            if (txtCloseAbout != null) txtCloseAbout.setText("داخستن ✕");
        } else {
            if (txtSettingsTitle != null) txtSettingsTitle.setText("Settings");
            if (txtMusicLabel != null) txtMusicLabel.setText("🎵 Music");
            if (txtSoundLabel != null) txtSoundLabel.setText("🔊 Sound");
            if (txtLanguageLabel != null) txtLanguageLabel.setText("🌐 Language");
            if (txtPlayerNameLabel != null) txtPlayerNameLabel.setText("👤 Player Name");
            if (txtResetLabel != null) txtResetLabel.setText("🔄 Reset Progress");
            if (txtAboutLabel != null) txtAboutLabel.setText("ℹ️ About Game");

            if (edtPlayerName != null) edtPlayerName.setHint("Example: Sozan");

            if (txtResetTitle != null) txtResetTitle.setText("⚠️ Are you sure?");
            if (txtResetMessage != null) txtResetMessage.setText("All your progress will be deleted!");
            if (txtConfirmReset != null) txtConfirmReset.setText("Yes ✅");
            if (txtCancelReset != null) txtCancelReset.setText("No ❌");

            if (txtAboutTitle != null)
                txtAboutTitle.setText("✈️ Fighting Against Aircrafts");

            if (txtAboutVersion != null)
                txtAboutVersion.setText("Version: 1.0");

            if (txtAboutDesc != null)
                txtAboutDesc.setText(
                        "This is a child-friendly 2D game with Kurdish language support, " +
                                "where players defeat enemy aircraft and complete different levels.\n\n" +

                                "The game combines fun gameplay with simple educational quiz questions " +
                                "to help children learn in an enjoyable way.\n\n" +

                                "This project was developed by three Software Engineering students " +
                                "at Koya University (Sozan, Helin, and Sana)."
                );

            if (txtAboutRights != null)
                txtAboutRights.setText("2025 © All rights reserved");
            if (txtCloseAbout != null) txtCloseAbout.setText("Close ✕");
        }
    }

    private void savePlayerName() {
        if (edtPlayerName == null) return;

        String playerName = edtPlayerName.getText().toString().trim();
        prefs.edit()
                .putString("player_name", playerName)
                .apply();
    }

    private void resetGameProgress() {
        SharedPreferences.Editor editor = prefs.edit();

        editor.putInt("current_level", 1);
        editor.putInt("total_coins", 0);
        editor.putInt("hearts", 3);
        editor.putInt("best_score", 0);
        editor.putInt("unlocked_level", 1);
        editor.putInt("selected_plane", R.drawable.plane1);
        editor.putString("player_name", "");
        editor.putBoolean("plane1_owned", true);
        editor.putBoolean("plane2_owned", false);
        editor.putBoolean("plane3_owned", false);
        editor.putBoolean("plane4_owned", false);
        editor.putBoolean("plane5_owned", false);
        editor.putBoolean("plane6_owned", false);
        editor.putBoolean("plane7_owned", false);
        editor.putInt("hearts", 3);
        editor.putInt("shield_count", 0);

        for (int i = 1; i <= 10; i++) {
            editor.putInt("stars_level_" + i, 0);
        }

        editor.apply();

        if (edtPlayerName != null) {
            edtPlayerName.setText("");
        }
    }

    private void showToast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    public static boolean isSoundOn(SharedPreferences sp) {
        return sp.getBoolean("sound_on", true);
    }

    public static boolean isMusicOn(SharedPreferences sp) {
        return sp.getBoolean("music_on", true);
    }

    @Override
    protected void onPause() {
        super.onPause();
        MusicManager.pauseMusic();
        savePlayerName();

    }
}