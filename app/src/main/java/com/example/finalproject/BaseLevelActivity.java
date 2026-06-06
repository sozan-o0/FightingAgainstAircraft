package com.example.finalproject;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.media.MediaPlayer;
import androidx.appcompat.app.AppCompatActivity;

public abstract class BaseLevelActivity extends AppCompatActivity
        implements GameView.GameCallback {

    protected GameView gameView;
    protected SharedPreferences prefs;
    protected SharedPreferences settingsPrefs;

    protected static final int CONTINUE_COST = 10;
    protected boolean isKurdish = true;

    protected abstract int getLayoutId();
    protected abstract int getLevelNumber();
    protected abstract int getBackgroundRes();
    protected abstract int getEnemyRes();
    protected abstract Class<?> getNextLevelClass();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        );
        getWindow().addFlags(
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        );

        setContentView(getLayoutId());

        prefs = getSharedPreferences("game_prefs", MODE_PRIVATE);
        settingsPrefs = getSharedPreferences("settings_prefs", MODE_PRIVATE);
        isKurdish = settingsPrefs.getBoolean("is_kurdish", true);

        gameView = findViewById(R.id.gameView);
        if (gameView != null) {
            gameView.setLevel(getLevelNumber(), getBackgroundRes(), getEnemyRes());
            gameView.setCallback(this);
        }

        setupButtons();
        applyLanguageDefaults();
        applyOverlayLanguage();


        TextView txtGameLevel = findViewById(R.id.txtGameLevel);

        if (txtGameLevel != null) {
            if (isKurdish) {
                txtGameLevel.setText("ئاست " + toKurdish(getLevelNumber()));
            } else {
                txtGameLevel.setText("Level " + getLevelNumber());
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        settingsPrefs = getSharedPreferences("settings_prefs", MODE_PRIVATE);
        isKurdish = settingsPrefs.getBoolean("is_kurdish", true);

        applyLanguageDefaults();
        applyOverlayLanguage();


        MusicManager.playMusic(this, R.raw.game_music, true);
    }

    private void setupButtons() {

        ImageButton btnPause = findViewById(R.id.btnPause);
        if (btnPause != null) {
            btnPause.setOnClickListener(v -> {
                if (gameView != null) {
                    gameView.pauseGame();
                }

                View pauseLayout = findViewById(R.id.pauseLayout);
                if (pauseLayout != null) {
                    pauseLayout.setVisibility(View.VISIBLE);
                }
            });
        }

        View btnResume = findViewById(R.id.btnResume);
        if (btnResume != null) {
            btnResume.setOnClickListener(v -> {
                View pauseLayout = findViewById(R.id.pauseLayout);
                if (pauseLayout != null) {
                    pauseLayout.setVisibility(View.GONE);
                }

                if (gameView != null) {
                    gameView.resumeGame();
                }
            });
        }

        View btnPauseRestart = findViewById(R.id.btnPauseRestart);
        if (btnPauseRestart != null) {
            btnPauseRestart.setOnClickListener(v -> {
                View pauseLayout = findViewById(R.id.pauseLayout);
                if (pauseLayout != null) {
                    pauseLayout.setVisibility(View.GONE);
                }

                if (gameView != null) {
                    gameView.restartGame();
                }
            });
        }

        View btnPauseMenu = findViewById(R.id.btnPauseMenu);
        if (btnPauseMenu != null) {
            btnPauseMenu.setOnClickListener(v -> {
                startActivity(new Intent(this, MainActivity.class));
                finish();
            });
        }

        View btnContinue = findViewById(R.id.btnContinue);
        if (btnContinue != null) {
            btnContinue.setOnClickListener(v -> {
                int totalCoins = gameView != null ? gameView.getCoins() : 0;
                TextView txtContinueCost = findViewById(R.id.txtContinueCost);

                if (totalCoins >= CONTINUE_COST) {
                    gameView.spendCoins(CONTINUE_COST);

                    View gameOverLayout = findViewById(R.id.gameOverLayout);
                    if (gameOverLayout != null) {
                        gameOverLayout.setVisibility(View.GONE);
                    }

                    if (gameView != null) {
                        gameView.addOneLife();
                        gameView.resumeGame();
                    }

                    applyLanguageDefaults();
                    applyOverlayLanguage();
                } else {
                    if (txtContinueCost != null) {
                        txtContinueCost.setText(isKurdish
                                ? "سکەت نییە! 😢"
                                : "Not enough coins! 😢");
                    }
                }
            });
        }

        View btnRestart = findViewById(R.id.btnRestart);
        if (btnRestart != null) {
            btnRestart.setOnClickListener(v -> {
                View gameOverLayout = findViewById(R.id.gameOverLayout);
                if (gameOverLayout != null) {
                    gameOverLayout.setVisibility(View.GONE);
                }

                if (gameView != null) {
                    gameView.restartGame();
                }

                applyLanguageDefaults();
                applyOverlayLanguage();
            });
        }

        View btnMainMenu = findViewById(R.id.btnMainMenu);
        if (btnMainMenu != null) {
            btnMainMenu.setOnClickListener(v -> {
                startActivity(new Intent(this, MainActivity.class));
                finish();
            });
        }

        View btnNextLevel = findViewById(R.id.btnNextLevel);
        if (btnNextLevel != null) {
            btnNextLevel.setOnClickListener(v -> {

                Class<?> next = getNextLevelClass();

                if (next == null) {

                    startActivity(new Intent(this, CongratulationsActivity.class));
                    finish();
                    return;
                }

                Intent intent = new Intent(this, QuizActivity.class);

                intent.putExtra("quizLevel", getLevelNumber());
                intent.putExtra("nextLevelClass", next.getName());

                startActivity(intent);
                finish();
            });
        }

        View btnWinStore = findViewById(R.id.btnWinStore);
        if (btnWinStore != null) {
            btnWinStore.setOnClickListener(v ->
                    startActivity(new Intent(this, StoreActivity.class)));
        }

        View btnWinLevels = findViewById(R.id.btnWinLevels);
        if (btnWinLevels != null) {
            btnWinLevels.setOnClickListener(v -> {
                startActivity(new Intent(this, LevelsActivity.class));
                finish();
            });
        }

        View btnWinMenu = findViewById(R.id.btnWinMenu);
        if (btnWinMenu != null) {
            btnWinMenu.setOnClickListener(v -> {
                startActivity(new Intent(this, MainActivity.class));
                finish();
            });
        }
        View btnUseHeart = findViewById(R.id.btnUseHeart);

        if (btnUseHeart != null) {
            btnUseHeart.setOnClickListener(v -> {

                int hearts = prefs.getInt("extra_hearts", 0);

                if (hearts > 0) {

                    prefs.edit()
                            .putInt("extra_hearts", hearts - 1)
                            .apply();

                    View powerChoiceLayout = findViewById(R.id.powerChoiceLayout);

                    if (powerChoiceLayout != null) {
                        powerChoiceLayout.setVisibility(View.GONE);
                    }

                    if (gameView != null) {
                        gameView.addOneLife();
                    }
                }
            });
        }


        View btnNoPower = findViewById(R.id.btnNoPower);

        if (btnNoPower != null) {
            btnNoPower.setOnClickListener(v -> {

                View powerChoiceLayout = findViewById(R.id.powerChoiceLayout);

                if (powerChoiceLayout != null) {
                    powerChoiceLayout.setVisibility(View.GONE);
                }

                onGameOver(gameView.getScore(), gameView.getCoins());
            });
        }
    }

    private void applyLanguageDefaults() {
        TextView txtEnemyCount = findViewById(R.id.txtEnemyCount);
        TextView txtContinueCost = findViewById(R.id.txtContinueCost);

        if (txtEnemyCount != null) {
            if (isKurdish) {
                txtEnemyCount.setText(toKurdish(0) + "/" + toKurdish(getTotalEnemiesForLevel()));
            } else {
                txtEnemyCount.setText("0/" + getTotalEnemiesForLevel());
            }
        }

        if (txtContinueCost != null) {
            if (isKurdish) {
                txtContinueCost.setText("بەردەوامبە 🪙 " + toKurdish(CONTINUE_COST));
            } else {
                txtContinueCost.setText("Continue 🪙 " + CONTINUE_COST);
            }
        }

        TextView txtScore = findViewById(R.id.txtScore);
        TextView txtCoins = findViewById(R.id.txtCoins);

        if (txtScore != null) {
            txtScore.setText(isKurdish ? toKurdish(0) : "0");
        }

        if (txtCoins != null) {
            txtCoins.setText(isKurdish ? toKurdish(0) : "0");
        }
    }

    private void applyOverlayLanguage() {
        TextView txtWinTitle = findViewById(R.id.txtWinTitle);
        TextView txtNextLevelText = findViewById(R.id.txtNextLevelText);
        TextView txtWinStoreText = findViewById(R.id.txtWinStoreText);
        TextView txtWinLevelsText = findViewById(R.id.txtWinLevelsText);
        TextView txtWinMenuText = findViewById(R.id.txtWinMenuText);

        TextView txtLoseTitle = findViewById(R.id.txtLoseTitle);
        TextView txtRestartText = findViewById(R.id.txtRestartText);
        TextView txtMainMenuText = findViewById(R.id.txtMainMenuText);

        TextView txtPauseTitle = findViewById(R.id.txtPauseTitle);
        TextView txtResumeText = findViewById(R.id.txtResumeText);
        TextView txtPauseRestartText = findViewById(R.id.txtPauseRestartText);
        TextView txtPauseMenuText = findViewById(R.id.txtPauseMenuText);

        if (isKurdish) {
            if (txtWinTitle != null) txtWinTitle.setText("🏆 براوە بوویت!");
            if (txtNextLevelText != null) txtNextLevelText.setText("▶️ ئاستی دواتر");
            if (txtWinStoreText != null) txtWinStoreText.setText("🏪 فرۆشگا");
            if (txtWinLevelsText != null) txtWinLevelsText.setText("📋 ئاستەکان");
            if (txtWinMenuText != null) txtWinMenuText.setText("🏠 مێنیوی سەرەکی");

            if (txtLoseTitle != null) txtLoseTitle.setText("😢 دەرنەچوویت!");
            if (txtRestartText != null) txtRestartText.setText("🔄 دەستپێبکەرەوە");
            if (txtMainMenuText != null) txtMainMenuText.setText("🏠 مێنیوی سەرەکی");

            if (txtPauseTitle != null) txtPauseTitle.setText("⏸ وەستاوە");
            if (txtResumeText != null) txtResumeText.setText("▶️ بەردەوامبە");
            if (txtPauseRestartText != null) txtPauseRestartText.setText("🔄 دەستپێبکەرەوە");
            if (txtPauseMenuText != null) txtPauseMenuText.setText("🏠 مێنیوی سەرەکی");
        } else {
            if (txtWinTitle != null) txtWinTitle.setText("🏆 You Win!");
            if (txtNextLevelText != null) txtNextLevelText.setText("▶️ Next Level");
            if (txtWinStoreText != null) txtWinStoreText.setText("🏪 Store");
            if (txtWinLevelsText != null) txtWinLevelsText.setText("📋 Levels");
            if (txtWinMenuText != null) txtWinMenuText.setText("🏠 Main Menu");

            if (txtLoseTitle != null) txtLoseTitle.setText("😢 Game Over!");
            if (txtRestartText != null) txtRestartText.setText("🔄 Restart");
            if (txtMainMenuText != null) txtMainMenuText.setText("🏠 Main Menu");

            if (txtPauseTitle != null) txtPauseTitle.setText("⏸ Paused");
            if (txtResumeText != null) txtResumeText.setText("▶️ Resume");
            if (txtPauseRestartText != null) txtPauseRestartText.setText("🔄 Restart");
            if (txtPauseMenuText != null) txtPauseMenuText.setText("🏠 Main Menu");
        }
    }

    protected int getTotalEnemiesForLevel() {
        switch (getLevelNumber()) {
            case 1: return 5;
            case 2: return 8;
            case 3: return 12;
            case 4: return 13;
            case 5: return 12;
            case 6: return 12;
            case 7: return 14;
            case 8: return 15;
            case 9: return 16;
            case 10: return 1;
            default: return 0;
        }
    }

    @Override
    public void onScoreChanged(int score, int coins) {

        runOnUiThread(() -> {
            TextView txtScore = findViewById(R.id.txtScore);
            TextView txtCoins = findViewById(R.id.txtCoins);

            if (txtScore != null) {
                txtScore.setText(isKurdish
                        ? toKurdish(score)
                        : String.valueOf(score));
            }

            if (txtCoins != null) {
                txtCoins.setText(isKurdish
                        ? toKurdish(coins)
                        : String.valueOf(coins));
            }

        });
    }

    @Override
    public void onLivesChanged(int lives) {

        runOnUiThread(() -> {

            ImageView heart1 = findViewById(R.id.heart1);
            ImageView heart2 = findViewById(R.id.heart2);
            ImageView heart3 = findViewById(R.id.heart3);

            if (heart1 != null) {
                heart1.setVisibility(lives >= 1 ? View.VISIBLE : View.INVISIBLE);
            }

            if (heart2 != null) {
                heart2.setVisibility(lives >= 2 ? View.VISIBLE : View.INVISIBLE);
            }

            if (heart3 != null) {
                heart3.setVisibility(lives >= 3 ? View.VISIBLE : View.INVISIBLE);
            }

        });
    }

    @Override
    public void onEnemyKilled(int killed, int total) {
        runOnUiThread(() -> {
            TextView txtEnemyCount = findViewById(R.id.txtEnemyCount);

            if (txtEnemyCount != null) {
                if (isKurdish) {
                    txtEnemyCount.setText(toKurdish(killed) + "/" + toKurdish(total));
                } else {
                    txtEnemyCount.setText(killed + "/" + total);
                }
            }
        });
    }

    @Override
    public void onGameOver(int score, int coins) {
        MediaPlayer.create(this, R.raw.lose_sound).start();
        runOnUiThread(() -> {
            TextView txtLoseLevel = findViewById(R.id.txtLoseLevel);
            TextView txtLoseScore = findViewById(R.id.txtLoseScore);
            TextView txtLoseCoins = findViewById(R.id.txtLoseCoins);
            TextView txtContinueCost = findViewById(R.id.txtContinueCost);
            View gameOverLayout = findViewById(R.id.gameOverLayout);

            if (isKurdish) {
                if (txtLoseLevel != null) {
                    txtLoseLevel.setText("ئاست " + toKurdish(getLevelNumber()));
                }

                if (txtLoseScore != null) {
                    txtLoseScore.setText("ئامارەکەت: " + toKurdish(score));
                }

                if (txtLoseCoins != null) {
                    txtLoseCoins.setText("سکەکانت: " + toKurdish(prefs.getInt("total_coins", 0)));
                }

                if (txtContinueCost != null) {
                    txtContinueCost.setText("بەردەوامبە 🪙 " + toKurdish(CONTINUE_COST));
                }
            } else {
                if (txtLoseLevel != null) {
                    txtLoseLevel.setText("Level " + getLevelNumber());
                }

                if (txtLoseScore != null) {
                    txtLoseScore.setText("Your Score: " + score);
                }

                if (txtLoseCoins != null) {
                    txtLoseCoins.setText("Your Coins: " + prefs.getInt("total_coins", 0));
                }

                if (txtContinueCost != null) {
                    txtContinueCost.setText("Continue 🪙 " + CONTINUE_COST);
                }
            }

            if (gameOverLayout != null) {
                gameOverLayout.setVisibility(View.VISIBLE);
            }
        });
    }

    @Override
    public void onLevelWon(int score, int coins) {
        MediaPlayer.create(this, R.raw.win_sound).start();
        int savedCoins = prefs.getInt("total_coins", 0);
        int bestScore = prefs.getInt("best_score", 0);
        int nextLevel = getLevelNumber() + 1;

        int stars;
        if (score >= 10 * getLevelNumber() * 10) {
            stars = 3;
        } else if (score >= 10 * getLevelNumber() * 7) {
            stars = 2;
        } else {
            stars = 1;
        }

        prefs.edit()
                .putInt("total_coins", savedCoins + coins)
                .putInt("best_score", Math.max(bestScore, score))
                .putInt("current_level", Math.min(nextLevel, 10))
                .putInt("unlocked_level",
                        Math.max(prefs.getInt("unlocked_level", 1), nextLevel))
                .putInt("stars_level_" + getLevelNumber(), stars)
                .apply();

        runOnUiThread(() -> {
            TextView txtWinScore = findViewById(R.id.txtWinScore);
            TextView txtWinCoins = findViewById(R.id.txtWinCoins);
            View winLayout = findViewById(R.id.winLayout);

            if (isKurdish) {
                if (txtWinScore != null) {
                    txtWinScore.setText("ئامارەکەت: " + toKurdish(score));
                }

                if (txtWinCoins != null) {
                    txtWinCoins.setText("🪙 سکە: " + toKurdish(coins));
                }
            } else {
                if (txtWinScore != null) {
                    txtWinScore.setText("Your Score: " + score);
                }

                if (txtWinCoins != null) {
                    txtWinCoins.setText("🪙 Coins: " + coins);
                }
            }

            if (winLayout != null) {
                winLayout.setVisibility(View.VISIBLE);

                winLayout.setScaleX(0.7f);
                winLayout.setScaleY(0.7f);
                winLayout.setAlpha(0f);
                winLayout.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .alpha(1f)
                        .setDuration(350)
                        .start();
            }
        });
    }

    protected String toKurdish(int n) {
        String[] k = {"٠","١","٢","٣","٤","٥","٦","٧","٨","٩"};
        StringBuilder sb = new StringBuilder();

        for (char c : String.valueOf(n).toCharArray()) {
            sb.append(Character.isDigit(c) ? k[c - '0'] : c);
        }

        return sb.toString();
    }

    @Override
    public void onPowerNeeded() {

        runOnUiThread(() -> {
            prefs = getSharedPreferences("game_prefs", MODE_PRIVATE);

            View powerChoiceLayout = findViewById(R.id.powerChoiceLayout);

            TextView txtUseHeart = findViewById(R.id.txtUseHeart);


            int hearts = prefs.getInt("extra_hearts", 0);


            if (txtUseHeart != null) {

                if (isKurdish) {
                    txtUseHeart.setText(
                            "❤️ ژیان (" + toKurdish(hearts) + ")"
                    );
                } else {
                    txtUseHeart.setText(
                            "❤️ Use Heart (" + hearts + ")"
                    );
                }
            }


            if (powerChoiceLayout != null) {
                powerChoiceLayout.setVisibility(View.VISIBLE);
                powerChoiceLayout.bringToFront();
            }
        });
    }

    @Override
    protected void onPause() {

        super.onPause();
        if (gameView != null) {
            gameView.pause();
        }
        MusicManager.pauseMusic();
    }
}