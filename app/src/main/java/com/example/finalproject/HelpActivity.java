package com.example.finalproject;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class HelpActivity extends AppCompatActivity {

    private TextView txtTitle, txtContent;
    private View btnBack;

    private boolean isKurdish = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        );

        setContentView(R.layout.activity_help);

        SharedPreferences settings =
                getSharedPreferences("settings_prefs", MODE_PRIVATE);

        isKurdish = settings.getBoolean("is_kurdish", true);

        txtTitle = findViewById(R.id.txtHelpTitle);
        txtContent = findViewById(R.id.txtHelpContent);
        btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());

        setTexts();
    }

    private void setTexts() {

        if (isKurdish) {
            txtTitle.setText("یارمەتی 🎮");

            txtContent.setText(
                    "🎯 ئامانج:\n" +
                            "تۆ دەبێت فڕۆکەکەت بپارێزیت و دوژمنەکان تێکبشکێنیت.\n\n" +

                            "🕹️ چۆنیەتی یاری:\n" +
                            "• بە دەست فڕۆکەکەت بجوڵێنە.\n" +
                            "• خۆکارانە فیشەک دەدات.\n\n" +

                            "❤️ ژیان:\n" +
                            "• هەر کاتێک فیشەک دەهاوێژێت، ژیانێکت کەم دەبێت.\n" +
                            "• ٣ ژیان هەیە.\n\n" +

                            "🪙 سکە:\n" +
                            "• بە کوشتنی دوژمن سکە بەدەست دەهێنیت.\n" +
                            "• سکەکان بۆ کڕینی فڕۆکەی نوێ و دڵی زیاد بەکاربهێنە.\n\n" +

                            "⭐ ئاستەکان:\n" +
                            "• هەر ئاستێک سەختتر دەبێت.\n" +
                            "• دوژمنەکان توندتر دەبن.\n\n" +

                            "🎉 سەرکەوتن:\n" +
                            "• هەموو دوژمنەکان بکوژە بۆ بردنەوە."
            );

        } else {
            txtTitle.setText("Help 🎮");

            txtContent.setText(
                    "🎯 Goal:\n" +
                            "Protect your plane and defeat all enemies.\n\n" +

                            "🕹️ How to Play:\n" +
                            "• Move your plane using touch.\n" +
                            "• Your plane shoots automatically.\n\n" +

                            "❤️ Lives:\n" +
                            "• Each hit reduces your life.\n" +
                            "• You have 3 lives.\n\n" +

                            "🪙 Coins:\n" +
                            "• Earn coins by destroying enemies.\n" +
                            "• Use coins to buy new planes and extra hearts.\n\n" +

                            "⭐ Levels:\n" +
                            "• Each level becomes harder.\n" +
                            "• Enemies become stronger.\n\n" +

                            "🎉 Win:\n" +
                            "• Destroy all enemies to win."
            );
        }
    }
}