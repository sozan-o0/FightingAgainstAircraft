package com.example.finalproject;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.media.MediaPlayer;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class CongratulationsActivity extends AppCompatActivity {

    private boolean isKurdish = true;

    private TextView txtTitle, txtHero, txtLearn, txtJourney, txtMoral;
    private View btnMainMenu, btnPlayAgain, btnStore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        );

        setContentView(R.layout.activity_congratulations);
        MediaPlayer.create(this, R.raw.success).start();

        SharedPreferences settingsPrefs =
                getSharedPreferences("settings_prefs", MODE_PRIVATE);

        isKurdish = settingsPrefs.getBoolean("is_kurdish", true);

        connectViews();
        setLanguage();
        startAnimations();
        setupClicks();
    }

    private void connectViews() {
        txtTitle = findViewById(R.id.txtTitle);
        txtHero = findViewById(R.id.txtHero);
        txtLearn = findViewById(R.id.txtLearn);
        txtJourney = findViewById(R.id.txtJourney);
        txtMoral = findViewById(R.id.txtMoral);

        btnMainMenu = findViewById(R.id.btnMainMenu);
        btnPlayAgain = findViewById(R.id.btnPlayAgain);
        btnStore = findViewById(R.id.btnStore);
    }

    private void setLanguage() {

        TextView txtPlayAgain = findViewById(R.id.txtPlayAgain);
        TextView txtStoreButton = findViewById(R.id.txtStoreButton);
        TextView txtMainMenuButton = findViewById(R.id.txtMainMenuButton);

        if (isKurdish) {

            txtTitle.setText("🎉 پیرۆزە!");
            txtHero.setText("تۆ ئێستا پاڵەوانی ئاسمانیت ✈️");
            txtLearn.setText("تۆ یاریت کرد، فێربوویت و ئاسمانت پاراست 🎓");
            txtJourney.setText("هەر ئاستێک تۆی بەهێزتر، زاناتر و ئازاتر کرد 🌈");
            txtMoral.setText("زانیاری و میهرەبانی پاڵەوانی ڕاستەقینە دروست دەکەن ❤️");

            if (txtPlayAgain != null) {
                txtPlayAgain.setText("🔄 دووبارە یاری بکە");
            }

            if (txtStoreButton != null) {
                txtStoreButton.setText("🏪 فرۆشگا");
            }

            if (txtMainMenuButton != null) {
                txtMainMenuButton.setText("🏠 مێنیوی سەرەکی");
            }

        } else {

            txtTitle.setText("🎉 Congratulations!");
            txtHero.setText("You are now the Hero of the Sky ✈️");
            txtLearn.setText("You played, learned, and protected the sky 🎓");
            txtJourney.setText("Every level made you stronger, smarter, and braver 🌈");
            txtMoral.setText("Knowledge and kindness make true heroes ❤️");

            if (txtPlayAgain != null) {
                txtPlayAgain.setText("🔄 Play Again");
            }

            if (txtStoreButton != null) {
                txtStoreButton.setText("🏪 Store");
            }

            if (txtMainMenuButton != null) {
                txtMainMenuButton.setText("🏠 Main Menu");
            }
        }
    }

    private void startAnimations() {
        View txtTopEmoji = findViewById(R.id.txtTopEmoji);
        View txtPlaneEmoji = findViewById(R.id.txtPlaneEmoji);
        View cardCongrats = findViewById(R.id.cardCongrats);
        View buttonsRow = findViewById(R.id.buttonsRow);

        animateText(txtTopEmoji, 0);
        animateText(txtPlaneEmoji, 150);

        if (cardCongrats != null) {

            cardCongrats.setAlpha(0f);
            cardCongrats.setScaleX(0.7f);
            cardCongrats.setScaleY(0.7f);

            cardCongrats.animate()
                    .alpha(1f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .setStartDelay(300)
                    .setDuration(650)
                    .start();
        }

        animateText(txtTitle, 500);
        animateText(txtHero, 750);
        animateText(txtLearn, 1000);
        animateText(txtJourney, 1250);
        animateText(txtMoral, 1500);
        startFloatingAnimation(txtTitle, 10f, 1200);
        startFloatingAnimation(txtHero, 8f, 1400);
        startFloatingAnimation(txtLearn, 6f, 1600);
        startFloatingAnimation(txtJourney, 7f, 1500);
        startFloatingAnimation(txtMoral, 5f, 1700);

        startFloatingAnimation(txtPlaneEmoji, 18f, 900);

        if (buttonsRow != null) {

            buttonsRow.setAlpha(0f);
            buttonsRow.setTranslationY(60f);

            buttonsRow.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setStartDelay(1750)
                    .setDuration(700)
                    .start();
        }

    }

    private void animateText(View view, long delay) {
        view.setAlpha(0f);
        view.setTranslationY(40f);

        view.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(delay)
                .setDuration(700)
                .start();
    }
    private void startFloatingAnimation(View view, float distance, long duration) {

        if (view == null) return;

        view.animate()
                .translationY(-distance)
                .setDuration(duration)
                .withEndAction(() ->
                        view.animate()
                                .translationY(distance)
                                .setDuration(duration)
                                .withEndAction(() ->
                                        startFloatingAnimation(view, distance, duration))
                                .start())
                .start();
    }




    private void setupClicks() {
        btnMainMenu.setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });

        btnStore.setOnClickListener(v ->
                startActivity(new Intent(this, StoreActivity.class)));

        btnPlayAgain.setOnClickListener(v -> {
            startActivity(new Intent(this, GameLevel1Activity.class));
            finish();
        });
    }
}