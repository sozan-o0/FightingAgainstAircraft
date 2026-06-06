package com.example.finalproject;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class LevelsActivity extends AppCompatActivity {

    private SharedPreferences prefs;
    private SharedPreferences settingsPrefs;
    private boolean isKurdish = true;

    private TextView txtLevelsTitle;

    private static final Class<?>[] LEVEL_CLASSES = {
            null,
            GameLevel1Activity.class,
            GameLevel2Activity.class,
            GameLevel3Activity.class,
            GameLevel4Activity.class,
            GameLevel5Activity.class,
            GameLevel6Activity.class,
            GameLevel7Activity.class,
            GameLevel8Activity.class,
            GameLevel9Activity.class,
            GameLevel10Activity.class
    };

    private static final int[] BTN_IDS = {
            0,
            R.id.btnLevel1,  R.id.btnLevel2,  R.id.btnLevel3,
            R.id.btnLevel4,  R.id.btnLevel5,  R.id.btnLevel6,
            R.id.btnLevel7,  R.id.btnLevel8,  R.id.btnLevel9,
            R.id.btnLevel10
    };

    private static final int[] LOCK_IDS = {
            0,
            R.id.lockLevel1,  R.id.lockLevel2,  R.id.lockLevel3,
            R.id.lockLevel4,  R.id.lockLevel5,  R.id.lockLevel6,
            R.id.lockLevel7,  R.id.lockLevel8,  R.id.lockLevel9,
            R.id.lockLevel10
    };

    private static final int[][] STAR_IDS = {
            {},
            {R.id.star1_l1,  R.id.star2_l1,  R.id.star3_l1},
            {R.id.star1_l2,  R.id.star2_l2,  R.id.star3_l2},
            {R.id.star1_l3,  R.id.star2_l3,  R.id.star3_l3},
            {R.id.star1_l4,  R.id.star2_l4,  R.id.star3_l4},
            {R.id.star1_l5,  R.id.star2_l5,  R.id.star3_l5},
            {R.id.star1_l6,  R.id.star2_l6,  R.id.star3_l6},
            {R.id.star1_l7,  R.id.star2_l7,  R.id.star3_l7},
            {R.id.star1_l8,  R.id.star2_l8,  R.id.star3_l8},
            {R.id.star1_l9,  R.id.star2_l9,  R.id.star3_l9},
            {R.id.star1_l10, R.id.star2_l10, R.id.star3_l10},
    };

    private static final int[] LEVEL_TEXT_IDS = {
            0,
            R.id.txtLevel1, R.id.txtLevel2, R.id.txtLevel3,
            R.id.txtLevel4, R.id.txtLevel5, R.id.txtLevel6,
            R.id.txtLevel7, R.id.txtLevel8, R.id.txtLevel9,
            R.id.txtLevel10
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        );
        setContentView(R.layout.activity_levels);

        prefs = getSharedPreferences("game_prefs", MODE_PRIVATE);
        settingsPrefs = getSharedPreferences("settings_prefs", MODE_PRIVATE);
        isKurdish = settingsPrefs.getBoolean("is_kurdish", true);

        txtLevelsTitle = findViewById(R.id.txtLevelsTitle);

        applyLanguage();
        setupLevels();
        setupBackButton();
    }

    @Override
    protected void onResume() {
        super.onResume();
        MusicManager.playMusic(this, R.raw.menu_music, true);
        prefs = getSharedPreferences("game_prefs", MODE_PRIVATE);
        settingsPrefs = getSharedPreferences("settings_prefs", MODE_PRIVATE);
        isKurdish = settingsPrefs.getBoolean("is_kurdish", true);

        applyLanguage();
        setupLevels();
    }
    @Override
    protected void onPause() {
        super.onPause();
        MusicManager.pauseMusic();
    }

    private void applyLanguage() {
        if (txtLevelsTitle != null) {
            txtLevelsTitle.setText(isKurdish ? "ئاستەکان ✈️" : "Levels ✈️");
        }

        for (int i = 1; i <= 10; i++) {
            TextView txtLevel = findViewById(LEVEL_TEXT_IDS[i]);
            if (txtLevel != null) {
                if (isKurdish) {
                    txtLevel.setText("ئاستی " + toKurdishNumber(i));
                } else {
                    txtLevel.setText("Level " + i);
                }
            }
        }
    }

    private void setupLevels() {
        int unlockedLevel = prefs.getInt("unlocked_level", 1);

        for (int i = 1; i <= 10; i++) {
            final int level = i;
            View btn = findViewById(BTN_IDS[i]);
            ImageView lock = findViewById(LOCK_IDS[i]);

            if (btn == null) continue;

            int stars = prefs.getInt("stars_level_" + level, 0);
            updateStars(level, stars);

            if (level <= unlockedLevel) {
                if (lock != null) lock.setVisibility(View.GONE);
                btn.setAlpha(1f);
                btn.setOnClickListener(v ->
                        startActivity(new Intent(this, LEVEL_CLASSES[level])));
            } else {
                if (lock != null) lock.setVisibility(View.VISIBLE);
                btn.setAlpha(0.5f);
                btn.setOnClickListener(null);
            }
        }
    }

    private void updateStars(int level, int stars) {
        if (level < 1 || level > 10) return;

        for (int s = 0; s < 3; s++) {
            ImageView star = findViewById(STAR_IDS[level][s]);
            if (star != null) {
                star.setAlpha(s < stars ? 1f : 0.3f);
            }
        }
    }

    private void setupBackButton() {
        View btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }
    }

    private String toKurdishNumber(int number) {
        String[] k = {"٠","١","٢","٣","٤","٥","٦","٧","٨","٩"};
        StringBuilder sb = new StringBuilder();
        for (char c : String.valueOf(number).toCharArray()) {
            sb.append(Character.isDigit(c) ? k[c - '0'] : c);
        }
        return sb.toString();
    }
}