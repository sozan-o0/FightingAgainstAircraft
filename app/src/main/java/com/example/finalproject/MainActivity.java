package com.example.finalproject;

import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Outline;
import android.os.Bundle;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.view.animation.LinearInterpolator;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private ImageView planeA, planeB, planeC;
    private ImageButton btnStore, btnLevels, btnSettings, btnHelp;
    private View btnPlayContainer;
    private boolean running = false;
    private ObjectAnimator waveA, waveB, waveC;
    private View txtWelcome1, txtWelcome2;
    private ObjectAnimator float1, float2, fade2;

    private View dimOverlay, cardBox, btnClose, btnStart;
    private TextView txtLevelBadge, txtHeartsCount, txtCoinsCount, txtBestScore;
    private TextView txtMainCoins, txtTitle, txtSubtitle, txtWelcomeText1, txtWelcomeText2;
    private TextView txtPopupTitle, txtStartText, txtBestScoreLabel;
    private ImageView imgSelectedPlane;

    private SharedPreferences prefs;
    private SharedPreferences settingsPrefs;
    private TextView txtPlayText;
    private boolean isKurdish = true;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        prefs = getSharedPreferences("game_prefs", MODE_PRIVATE);
        settingsPrefs = getSharedPreferences("settings_prefs", MODE_PRIVATE);
        isKurdish = settingsPrefs.getBoolean("is_kurdish", true);

        planeA = findViewById(R.id.planeA);
        planeB = findViewById(R.id.planeB);
        planeC = findViewById(R.id.planeC);

        btnStore = findViewById(R.id.btnStore);
        btnLevels = findViewById(R.id.btnLevels);
        btnSettings = findViewById(R.id.btnSettings);
        btnHelp = findViewById(R.id.btnHelp);

        txtTitle = findViewById(R.id.txtTitle);
        txtSubtitle = findViewById(R.id.txtSubtitle);
        txtWelcome1 = findViewById(R.id.txtWelcome1);
        txtWelcome2 = findViewById(R.id.txtWelcome2);
        txtWelcomeText1 = findViewById(R.id.txtWelcome1);
        txtWelcomeText2 = findViewById(R.id.txtWelcome2);

        btnPlayContainer = findViewById(R.id.btnPlayContainer);
        txtMainCoins = findViewById(R.id.txtMainCoins);
        txtPlayText = findViewById(R.id.txtPlayText);

        if (txtWelcome1 != null) {
            txtWelcome1.post(this::startMagicTexts);
        }

        setupClicks();
        initPopup();
        applyLanguage();
        updateMainCoins();

        if (planeA != null) {
            planeA.post(this::startAnimations);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        prefs = getSharedPreferences("game_prefs", MODE_PRIVATE);
        settingsPrefs = getSharedPreferences("settings_prefs", MODE_PRIVATE);
        isKurdish = settingsPrefs.getBoolean("is_kurdish", true);

        applyLanguage();
        updateMainCoins();
        MusicManager.playMusic(this, R.raw.menu_music, true);

        if (planeA != null) {
            planeA.post(this::startAnimations);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        stopAnimations();
        MusicManager.pauseMusic();
    }

    private void applyLanguage() {
        if (txtTitle != null) {
            txtTitle.setText(isKurdish
                    ? "جەنگی فڕۆکەکان"
                    : "Fighting Against Aircrafts");
        }

        if (txtSubtitle != null) {
            txtSubtitle.setText(isKurdish
                    ? "ئامادەی؟ دەستپێ بکە!"
                    : "Are you ready? Start now!");
        }
        if (txtPlayText != null) {
            txtPlayText.setText(isKurdish ? "یاری بکە" : "Play");
        }

        if (txtWelcomeText1 != null) {
            txtWelcomeText1.setText(isKurdish
                    ? "بەخێربێیت بۆ یاری جەنگی فڕۆکەکان! ✈️💙"
                    : "Welcome to Fighting Against Aircrafts! ✈️💙");
        }

        if (txtWelcomeText2 != null) {
            txtWelcomeText2.setText(isKurdish
                    ? "ئازایەتیت پیشان بدە و ببە پاڵەوانی ئاسمان! ☁️⭐"
                    : "Show your courage and become the hero of the sky! ☁️⭐");
        }

        if (txtPopupTitle != null) {
            txtPopupTitle.setText(isKurdish
                    ? "ئامادەیت؟ ✈️"
                    : "Are you ready? ✈️");
        }

        if (txtStartText != null) {
            txtStartText.setText(isKurdish
                    ? "دەستپێبکە 🚀"
                    : "Start 🚀");
        }

        if (txtBestScoreLabel != null) {
            txtBestScoreLabel.setText(isKurdish
                    ? "⭐  باشترین ئامار:  "
                    : "⭐  Best Score:  ");
        }
    }

    private void updateMainCoins() {
        prefs = getSharedPreferences("game_prefs", MODE_PRIVATE);
        int coins = prefs.getInt("total_coins", 0);

        if (txtMainCoins != null) {
            txtMainCoins.setText(isKurdish
                    ? toKurdishNumber(coins)
                    : String.valueOf(coins));
        }
    }

    private void initPopup() {
        dimOverlay = findViewById(R.id.dimOverlay);
        cardBox = findViewById(R.id.cardBox);
        btnClose = findViewById(R.id.btnClose);
        btnStart = findViewById(R.id.btnStart);
        txtLevelBadge = findViewById(R.id.txtLevelBadge);
        txtHeartsCount = findViewById(R.id.txtHeartsCount);
        txtCoinsCount = findViewById(R.id.txtCoinsCount);
        txtBestScore = findViewById(R.id.txtBestScore);
        txtPopupTitle = findViewById(R.id.txtPopupTitle);
        txtStartText = findViewById(R.id.txtStartText);
        txtBestScoreLabel = findViewById(R.id.txtBestScoreLabel);
        imgSelectedPlane = findViewById(R.id.imgSelectedPlane);

        if (cardBox != null) {
            cardBox.post(() -> {
                cardBox.setOutlineProvider(new ViewOutlineProvider() {
                    @Override
                    public void getOutline(View view, Outline outline) {
                        outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), 60f);
                    }
                });
                cardBox.setClipToOutline(true);
            });
        }

        if (btnClose != null) {
            btnClose.setOnClickListener(v -> hidePreGameBox());
        }

        if (dimOverlay != null) {
            dimOverlay.setOnClickListener(v -> hidePreGameBox());
        }

        if (btnStart != null) {
            btnStart.setOnClickListener(v -> {
                int level = prefs.getInt("current_level", 1);
                Intent intent;

                switch (level) {
                    case 2:
                        intent = new Intent(this, GameLevel2Activity.class);
                        break;
                    case 3:
                        intent = new Intent(this, GameLevel3Activity.class);
                        break;
                    case 4:
                        intent = new Intent(this, GameLevel4Activity.class);
                        break;
                    case 5:
                        intent = new Intent(this, GameLevel5Activity.class);
                        break;
                    case 6:
                        intent = new Intent(this, GameLevel6Activity.class);
                        break;
                    case 7:
                        intent = new Intent(this, GameLevel7Activity.class);
                        break;
                    case 8:
                        intent = new Intent(this, GameLevel8Activity.class);
                        break;
                    case 9:
                        intent = new Intent(this, GameLevel9Activity.class);
                        break;
                    case 10:
                        intent = new Intent(this, GameLevel10Activity.class);
                        break;
                    default:
                        intent = new Intent(this, GameLevel1Activity.class);
                        break;
                }

                hidePreGameBox();
                startActivity(intent);
            });
        }
    }

    private void showPreGameBox() {
        prefs = getSharedPreferences("game_prefs", MODE_PRIVATE);

        int level = prefs.getInt("current_level", 1);
        int coins = prefs.getInt("total_coins", 0);
        int hearts = prefs.getInt("hearts", 3);
        int planeRes = prefs.getInt("selected_plane", R.drawable.plane1);
        int bestScore = prefs.getInt("best_score", 0);

        hearts = Math.max(1, Math.min(hearts, 3));

        if (isKurdish) {
            txtLevelBadge.setText("ئاست " + toKurdishNumber(level));
            txtHeartsCount.setText(toKurdishNumber(hearts) + " ژیان");
            txtCoinsCount.setText(toKurdishNumber(coins) + " سکە");
            txtBestScore.setText(toKurdishNumber(bestScore));
        } else {
            txtLevelBadge.setText("Level " + level);
            txtHeartsCount.setText(hearts + " Lives");
            txtCoinsCount.setText(coins + " Coins");
            txtBestScore.setText(String.valueOf(bestScore));
        }

        if (imgSelectedPlane != null) {
            imgSelectedPlane.setImageResource(planeRes);
        }

        if (dimOverlay != null) {
            dimOverlay.setVisibility(View.VISIBLE);
        }

        if (cardBox != null) {
            cardBox.setVisibility(View.VISIBLE);
            cardBox.setScaleX(0.5f);
            cardBox.setScaleY(0.5f);
            cardBox.setAlpha(0f);
            cardBox.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .alpha(1f)
                    .setDuration(400)
                    .setInterpolator(new android.view.animation.OvershootInterpolator(1.2f))
                    .start();
        }
    }

    private void hidePreGameBox() {
        if (cardBox == null || dimOverlay == null) return;

        cardBox.animate()
                .scaleX(0.5f)
                .scaleY(0.5f)
                .alpha(0f)
                .setDuration(220)
                .withEndAction(() -> {
                    cardBox.setVisibility(View.GONE);
                    dimOverlay.setVisibility(View.GONE);
                })
                .start();
    }

    private String toKurdishNumber(int number) {
        String[] k = {"٠", "١", "٢", "٣", "٤", "٥", "٦", "٧", "٨", "٩"};
        StringBuilder sb = new StringBuilder();
        for (char c : String.valueOf(number).toCharArray()) {
            sb.append(Character.isDigit(c) ? k[c - '0'] : c);
        }
        return sb.toString();
    }

    private void setupClicks() {
        if (btnPlayContainer != null) {
            btnPlayContainer.setOnClickListener(v -> showPreGameBox());
        }

        if (btnStore != null) {
            btnStore.setOnClickListener(v ->
                    startActivity(new Intent(this, StoreActivity.class)));
        }

        if (btnLevels != null) {
            btnLevels.setOnClickListener(v ->
                    startActivity(new Intent(this, LevelsActivity.class)));
        }

        if (btnSettings != null) {
            btnSettings.setOnClickListener(v ->
                    startActivity(new Intent(this, SettingsActivity.class)));
        }

        if (btnHelp != null) {
            btnHelp.setOnClickListener(v ->
                    startActivity(new Intent(this, HelpActivity.class)));
        }
    }

    private void startAnimations() {
        if (running) return;

        running = true;
        startWave(planeA, 28f, 1200);
        startWave(planeB, 34f, 1500);
        startWave(planeC, 24f, 1100);
        startPingPongXFlipOnly(planeA, true, 9000);
        startPingPongXFlipOnly(planeB, true, 12000);
        startPingPongXFlipOnly(planeC, true, 10000);
    }

    private void stopAnimations() {
        running = false;
        cancelViewAnim(planeA);
        cancelViewAnim(planeB);
        cancelViewAnim(planeC);

        if (waveA != null) waveA.cancel();
        if (waveB != null) waveB.cancel();
        if (waveC != null) waveC.cancel();
    }

    private void cancelViewAnim(View v) {
        if (v == null) return;
        v.animate().cancel();
        v.clearAnimation();
    }

    private void startMagicTexts() {
        float1 = ObjectAnimator.ofFloat(txtWelcome1,
                View.TRANSLATION_Y, 0f, -10f, 0f);
        float1.setDuration(2200);
        float1.setRepeatCount(ObjectAnimator.INFINITE);
        float1.setInterpolator(
                new android.view.animation.AccelerateDecelerateInterpolator());
        float1.start();

        float2 = ObjectAnimator.ofFloat(txtWelcome2,
                View.TRANSLATION_Y, 0f, -14f, 0f);
        float2.setDuration(2400);
        float2.setRepeatCount(ObjectAnimator.INFINITE);
        float2.setInterpolator(
                new android.view.animation.AccelerateDecelerateInterpolator());
        float2.start();

        fade2 = ObjectAnimator.ofPropertyValuesHolder(
                txtWelcome2,
                PropertyValuesHolder.ofFloat(View.ALPHA, 0.85f, 1f, 0.85f));
        fade2.setDuration(1600);
        fade2.setRepeatCount(ObjectAnimator.INFINITE);
        fade2.setInterpolator(
                new android.view.animation.AccelerateDecelerateInterpolator());
        fade2.start();
    }

    private void startWave(View v, float amplitude, long duration) {
        if (!running || v == null) return;

        ObjectAnimator wave = ObjectAnimator.ofFloat(
                v, View.TRANSLATION_Y, -amplitude, amplitude);
        wave.setDuration(duration);
        wave.setRepeatCount(ObjectAnimator.INFINITE);
        wave.setRepeatMode(ObjectAnimator.REVERSE);
        wave.start();

        if (v == planeA) waveA = wave;
        if (v == planeB) waveB = wave;
        if (v == planeC) waveC = wave;
    }

    private void startPingPongXFlipOnly(View v, boolean leftToRight, long duration) {
        if (!running || v == null) return;

        float screenW = getResources().getDisplayMetrics().widthPixels;
        float leftX = 20f;
        float rightX = screenW - v.getWidth() - 20f;

        v.setX(leftToRight ? leftX : rightX);
        v.setScaleY(1f);

        if (v == planeB) {
            v.setScaleX(leftToRight ? -1f : 1f);
        } else {
            v.setScaleX(leftToRight ? 1f : -1f);
        }

        float targetX = leftToRight ? rightX : leftX;

        v.animate()
                .x(targetX)
                .setDuration(duration)
                .setInterpolator(new LinearInterpolator())
                .withEndAction(() -> {
                    if (!running) return;
                    v.setScaleX(v.getScaleX() * -1f);
                    v.setScaleY(1f);
                    startPingPongXFlipOnly(v, !leftToRight, duration);
                })
                .start();
    }
}