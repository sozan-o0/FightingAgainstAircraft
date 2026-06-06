package com.example.finalproject;

import android.content.Context;
import android.graphics.*;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

import java.util.*;

public class GameView extends SurfaceView implements SurfaceHolder.Callback, Runnable {

    private Thread gameThread;
    private volatile boolean playing = false, paused = false;

    private int screenW, screenH;

    private Bitmap bmpPlayer, bmpEnemy, bmpMissile, bmpEnemyMissile, bmpBurn, bmpBackground, bmpBoss;

    private float playerX, playerY, touchOffsetX;
    private static final int PLAYER_W = 180, PLAYER_H = 130;

    private final List<RectF> playerMissiles = new ArrayList<>();
    private final List<RectF> enemyMissiles = new ArrayList<>();
    private static final int MISS_W = 22, MISS_H = 55;
    private static final float PLAYER_MISS_SPD = 18f;
    private long lastPlayerShot = 0;

    private static final int ENEMY_W = 160, ENEMY_H = 115;
    private static final int BOSS_W = 400, BOSS_H = 280;

    private final List<Enemy> enemies = new ArrayList<>();
    private long lastEnemySpawn = 0;
    private final Random rnd = new Random();

    private final List<Burn> burns = new ArrayList<>();
    private static final long BURN_DURATION = 600;

    private int level = 1;
    private int bgResId = R.drawable.img;
    private int enemyResId = R.drawable.plane2;

    private float enemySpeedX, enemySpeedY, enemyMissileSpeed;
    private long playerShootInterval, enemySpawnInterval, enemyShootInterval;
    private int maxEnemies = 5, enemyMovePattern = 0, enemyHP = 1;

    private float circleAngle = 0f, circleSpeed = 0f;
    private float snakeTime = 0f, snakeSpeed = 0f;

    private int enemiesKilled = 0, enemiesSpawned = 0;
    private int lives = 3, score = 0, coins = 0;

    private boolean gameOver = false, levelWon = false;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hpBgPaint = new Paint();
    private final Paint hpPaint = new Paint();
    private final Paint hpBorderPaint = new Paint();

    public interface GameCallback {
        void onScoreChanged(int score, int coins);
        void onLivesChanged(int lives);
        void onGameOver(int score, int coins);
        void onLevelWon(int score, int coins);
        void onEnemyKilled(int killed, int total);
        void onPowerNeeded();
    }

    private GameCallback callback;

    public GameView(Context context) {
        super(context);
        getHolder().addCallback(this);
        setFocusable(true);
        initPaints();
    }

    public GameView(Context context, android.util.AttributeSet attrs) {
        super(context, attrs);
        getHolder().addCallback(this);
        setFocusable(true);
        initPaints();
    }

    public GameView(Context context, android.util.AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        getHolder().addCallback(this);
        setFocusable(true);
        initPaints();
    }

    private void initPaints() {
        hpBgPaint.setColor(0xFFFF0000);
        hpBgPaint.setStyle(Paint.Style.FILL);

        hpPaint.setColor(0xFF00FF00);
        hpPaint.setStyle(Paint.Style.FILL);

        hpBorderPaint.setColor(0xFFFFFFFF);
        hpBorderPaint.setStyle(Paint.Style.STROKE);
        hpBorderPaint.setStrokeWidth(3f);
    }

    public void setCallback(GameCallback cb) {
        this.callback = cb;
    }

    public void setLevel(int level, int bgResId, int enemyResId) {
        this.level = level;
        this.bgResId = bgResId;
        this.enemyResId = enemyResId;
        applyLevelConfig();
    }

    public void pauseGame() {
        paused = true;
    }

    public void resumeGame() {
        paused = false;

        if (!playing) {
            resume();
        }
    }

    public boolean isPaused() {
        return paused;
    }

    public int getScore() {
        return score;
    }

    public int getCoins() {
        return coins;
    }
    public boolean spendCoins(int amount) {
        if (coins >= amount) {
            coins -= amount;

            if (callback != null) {
                callback.onScoreChanged(score, coins);
            }

            return true;
        }

        return false;
    }

