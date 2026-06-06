package com.example.finalproject;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class StoreActivity extends AppCompatActivity {

    private SharedPreferences prefs;
    private SharedPreferences settingsPrefs;

    private TextView txtStoreTitle, txtCoins;
    private TextView txtPlane1Status, txtPlane2Status, txtPlane3Status, txtPlane4Status, txtPlane5Status, txtPlane6Status, txtPlane7Status;
    private TextView txtPlane1Button, txtPlane2Button, txtPlane3Button, txtPlane4Button, txtPlane5Button, txtPlane6Button, txtPlane7Button;
    private TextView txtHeartTitle, txtHeartButton;

    private View btnPlane1, btnPlane2, btnPlane3, btnPlane4, btnPlane5, btnPlane6, btnPlane7;
    private View btnBuyHeart, btnBack;

    private boolean isKurdish = true;

    private final int PLANE1_PRICE = 0;
    private final int PLANE2_PRICE = 20;
    private final int PLANE3_PRICE = 40;
    private final int PLANE4_PRICE = 100;
    private final int PLANE5_PRICE = 200;
    private final int PLANE6_PRICE = 350;
    private final int PLANE7_PRICE = 700;

    private final int HEART_PRICE = 30;
    private final int SHIELD_PRICE = 50;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        );

        setContentView(R.layout.activity_store);

        prefs = getSharedPreferences("game_prefs", MODE_PRIVATE);
        settingsPrefs = getSharedPreferences("settings_prefs", MODE_PRIVATE);
        isKurdish = settingsPrefs.getBoolean("is_kurdish", true);

        connectViews();
        setupDefaults();
        setupClicks();
        updateUI();
    }

    @Override
    protected void onResume() {
        super.onResume();

        prefs = getSharedPreferences("game_prefs", MODE_PRIVATE);
        settingsPrefs = getSharedPreferences("settings_prefs", MODE_PRIVATE);
        isKurdish = settingsPrefs.getBoolean("is_kurdish", true);

        MusicManager.playMusic(this, R.raw.menu_music, true);
        updateUI();
    }

    private void connectViews() {
        txtStoreTitle = findViewById(R.id.txtStoreTitle);
        txtCoins = findViewById(R.id.txtCoins);

        txtPlane1Status = findViewById(R.id.txtPlane1Status);
        txtPlane2Status = findViewById(R.id.txtPlane2Status);
        txtPlane3Status = findViewById(R.id.txtPlane3Status);
        txtPlane4Status = findViewById(R.id.txtPlane4Status);
        txtPlane5Status = findViewById(R.id.txtPlane5Status);
        txtPlane6Status = findViewById(R.id.txtPlane6Status);
        txtPlane7Status = findViewById(R.id.txtPlane7Status);

        txtPlane1Button = findViewById(R.id.txtPlane1Button);
        txtPlane2Button = findViewById(R.id.txtPlane2Button);
        txtPlane3Button = findViewById(R.id.txtPlane3Button);
        txtPlane4Button = findViewById(R.id.txtPlane4Button);
        txtPlane5Button = findViewById(R.id.txtPlane5Button);
        txtPlane6Button = findViewById(R.id.txtPlane6Button);
        txtPlane7Button = findViewById(R.id.txtPlane7Button);

        btnPlane1 = findViewById(R.id.btnPlane1);
        btnPlane2 = findViewById(R.id.btnPlane2);
        btnPlane3 = findViewById(R.id.btnPlane3);
        btnPlane4 = findViewById(R.id.btnPlane4);
        btnPlane5 = findViewById(R.id.btnPlane5);
        btnPlane6 = findViewById(R.id.btnPlane6);
        btnPlane7 = findViewById(R.id.btnPlane7);

        txtHeartTitle = findViewById(R.id.txtHeartTitle);
        txtHeartButton = findViewById(R.id.txtHeartButton);


        btnBuyHeart = findViewById(R.id.btnBuyHeart);


        btnBack = findViewById(R.id.btnBack);
    }

    private void setupDefaults() {
        if (!prefs.contains("plane1_owned")) {
            prefs.edit()
                    .putBoolean("plane1_owned", true)
                    .putBoolean("plane2_owned", false)
                    .putBoolean("plane3_owned", false)
                    .putBoolean("plane4_owned", false)
                    .putBoolean("plane5_owned", false)
                    .putBoolean("plane6_owned", false)
                    .putBoolean("plane7_owned", false)
                    .putInt("selected_plane", R.drawable.playerplane1)
                    .apply();
        }
    }

    private void setupClicks() {
        if (btnPlane1 != null) {
            btnPlane1.setOnClickListener(v ->
                    buyOrSelectPlane(1, R.drawable.playerplane1, PLANE1_PRICE, "plane1_owned"));
        }

        if (btnPlane2 != null) {
            btnPlane2.setOnClickListener(v ->
                    buyOrSelectPlane(2, R.drawable.playerplane8, PLANE2_PRICE, "plane2_owned"));
        }

        if (btnPlane3 != null) {
            btnPlane3.setOnClickListener(v ->
                    buyOrSelectPlane(3, R.drawable.playerplane4, PLANE3_PRICE, "plane3_owned"));
        }

        if (btnPlane4 != null) {
            btnPlane4.setOnClickListener(v ->
                    buyOrSelectPlane(4, R.drawable.playerplane3, PLANE4_PRICE, "plane4_owned"));
        }

        if (btnPlane5 != null) {
            btnPlane5.setOnClickListener(v ->
                    buyOrSelectPlane(5, R.drawable.playerplane7, PLANE5_PRICE, "plane5_owned"));
        }

        if (btnPlane6 != null) {
            btnPlane6.setOnClickListener(v ->
                    buyOrSelectPlane(6, R.drawable.playerplane6, PLANE6_PRICE, "plane6_owned"));
        }

        if (btnPlane7 != null) {
            btnPlane7.setOnClickListener(v ->
                    buyOrSelectPlane(7, R.drawable.playerplane9, PLANE7_PRICE, "plane7_owned"));
        }

        if (btnBuyHeart != null) {
            btnBuyHeart.setOnClickListener(v -> buyHeart());
        }


        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }
    }

    private void buyOrSelectPlane(int planeNumber, int planeRes, int price, String key) {
        boolean owned = prefs.getBoolean(key, planeNumber == 1);
        int totalCoins = prefs.getInt("total_coins", 0);

        if (owned) {
            prefs.edit()
                    .putInt("selected_plane", planeRes)
                    .apply();

            showToast(isKurdish ? "فڕۆکە هەڵبژێردرا ✅" : "Plane selected ✅");
        } else {
            if (totalCoins >= price) {
                prefs.edit()
                        .putInt("total_coins", totalCoins - price)
                        .putBoolean(key, true)
                        .putInt("selected_plane", planeRes)
                        .apply();

                showToast(isKurdish ? "فڕۆکە کڕدرا ✅" : "Plane purchased ✅");
            } else {
                showToast(isKurdish ? "سکەت بەس نییە 😢" : "Not enough coins 😢");
            }
        }

        updateUI();
    }

    private void buyHeart() {
        int coins = prefs.getInt("total_coins", 0);
        int hearts = prefs.getInt("extra_hearts", 0);

        if (coins >= HEART_PRICE) {
            prefs.edit()
                    .putInt("total_coins", coins - HEART_PRICE)
                    .putInt("extra_hearts", hearts + 1)
                    .apply();

            showToast(isKurdish ? "ژیان زیادکرا ❤️" : "Extra life added ❤️");
            updateUI();
        } else {
            showToast(isKurdish ? "سکەت بەس نییە 😢" : "Not enough coins 😢");
        }
    }

    private void buyShield() {
        int coins = prefs.getInt("total_coins", 0);
        int shield = prefs.getInt("shield_count", 0);

        if (coins >= SHIELD_PRICE) {
            prefs.edit()
                    .putInt("total_coins", coins - SHIELD_PRICE)
                    .putInt("shield_count", shield + 1)
                    .apply();

            showToast(isKurdish ? "قەڵغان زیادکرا 🛡️" : "Shield added 🛡️");
            updateUI();
        } else {
            showToast(isKurdish ? "سکەت بەس نییە 😢" : "Not enough coins 😢");
        }
    }

    private void updateUI() {
        int coins = prefs.getInt("total_coins", 0);
        int selectedPlane = prefs.getInt("selected_plane", R.drawable.playerplane1);

        boolean plane1Owned = prefs.getBoolean("plane1_owned", true);
        boolean plane2Owned = prefs.getBoolean("plane2_owned", false);
        boolean plane3Owned = prefs.getBoolean("plane3_owned", false);
        boolean plane4Owned = prefs.getBoolean("plane4_owned", false);
        boolean plane5Owned = prefs.getBoolean("plane5_owned", false);
        boolean plane6Owned = prefs.getBoolean("plane6_owned", false);
        boolean plane7Owned = prefs.getBoolean("plane7_owned", false);

        if (txtStoreTitle != null)
            txtStoreTitle.setText(isKurdish ? "فرۆشگا" : "Store");

        if (txtCoins != null)
            txtCoins.setText(isKurdish ? toKurdish(coins) : String.valueOf(coins));

        updatePlaneText(txtPlane1Status, txtPlane1Button, plane1Owned,
                selectedPlane == R.drawable.playerplane1, PLANE1_PRICE);

        updatePlaneText(txtPlane2Status, txtPlane2Button, plane2Owned,
                selectedPlane == R.drawable.playerplane8, PLANE2_PRICE);

        updatePlaneText(txtPlane3Status, txtPlane3Button, plane3Owned,
                selectedPlane == R.drawable.playerplane4, PLANE3_PRICE);

        updatePlaneText(txtPlane4Status, txtPlane4Button, plane4Owned,
                selectedPlane == R.drawable.playerplane3, PLANE4_PRICE);

        updatePlaneText(txtPlane5Status, txtPlane5Button, plane5Owned,
                selectedPlane == R.drawable.playerplane7, PLANE5_PRICE);

        updatePlaneText(txtPlane6Status, txtPlane6Button, plane6Owned,
                selectedPlane == R.drawable.playerplane6, PLANE6_PRICE);

        updatePlaneText(txtPlane7Status, txtPlane7Button, plane7Owned,
                selectedPlane == R.drawable.playerplane9, PLANE7_PRICE);

        if (txtHeartTitle != null)
            txtHeartTitle.setText(isKurdish ? "ژیانی زیادە ❤️" : "Extra Life ❤️");

        if (txtHeartButton != null)
            txtHeartButton.setText(isKurdish ? "کڕین ❤️ " + toKurdish(HEART_PRICE) : "Buy ❤️ " + HEART_PRICE);

    }

    private void updatePlaneText(TextView status, TextView buttonText,
                                 boolean owned, boolean selected, int price) {

        if (status == null || buttonText == null) return;

        if (selected) {
            status.setText(isKurdish ? "هەڵبژێردراو ✅" : "Selected ✅");
            buttonText.setText(isKurdish ? "هەڵبژێردراو" : "Selected");
        } else if (owned) {
            status.setText(isKurdish ? "کڕدراوە" : "Owned");
            buttonText.setText(isKurdish ? "هەڵبژاردن" : "Select");
        } else {
            status.setText(isKurdish
                    ? "نرخ: " + toKurdish(price) + " سکە"
                    : "Price: " + price + " coins");

            buttonText.setText(isKurdish
                    ? "کڕین 🪙 " + toKurdish(price)
                    : "Buy 🪙 " + price);
        }
    }

    private String toKurdish(int number) {
        String[] k = {"٠", "١", "٢", "٣", "٤", "٥", "٦", "٧", "٨", "٩"};
        StringBuilder sb = new StringBuilder();

        for (char c : String.valueOf(number).toCharArray()) {
            sb.append(Character.isDigit(c) ? k[c - '0'] : c);
        }

        return sb.toString();
    }

    private void showToast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}