    private void applyLevelConfig() {
        switch (level) {
            case 1:
                maxEnemies = 5;
                enemyHP = 3;
                enemySpeedX = 3f;
                enemySpeedY = 1.5f;
                enemyMissileSpeed = 7f;
                playerShootInterval = 450;
                enemySpawnInterval = 2200;
                enemyShootInterval = 2000;
                enemyMovePattern = 0;
                circleSpeed = 0f;
                snakeSpeed = 0f;
                break;

            case 2:
                maxEnemies = 8;
                enemyHP = 2;
                enemySpeedX = 2f;
                enemySpeedY = 1.5f;
                enemyMissileSpeed = 5f;
                playerShootInterval = 420;
                enemySpawnInterval = 0;
                enemyShootInterval = 4500;
                enemyMovePattern = 5;
                circleSpeed = 0f;
                snakeSpeed = 0f;
                break;

            case 3:
                maxEnemies = 12;
                enemyHP = 1;
                enemySpeedX = 5f;
                enemySpeedY = 0f;
                enemyMissileSpeed = 5f;
                playerShootInterval = 400;
                enemySpawnInterval = 0;
                enemyShootInterval = 2000;
                enemyMovePattern = 6;
                circleSpeed = 0f;
                snakeSpeed = 0f;
                break;

            case 4:
                maxEnemies = 13;
                enemyHP = 1;
                enemySpeedX = 0f;
                enemySpeedY = 0f;
                enemyMissileSpeed = 7f;
                playerShootInterval = 360;
                enemySpawnInterval = 0;
                enemyShootInterval = 1800;
                enemyMovePattern = 9;
                circleSpeed = 0.025f;
                snakeSpeed = 0f;
                break;

            case 5:
                maxEnemies = 12;
                enemyHP = 1;
                enemySpeedX = 0f;
                enemySpeedY = 0f;
                enemyMissileSpeed = 7f;
                playerShootInterval = 380;
                enemySpawnInterval = 0;
                enemyShootInterval = 1800;
                enemyMovePattern = 8;
                circleSpeed = 0.025f;
                snakeSpeed = 0f;
                break;

            case 6:
                maxEnemies = 12;
                enemyHP = 2;
                enemySpeedX = 0f;
                enemySpeedY = 5f;
                enemyMissileSpeed = 5f;
                playerShootInterval = 400;
                enemySpawnInterval = 0;
                enemyShootInterval = 3500;
                enemyMovePattern = 7;
                circleSpeed = 0f;
                snakeSpeed = 0f;
                break;

            case 7:
                maxEnemies = 14;
                enemyHP = 2;
                enemySpeedX = 9f;
                enemySpeedY = 4.5f;
                enemyMissileSpeed = 2f;
                playerShootInterval = 320;
                enemySpawnInterval = 0;
                enemyShootInterval = 3000;
                enemyMovePattern = 5;
                circleSpeed = 0f;
                snakeSpeed = 0f;
                break;

            case 8:
                maxEnemies = 15;
                enemyHP = 3;
                enemySpeedX = 0f;
                enemySpeedY = 0f;
                enemyMissileSpeed = 2f;
                playerShootInterval = 300;
                enemySpawnInterval = 0;
                enemyShootInterval = 3200;
                enemyMovePattern = 10;
                circleSpeed = 0f;
                snakeSpeed = 0.03f;
                break;

            case 9:
                maxEnemies = 16;
                enemyHP = 3;
                enemySpeedX = 5f;
                enemySpeedY = 4f;
                enemyMissileSpeed = 4f;
                playerShootInterval = 280;
                enemySpawnInterval = 2200;
                enemyShootInterval = 2200;
                enemyMovePattern = 14;
                circleSpeed = 0f;
                snakeSpeed = 0f;
                break;

            case 10:
                maxEnemies = 1;
                enemyHP = 50;
                enemySpeedX = 4f;
                enemySpeedY = 0f;
                enemyMissileSpeed = 12f;
                playerShootInterval = 200;
                enemySpawnInterval = 0;
                enemyShootInterval = 600;
                enemyMovePattern = 12;
                circleSpeed = 0f;
                snakeSpeed = 0f;
                break;

            default:
                maxEnemies = 5;
                enemyHP = 1;
                enemySpeedX = 3f;
                enemySpeedY = 1.5f;
                enemyMissileSpeed = 7f;
                playerShootInterval = 450;
                enemySpawnInterval = 2200;
                enemyShootInterval = 2000;
                enemyMovePattern = 0;
                circleSpeed = 0f;
                snakeSpeed = 0f;
        }
    }

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        screenW = getWidth();
        screenH = getHeight();

        if (bmpBackground == null) {
            loadBitmaps();
            resetGame();
        }

        if (!playing) {
            resume();
        }
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {}

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        pause();
    }

    private void loadBitmaps() {
        bmpBackground = scaled(bgResId, screenW, screenH);

        int selectedPlane = getContext()
                .getSharedPreferences("game_prefs", Context.MODE_PRIVATE)
                .getInt("selected_plane", R.drawable.plane1);

        bmpPlayer = scaled(selectedPlane, PLAYER_W, PLAYER_H);

        bmpEnemy = scaled(enemyResId, ENEMY_W, ENEMY_H);

        int selectedMissile;

        if (selectedPlane == R.drawable.playerplane1) {
            selectedMissile = R.drawable.bulletplayer1;
        } else if (selectedPlane == R.drawable.playerplane3) {
            selectedMissile = R.drawable.bulletplayer3;
        } else if (selectedPlane == R.drawable.playerplane4) {
            selectedMissile = R.drawable.bulletplayer4;
        } else if (selectedPlane == R.drawable.playerplane6) {
            selectedMissile = R.drawable.bulletplayer9;
        } else if (selectedPlane == R.drawable.playerplane7) {
            selectedMissile = R.drawable.bulletplayer7;
        } else if (selectedPlane == R.drawable.playerplane8) {
            selectedMissile = R.drawable.missile;
        } else if (selectedPlane == R.drawable.playerplane9) {
            selectedMissile = R.drawable.bulletplayer6;
        } else {
            selectedMissile = R.drawable.missile;
        }

        bmpPlayer = scaled(selectedPlane, PLAYER_W, PLAYER_H);
        bmpMissile = scaled(selectedMissile, MISS_W, MISS_H);
        bmpEnemyMissile = scaled(R.drawable.enemy_missile, MISS_W, MISS_H);
        bmpBurn = scaled(R.drawable.burn2, ENEMY_W, ENEMY_H);
        bmpBoss = scaled(enemyResId, BOSS_W, BOSS_H);
    }

    private Bitmap scaled(int resId, int w, int h) {
        Bitmap b = BitmapFactory.decodeResource(getResources(), resId);
        return Bitmap.createScaledBitmap(b, w, h, true);
    }

    private void resetGame() {
        playerX = screenW / 2f - PLAYER_W / 2f;
        playerY = screenH - PLAYER_H - 40f;

        playerMissiles.clear();
        enemyMissiles.clear();
        enemies.clear();
        burns.clear();


        lives = 3;
        score = 0;
        coins = 0;
        gameOver = false;
        levelWon = false;
        paused = false;

        enemiesKilled = 0;
        enemiesSpawned = 0;
        lastPlayerShot = 0;
        lastEnemySpawn = 0;
        circleAngle = 0f;
        snakeTime = 0f;

        if (callback != null) {
            callback.onScoreChanged(score, coins);
            callback.onLivesChanged(lives);
            callback.onEnemyKilled(0, maxEnemies);
        }
    }

    public void resume() {
        playing = true;
        gameThread = new Thread(this);
        gameThread.start();
    }

    public void pause() {
        playing = false;
        try {
            if (gameThread != null) gameThread.join();
        } catch (InterruptedException ignored) {}
    }

    public void restartGame() {
        resetGame();
        if (!playing) resume();
    }

    @Override
    public void run() {
        while (playing) {
            long start = System.currentTimeMillis();

            if (!gameOver && !levelWon && !paused) update();

            draw();

            long elapsed = System.currentTimeMillis() - start;
            long sleep = 16 - elapsed;

            if (sleep > 0) {
                try {
                    Thread.sleep(sleep);
                } catch (InterruptedException ignored) {}
            }
        }
    }

    private void spawnLevel3Enemies() {
        float hudBottom = 120f * getResources().getDisplayMetrics().density;
        float spacingY = ENEMY_H + 20f;
        float spacingX = ENEMY_W + 15f;
        float leftTargetX = screenW / 2f - spacingX * 2f;
        float rightTargetX = screenW / 2f + spacingX * 0.2f;

        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 2; c++) {
                float targetX = leftTargetX + c * spacingX;
                float targetY = hudBottom + 10f + r * spacingY;
                float startX = -ENEMY_W * 2f - c * spacingX;

                Enemy enemy = new Enemy(startX, targetY, enemySpeedX, 0f,
                        enemyShootInterval, 6, screenW, screenH);
                enemy.setHp(enemyHP);
                enemy.startOffset = (r * 2 + c) * 0.4f;
                enemy.originX = targetX;
                enemy.originY = targetY;
                enemy.isLeftGroup = true;
                enemies.add(enemy);
                enemiesSpawned++;
            }
        }

        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 2; c++) {
                float targetX = rightTargetX + c * spacingX;
                float targetY = hudBottom + 10f + r * spacingY;
                float startX = screenW + ENEMY_W + c * spacingX;

                Enemy enemy = new Enemy(startX, targetY, enemySpeedX, 0f,
                        enemyShootInterval, 6, screenW, screenH);
                enemy.setHp(enemyHP);
                enemy.startOffset = (r * 2 + c) * 0.4f;
                enemy.originX = targetX;
                enemy.originY = targetY;
                enemy.isLeftGroup = false;
                enemies.add(enemy);
                enemiesSpawned++;
            }
        }
    }

    private void spawnLevel4Enemies() {
        float hudBottom = 120f * getResources().getDisplayMetrics().density;
        float spacingY = ENEMY_H + 20f;
        float spacingX = ENEMY_W + 15f;
        float leftTargetX = screenW / 2f - spacingX * 2f;
        float rightTargetX = screenW / 2f + spacingX * 0.2f;

        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 2; c++) {
                float targetX = leftTargetX + c * spacingX;
                float targetY = hudBottom + 10f + r * spacingY;
                float startY = -ENEMY_H * 2f - r * spacingY;

                Enemy enemy = new Enemy(targetX, startY, 0f, enemySpeedY,
                        enemyShootInterval, 7, screenW, screenH);
                enemy.setHp(enemyHP);
                enemy.startOffset = (r * 2 + c) * 0.4f;
                enemy.originX = targetX;
                enemy.originY = targetY;
                enemies.add(enemy);
                enemiesSpawned++;
            }
        }

        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 2; c++) {
                float targetX = rightTargetX + c * spacingX;
                float targetY = hudBottom + 10f + r * spacingY;
                float startY = -ENEMY_H * 2f - r * spacingY;

                Enemy enemy = new Enemy(targetX, startY, 0f, enemySpeedY,
                        enemyShootInterval, 7, screenW, screenH);
                enemy.setHp(enemyHP);
                enemy.startOffset = (r * 2 + c) * 0.4f;
                enemy.originX = targetX;
                enemy.originY = targetY;
                enemies.add(enemy);
                enemiesSpawned++;
            }
        }
    }

    private void spawnLevel5Enemies() {
        float hudBottom = 120f * getResources().getDisplayMetrics().density;
        float centerX = screenW / 2f;
        float centerY = hudBottom + 200f;

        Enemy center = new Enemy(centerX - ENEMY_W / 2f, centerY - ENEMY_H / 2f,
                0f, 0f, enemyShootInterval, 8, screenW, screenH);
        center.setHp(enemyHP);
        center.circleRadius = 0f;
        center.circleCenterX = centerX;
        center.circleCenterY = centerY;
        enemies.add(center);
        enemiesSpawned++;

        float midRadius = 120f;
        for (int i = 0; i < 4; i++) {
            float angle = (float) (i * Math.PI * 2 / 4);
            Enemy enemy = new Enemy(centerX - ENEMY_W / 2f, centerY - ENEMY_H / 2f,
                    0f, 0f, enemyShootInterval, 8, screenW, screenH);
            enemy.setHp(enemyHP);
            enemy.circleRadius = midRadius;
            enemy.circleAngleOffset = angle;
            enemy.circleCenterX = centerX;
            enemy.circleCenterY = centerY;
            enemies.add(enemy);
            enemiesSpawned++;
        }

        float outerRadius = 240f;
        for (int i = 0; i < 7; i++) {
            float angle = (float) (i * Math.PI * 2 / 7);
            Enemy enemy = new Enemy(centerX - ENEMY_W / 2f, centerY - ENEMY_H / 2f,
                    0f, 0f, enemyShootInterval, 8, screenW, screenH);
            enemy.setHp(enemyHP);
            enemy.circleRadius = outerRadius;
            enemy.circleAngleOffset = angle;
            enemy.circleCenterX = centerX;
            enemy.circleCenterY = centerY;
            enemies.add(enemy);
            enemiesSpawned++;
        }
    }

    private void spawnLevel6Enemies() {
        float hudBottom = 120f * getResources().getDisplayMetrics().density;
        float centerX = screenW / 2f;
        float centerY = hudBottom + 220f;
        float scale = 55f;
        int total = 13;

        for (int i = 0; i < total; i++) {
            float t = (float) (i * Math.PI * 2 / total);
            float hx = (float) (scale * 16 * Math.pow(Math.sin(t), 3));
            float hy = -(float) (scale * (
                    13 * Math.cos(t)
                            - 5 * Math.cos(2 * t)
                            - 2 * Math.cos(3 * t)
                            - Math.cos(4 * t)));

            Enemy enemy = new Enemy(centerX + hx - ENEMY_W / 2f,
                    centerY + hy - ENEMY_H / 2f,
                    0f, 0f, enemyShootInterval, 9, screenW, screenH);
            enemy.setHp(enemyHP);
            enemy.circleAngleOffset = t;
            enemy.circleCenterX = centerX;
            enemy.circleCenterY = centerY;
            enemy.heartScale = scale;
            enemies.add(enemy);
            enemiesSpawned++;
        }
    }

    private void spawnLevel8Enemies() {
        float hudBottom = 120f * getResources().getDisplayMetrics().density;
        float centerX = screenW / 2f;
        float startY = hudBottom + 100f;
        float spacing = ENEMY_W + 10f;

        for (int i = 0; i < 15; i++) {
            Enemy enemy = new Enemy(centerX - ENEMY_W / 2f, startY,
                    0f, 0f, enemyShootInterval, 10, screenW, screenH);
            enemy.setHp(enemyHP);
            enemy.snakeIndex = i;
            enemy.circleCenterX = centerX;
            enemy.circleCenterY = startY;
            enemy.snakeSpacing = spacing;
            enemies.add(enemy);
            enemiesSpawned++;
        }
    }

    private void spawnBoss() {
        float hudBottom = 120f * getResources().getDisplayMetrics().density;

        Enemy boss = new Enemy(screenW - BOSS_W, hudBottom + 20f,
                enemySpeedX, 0f, enemyShootInterval, 12, screenW, screenH);
        boss.setHp(enemyHP);
        boss.isBoss = true;
        enemies.add(boss);
        enemiesSpawned++;
    }

    private void update() {
        long now = System.currentTimeMillis();

        if (level == 5 || level == 4) circleAngle += circleSpeed;
        if (level == 8) snakeTime += snakeSpeed;

        if (now - lastPlayerShot > playerShootInterval) {
            float mx = playerX + PLAYER_W / 2f - MISS_W / 2f;
            float my = playerY - MISS_H;
            playerMissiles.add(new RectF(mx, my, mx + MISS_W, my + MISS_H));
            lastPlayerShot = now;
        }

        Iterator<RectF> it = playerMissiles.iterator();
        while (it.hasNext()) {
            RectF m = it.next();
            m.offset(0, -PLAYER_MISS_SPD);
            if (m.bottom < 0) it.remove();
        }

        if (level == 2 || level == 7) {
            if (enemiesSpawned == 0) {
                int cols = 4;
                int rows = level == 7 ? 4 : 2;
                float spacingX = screenW / (cols + 1f);
                float spacingY = ENEMY_H + 20f;
                float hudBottom = 120f * getResources().getDisplayMetrics().density;

                int count = 0;
                for (int r = 0; r < rows; r++) {
                    for (int c = 0; c < cols; c++) {
                        if (count >= maxEnemies) break;

                        float ex = spacingX * (c + 1) - ENEMY_W / 2f;
                        float ey = hudBottom + 10f + (r * spacingY);

                        Enemy enemy = new Enemy(ex, ey, enemySpeedX, enemySpeedY,
                                enemyShootInterval, 5, screenW, screenH);
                        enemy.setHp(enemyHP);
                        enemy.startOffset = (r * cols + c) * 0.5f;
                        enemy.originX = ex;
                        enemy.originY = ey;
                        enemies.add(enemy);
                        enemiesSpawned++;
                        count++;
                    }
                }
            }
        } else if (level == 3) {
            if (enemiesSpawned == 0) spawnLevel3Enemies();

        } else if (level == 6) {
            if (enemiesSpawned == 0) spawnLevel4Enemies();

        } else if (level == 5) {
            if (enemiesSpawned == 0) spawnLevel5Enemies();

        } else if (level == 4) {
            if (enemiesSpawned == 0) spawnLevel6Enemies();

        } else if (level == 8) {
            if (enemiesSpawned == 0) spawnLevel8Enemies();

        } else if (level == 9) {
            if (enemiesSpawned == 0) {

                float hudBottom = 120f * getResources().getDisplayMetrics().density;

                int cols = 4;
                int rows = 4;
                float spacingX = screenW / (cols + 1f);
                float spacingY = ENEMY_H + 15f;

                int count = 0;

                for (int r = 0; r < rows; r++) {
                    for (int c = 0; c < cols; c++) {
                        if (count >= maxEnemies) break;

                        float targetX = spacingX * (c + 1) - ENEMY_W / 2f;
                        float targetY = hudBottom + 20f + r * spacingY;

                        float startX;
                        if (count < maxEnemies / 2) {
                            startX = -ENEMY_W * 2f; // first half from left
                        } else {
                            startX = screenW + ENEMY_W * 2f; // second half from right
                        }

                        Enemy enemy = new Enemy(
                                startX,
                                targetY,
                                enemySpeedX,
                                enemySpeedY,
                                enemyShootInterval,
                                14,
                                screenW,
                                screenH
                        );

                        enemy.setHp(enemyHP);
                        enemy.originX = targetX;
                        enemy.originY = targetY;
                        enemy.startOffset = count * 0.7f;
                        enemy.snakeIndex = count;
                        enemy.attackState = 0;
                        enemy.lastJump = System.currentTimeMillis();

                        enemies.add(enemy);
                        enemiesSpawned++;
                        count++;
                    }
                }
            }
        } else if (level == 10) {
            if (enemiesSpawned == 0) spawnBoss();

        } else {
            if (enemiesSpawned < maxEnemies &&
                    now - lastEnemySpawn > enemySpawnInterval) {

                float ex = rnd.nextInt(Math.max(1, screenW - ENEMY_W));
                int pattern = enemyMovePattern;
                if (enemyMovePattern == 4) pattern = enemiesSpawned % 4;

                Enemy enemy = new Enemy(ex, -ENEMY_H, enemySpeedX, enemySpeedY,
                        enemyShootInterval, pattern, screenW, screenH);
                enemy.setHp(enemyHP);
                enemies.add(enemy);
                enemiesSpawned++;
                lastEnemySpawn = now;
            }
        }

        Iterator<Enemy> ei = enemies.iterator();
        while (ei.hasNext()) {
            Enemy e = ei.next();

            if (e.pattern == 8) {
                e.x = e.circleCenterX + (float) (Math.cos(circleAngle + e.circleAngleOffset) * e.circleRadius) - ENEMY_W / 2f;
                e.y = e.circleCenterY + (float) (Math.sin(circleAngle + e.circleAngleOffset) * e.circleRadius) - ENEMY_H / 2f;

            } else if (e.pattern == 9) {
                float t = e.circleAngleOffset + circleAngle;
                float hx = (float) (e.heartScale * 16 * Math.pow(Math.sin(t), 3));
                float hy = -(float) (e.heartScale * (
                        13 * Math.cos(t)
                                - 5 * Math.cos(2 * t)
                                - 2 * Math.cos(3 * t)
                                - Math.cos(4 * t)));

                e.x = e.circleCenterX + hx - ENEMY_W / 2f;
                e.y = e.circleCenterY + hy - ENEMY_H / 2f;

            } else if (e.pattern == 10) {
                float t = snakeTime - e.snakeIndex * 0.4f;
                e.x = screenW / 2f + (float) (Math.sin(t * 0.5f) * (screenW / 2f - ENEMY_W)) - ENEMY_W / 2f;
                float hudBottom = 120f * getResources().getDisplayMetrics().density;
                e.y = hudBottom + 80f + e.snakeIndex * (ENEMY_H * 0.8f);

            } else {
                e.update(screenW, screenH, rnd, playerX);
            }

            if (now >= e.nextShotTime) {
                if (e.isBoss) {
                    float cx = e.x + BOSS_W / 2f - MISS_W / 2f;
                    float my = e.y + BOSS_H;

                    enemyMissiles.add(new RectF(cx, my, cx + MISS_W, my + MISS_H));
                    enemyMissiles.add(new RectF(cx - 80f, my, cx - 80f + MISS_W, my + MISS_H));
                    enemyMissiles.add(new RectF(cx + 80f, my, cx + 80f + MISS_W, my + MISS_H));

                } else {
                    float mx;

                    if (level >= 2 && level <= 9) {
                        int side = rnd.nextInt(3);
                        float offset;

                        if (side == 0) offset = ENEMY_W * 0.25f;
                        else if (side == 1) offset = ENEMY_W * 0.50f;
                        else offset = ENEMY_W * 0.75f;

                        mx = e.x + offset - MISS_W / 2f;
                    } else {
                        mx = e.x + ENEMY_W / 2f - MISS_W / 2f;
                    }

                    mx = Math.max(0, Math.min(mx, screenW - MISS_W));
                    float my = e.y + ENEMY_H;

                    enemyMissiles.add(new RectF(mx, my, mx + MISS_W, my + MISS_H));
                }


                e.lastShot = now;

                if (level == 6 || level == 7 || level == 8) {
                    e.nextShotTime = now + e.shootInterval + rnd.nextInt(2500);

                } else if (level == 9) {
                    e.nextShotTime = now + e.shootInterval + 2000 + rnd.nextInt(1500);

                } else if (level >= 2 && level <= 9) {
                    e.nextShotTime = now + e.shootInterval + rnd.nextInt(1200);

                } else {
                    e.nextShotTime = now + e.shootInterval;
                }
            }

            if (!e.isBoss && e.y > screenH) {
                ei.remove();
                continue;
            }

            int eW = e.isBoss ? BOSS_W : ENEMY_W;
            int eH = e.isBoss ? BOSS_H : ENEMY_H;

            Iterator<RectF> pi = playerMissiles.iterator();
            boolean hit = false;

            while (pi.hasNext()) {
                RectF pm = pi.next();
                RectF eRect = new RectF(e.x, e.y, e.x + eW, e.y + eH);

                if (RectF.intersects(pm, eRect)) {
                    pi.remove();
                    hit = true;
                    break;
                }
            }

            if (hit) {
                e.hp--;

                if (e.hp <= 0) {
                    burns.add(new Burn(e.x, e.y, now));
                    burns.add(new Burn(e.x + eW / 3f, e.y, now - 100));
                    burns.add(new Burn(e.x + eW * 2f / 3f, e.y, now - 200));

                    ei.remove();

                    score += (10 * level);
                    coins += e.isBoss ? 10 : 1;
                    enemiesKilled++;

                    if (callback != null) {
                        callback.onScoreChanged(score, coins);
                        callback.onEnemyKilled(enemiesKilled, maxEnemies);
                    }

                    if (enemiesKilled >= maxEnemies) {
                        levelWon = true;
                        playing = false;

                        if (callback != null) {
                            callback.onLevelWon(score, coins);
                        }
                    }
                } else {
                    burns.add(new Burn(
                            e.x + rnd.nextInt(Math.max(1, eW)),
                            e.y + rnd.nextInt(Math.max(1, eH / 2)),
                            now - (BURN_DURATION - 150)));
                }
            }
        }

        Iterator<RectF> emi = enemyMissiles.iterator();
        while (emi.hasNext()) {
            RectF m = emi.next();
            m.offset(0, enemyMissileSpeed);

            if (m.top > screenH || m.bottom < 0) {
                emi.remove();
                continue;
            }

            RectF playerRect = new RectF(playerX, playerY,
                    playerX + PLAYER_W, playerY + PLAYER_H);

            if (RectF.intersects(m, playerRect)) {
                emi.remove();


                lives--;

                if (callback != null) {
                    callback.onLivesChanged(lives);
                }

                if (lives <= 0) {
                    int extraHearts = getContext()
                            .getSharedPreferences("game_prefs", Context.MODE_PRIVATE)
                            .getInt("extra_hearts", 0);

                    int shields = getContext()
                            .getSharedPreferences("game_prefs", Context.MODE_PRIVATE)
                            .getInt("shield_count", 0);

                    if (extraHearts > 0 || shields > 0) {
                        paused = true;

                        if (callback != null) {
                            callback.onPowerNeeded();
                        }
                    } else {
                        gameOver = true;
                        playing = false;

                        if (callback != null) {
                            callback.onGameOver(score, coins);
                        }
                    }
                }
            }
        }

        burns.removeIf(b -> now - b.startTime > BURN_DURATION);
    }

    private void draw() {
        SurfaceHolder holder = getHolder();
        if (!holder.getSurface().isValid()) return;

        Canvas canvas = holder.lockCanvas();
        if (canvas == null) return;

        try {
            if (bmpBackground != null) canvas.drawBitmap(bmpBackground, 0, 0, paint);
            else canvas.drawColor(android.graphics.Color.BLACK);

            if (bmpPlayer != null) canvas.drawBitmap(bmpPlayer, playerX, playerY, paint);

            if (bmpMissile != null) {
                for (RectF m : playerMissiles) {
                    canvas.drawBitmap(bmpMissile, m.left, m.top, paint);
                }
            }

            for (Enemy e : enemies) {
                if (e.isBoss) {
                    if (bmpBoss != null) canvas.drawBitmap(bmpBoss, e.x, e.y, paint);

                    float barW = BOSS_W;
                    float barH = 18f;
                    float barX = e.x;
                    float barY = e.y - 28f;

                    canvas.drawRect(barX, barY, barX + barW, barY + barH, hpBgPaint);

                    float ratio = (float) e.hp / e.maxHp;

                    if (ratio > 0.6f) hpPaint.setColor(0xFF00FF00);
                    else if (ratio > 0.3f) hpPaint.setColor(0xFFFFAA00);
                    else hpPaint.setColor(0xFFFF4444);

                    canvas.drawRect(barX, barY, barX + barW * ratio, barY + barH, hpPaint);
                    canvas.drawRect(barX, barY, barX + barW, barY + barH, hpBorderPaint);

                    Paint txtPaint = new Paint();
                    txtPaint.setColor(0xFFFFFFFF);
                    txtPaint.setTextSize(14f);
                    txtPaint.setTextAlign(Paint.Align.CENTER);
                    txtPaint.setFakeBoldText(true);

                    canvas.drawText(e.hp + " / " + e.maxHp,
                            barX + barW / 2f,
                            barY + barH - 3f,
                            txtPaint);
                } else {
                    if (bmpEnemy != null) canvas.drawBitmap(bmpEnemy, e.x, e.y, paint);
                }
            }

            if (bmpEnemyMissile != null) {
                for (RectF m : enemyMissiles) {
                    canvas.drawBitmap(bmpEnemyMissile, m.left, m.top, paint);
                }
            }

            if (bmpBurn != null) {
                for (Burn b : burns) {
                    canvas.drawBitmap(bmpBurn, b.x, b.y, paint);
                }
            }

        } finally {
            holder.unlockCanvasAndPost(canvas);
        }
    }
    public void addOneLife() {
        lives = 1;
        gameOver = false;
        levelWon = false;
        paused = false;

        if (callback != null) {
            callback.onLivesChanged(lives);
        }

        if (!playing) {
            resume();
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (gameOver || levelWon || paused) return true;

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                touchOffsetX = event.getX() - playerX;
                break;

            case MotionEvent.ACTION_MOVE:
                float newX = event.getX() - touchOffsetX;
                newX = Math.max(0, Math.min(newX, screenW - PLAYER_W));
                playerX = newX;
                break;
        }

        return true;
    }

    static class Enemy {
        float x, y, speedX, speedY;
        long lastShot, shootInterval, nextShotTime;
        int pattern, hp = 1, maxHp = 1;

        boolean goingRight = true, isBoss = false;
        float zigzagTimer = 0;
        float targetX, targetY;
        long lastJump = 0;
        int screenW, screenH;

        float startOffset = 0f, originX = 0f, originY = 0f;
        boolean isLeftGroup = true, reachedOrigin = false;

        float circleRadius = 0f, circleAngleOffset = 0f;
        float circleCenterX = 0f, circleCenterY = 0f;
        float heartScale = 55f;

        int snakeIndex = 0;
        float snakeSpacing = 0f;
        int attackState = 0;
// 0 = entering
// 1 = waiting at top
// 2 = dropping toward player
// 3 = returning to top

        Enemy(float x, float y, float sx, float sy,
              long si, int pattern, int sw, int sh) {

            this.x = x;
            this.y = y;
            this.speedX = sx;
            this.speedY = sy;
            this.shootInterval = si;
            this.pattern = pattern;
            this.screenW = sw;
            this.screenH = sh;

            this.lastShot = System.currentTimeMillis();
            this.lastJump = System.currentTimeMillis();
            this.nextShotTime = System.currentTimeMillis()
                    + (long) (Math.random() * Math.max(1, si));

            this.targetX = x;
            this.targetY = sh / 4f;
            this.originX = x;
            this.originY = y;
        }

        void setHp(int hp) {
            this.hp = hp;
            this.maxHp = hp;
        }

        void update(int sw, int sh, Random rnd, float playerX) {
            switch (pattern) {
                case 0:
                    updateSideToSide();
                    break;
                case 1:
                    updateZigzag();
                    break;
                case 2:
                    updateDiagonal();
                    break;
                case 3:
                    updateRandomJump(rnd);
                    break;
                case 4:
                    updateMixed(rnd);
                    break;
                case 5:
                    updateFormation();
                    break;
                case 6:
                    updateWindow();
                    break;
                case 7:
                    updateTopDown();
                    break;
                case 11:
                    updateZigzagUp();
                    break;
                case 12:
                    updateBoss();
                    break;
                case 14:
                    updateLevel9Attack(playerX);
                    break;
                default:
                    updateSideToSide();
                    break;
            }
        }

        void updateSideToSide() {
            y += speedY;

            if (goingRight) {
                x += speedX;
                if (x + 160 >= screenW) goingRight = false;
            } else {
                x -= speedX;
                if (x <= 0) goingRight = true;
            }
        }

        void updateZigzag() {
            y += speedY;
            zigzagTimer += speedX;

            x = (screenW / 2f)
                    + (float) (Math.sin(zigzagTimer * 0.05f) * (screenW / 2.5f));
            x = Math.max(0, Math.min(x, screenW - 160));
        }

        void updateZigzagUp() {
            y -= speedY;
            zigzagTimer += speedX;

            x = (screenW / 2f)
                    + (float) (Math.sin(zigzagTimer * 0.05f) * (screenW / 2.5f));
            x = Math.max(0, Math.min(x, screenW - 160));
        }

        void updateDiagonal() {
            x += goingRight ? speedX : -speedX;
            y += speedY * 0.8f;

            if (x + 160 >= screenW) goingRight = false;
            if (x <= 0) goingRight = true;
        }

        void updateRandomJump(Random rnd) {
            long now = System.currentTimeMillis();

            if (now - lastJump > 1500) {
                targetX = rnd.nextInt(Math.max(1, screenW - 160));
                targetY = 50 + rnd.nextInt((int) (screenH * 0.4f));
                lastJump = now;
            }

            float dx = targetX - x;
            float dy = targetY - y;
            float dist = (float) Math.sqrt(dx * dx + dy * dy);

            if (dist > 5) {
                x += (dx / dist) * speedX * 1.5f;
                y += (dy / dist) * speedY * 1.5f;
            }

            y += 0.4f;
        }

        void updateMixed(Random rnd) {
            long now = System.currentTimeMillis();
            int mode = (int) ((now / 3000) % 2);

            if (mode == 0) updateZigzag();
            else updateRandomJump(rnd);
        }

        void updateFormation() {
            long now = System.currentTimeMillis();

            x = originX + (float) (Math.sin(now * 0.001f + startOffset) * 18f);
            y = originY + (float) (Math.cos(now * 0.0008f + startOffset) * 10f);
        }

        void updateWindow() {
            if (!reachedOrigin) {
                float dx = originX - x;
                float dist = Math.abs(dx);

                if (dist < speedX + 1f) {
                    x = originX;
                    reachedOrigin = true;
                } else {
                    x += isLeftGroup ? speedX : -speedX;
                }
            } else {
                long now = System.currentTimeMillis();

                x = originX + (float) (Math.sin(now * 0.001f + startOffset) * 12f);
                y = originY + (float) (Math.cos(now * 0.0008f + startOffset) * 8f);
            }
        }

        void updateTopDown() {
            if (!reachedOrigin) {
                float dy = originY - y;
                float dist = Math.abs(dy);

                if (dist < speedY + 1f) {
                    y = originY;
                    reachedOrigin = true;
                } else {
                    y += speedY;
                }
            } else {
                long now = System.currentTimeMillis();

                x = originX + (float) (Math.sin(now * 0.001f + startOffset) * 12f);
                y = originY + (float) (Math.cos(now * 0.0008f + startOffset) * 8f);
            }
        }

        void updateLevel9Attack(float playerX) {
            long now = System.currentTimeMillis();

            // 0: enter like window movement
            if (attackState == 0) {
                float dx = originX - x;

                if (Math.abs(dx) <= speedX + 1f) {
                    x = originX;
                    y = originY;
                    attackState = 1;
                    lastJump = now;
                } else {
                    x += dx > 0 ? speedX : -speedX;
                }
            }

            // 1: stay stable at top with small movement
            else if (attackState == 1) {
                x = originX + (float) (Math.sin(now * 0.0012f + startOffset) * 25f);
                y = originY + (float) (Math.cos(now * 0.0010f + startOffset) * 10f);

                x = Math.max(0, Math.min(x, screenW - 160));

                // each enemy drops after different delay
                long delay = 4000L + (snakeIndex % 4) * 1000L;

                if (now - lastJump > delay) {
                    attackState = 2;
                }
            }

            // 2: drop toward player
            else if (attackState == 2) {
                float targetX = playerX;

                if (x < targetX) {
                    x += speedX * 1.3f;
                } else if (x > targetX) {
                    x -= speedX * 1.3f;
                }

                y += speedY * 1.3f;

                x = Math.max(0, Math.min(x, screenW - 160));

                if (y > screenH * 0.65f) {
                    attackState = 3;
                }
            }

            // 3: move back smoothly to original top place
            else if (attackState == 3) {
                float dx = originX - x;
                float dy = originY - y;

                float dist = (float) Math.sqrt(dx * dx + dy * dy);

                if (dist <= speedY * 1.5f) {
                    x = originX;
                    y = originY;
                    attackState = 1;
                    lastJump = now;
                } else {
                    x += (dx / dist) * speedX * 1.2f;
                    y += (dy / dist) * speedY * 1.2f;
                }

                x = Math.max(0, Math.min(x, screenW - 160));
            }
        }

        void updateBoss() {
            if (goingRight) {
                x += speedX;
                if (x + 400 >= screenW) goingRight = false;
            } else {
                x -= speedX;
                if (x <= 0) goingRight = true;
            }
        }
    }

    static class Burn {
        float x, y;
        long startTime;

        Burn(float x, float y, long t) {
            this.x = x;
            this.y = y;
            this.startTime = t;
        }
    }
}