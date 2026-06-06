package com.example.finalproject;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;
import android.widget.Toast;
import android.media.MediaPlayer;
import androidx.appcompat.app.AppCompatActivity;

public class QuizActivity extends AppCompatActivity {

    private SharedPreferences prefs;
    private boolean isKurdish = true;
    private String nextLevelClassName;
    private int correctAnswer = 1;

    private TextView txtQuizTitle, txtQuestion, txtAnswer1, txtAnswer2, txtAnswer3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        );

        setContentView(R.layout.activity_quiz);

        prefs = getSharedPreferences("game_prefs", MODE_PRIVATE);

        SharedPreferences settingsPrefs =
                getSharedPreferences("settings_prefs", MODE_PRIVATE);

        isKurdish = settingsPrefs.getBoolean("is_kurdish", true);

        nextLevelClassName = getIntent().getStringExtra("nextLevelClass");
        int quizLevel = getIntent().getIntExtra("quizLevel", 1);

        txtQuizTitle = findViewById(R.id.txtQuizTitle);
        txtQuestion = findViewById(R.id.txtQuestion);
        txtAnswer1 = findViewById(R.id.txtAnswer1);
        txtAnswer2 = findViewById(R.id.txtAnswer2);
        txtAnswer3 = findViewById(R.id.txtAnswer3);

        View btnAnswer1 = findViewById(R.id.btnAnswer1);
        View btnAnswer2 = findViewById(R.id.btnAnswer2);
        View btnAnswer3 = findViewById(R.id.btnAnswer3);

        setupQuestion(quizLevel);

        btnAnswer1.setOnClickListener(v -> checkAnswer(1));
        btnAnswer2.setOnClickListener(v -> checkAnswer(2));
        btnAnswer3.setOnClickListener(v -> checkAnswer(3));
    }

    private void setupQuestion(int level) {

        txtQuizTitle.setText(isKurdish ? "پرسیاری فێرکاری 🎓" : "Learning Question 🎓");

        switch (level) {

            case 1:
                correctAnswer = 2;
                txtQuestion.setText(isKurdish
                        ? "ئەگەر ٢ هاوڕێت هەبێت و هەر یەک ٢ سکەیان هەبێت، کۆی سکەکان چەندە؟"
                        : "If 2 friends each have 2 coins, how many coins are there?");
                txtAnswer1.setText(isKurdish ? "٢" : "2");
                txtAnswer2.setText(isKurdish ? "٤" : "4");
                txtAnswer3.setText(isKurdish ? "٦" : "6");
                break;

            case 2:
                correctAnswer = 1;
                txtQuestion.setText(isKurdish
                        ? "ڕەنگی سوور لە ئاڵای کوردستاندا مانای چییە؟"
                        : "What does the red color in the Kurdistan flag represent?");
                txtAnswer1.setText(isKurdish ? "خوێن و قوربانی" : "Blood and sacrifice");
                txtAnswer2.setText(isKurdish ? "ئاشتی" : "Peace");
                txtAnswer3.setText(isKurdish ? "سروشت" : "Nature");
                break;

            case 3:
                correctAnswer = 1;
                txtQuestion.setText(isKurdish
                        ? "ئەگەر ناوی شیرینییەکە «٩ پارچە کێک» بێت، ئەوە چەند کێکە؟"
                        : "If the cake is called “9 pieces of cake”, how many cakes is it?");
                txtAnswer1.setText(isKurdish ? "٩ کێک" : "9 cakes");
                txtAnswer2.setText(isKurdish ? "٣ کێک" : "3 cakes");
                txtAnswer3.setText(isKurdish ? "١ کێک" : "1 cake");
                break;

            case 4:
                correctAnswer = 2;
                txtQuestion.setText(isKurdish
                        ? "ڕووەک بۆ گەشەکردن پێویستی بە چی هەیە؟"
                        : "What does a plant need to grow?");
                txtAnswer1.setText(isKurdish ? "تەنها تاریکی" : "Only darkness");
                txtAnswer2.setText(isKurdish ? "ئاو و ڕووناکی" : "Water and light");
                txtAnswer3.setText(isKurdish ? "تەنها بەفر" : "Only snow");
                break;

            case 5:
                correctAnswer = 1;
                txtQuestion.setText(isKurdish
                        ? "لە یارییەکەدا تۆ چی کۆنترۆڵ دەکەیت؟"
                        : "What do you control in the game?");
                txtAnswer1.setText(isKurdish ? "فڕۆکە" : "Plane");
                txtAnswer2.setText(isKurdish ? "ماسی" : "Fish");
                txtAnswer3.setText(isKurdish ? "دار" : "Tree");
                break;

            case 6:
                correctAnswer = 3;
                txtQuestion.setText(isKurdish
                        ? "لە تۆپی پێدا، بە چی تۆپەکە لێ دەدرێت؟"
                        : "In football, what do players mostly use to kick the ball?");
                txtAnswer1.setText(isKurdish ? "دەست" : "Hand");
                txtAnswer2.setText(isKurdish ? "سەر" : "Head");
                txtAnswer3.setText(isKurdish ? "پێ" : "Foot");
                break;

            case 7:
                correctAnswer = 1;
                txtQuestion.setText(isKurdish
                        ? "کام شت بۆ وێنەکێشان بەکاردێت؟"
                        : "Which one is used for drawing?");
                txtAnswer1.setText(isKurdish ? "پێنووس/قەڵەم" : "Pencil");
                txtAnswer2.setText(isKurdish ? "دار" : "Tree");
                txtAnswer3.setText(isKurdish ? "چاویلکە" : "Sunglasses");
                break;

            case 8:
                correctAnswer = 2;
                txtQuestion.setText(isKurdish
                        ? "کام گیاندار دەتوانێت بفڕێت؟"
                        : "Which animal can fly?");
                txtAnswer1.setText(isKurdish ? "ماسی" : "Fish");
                txtAnswer2.setText(isKurdish ? "کۆتر" : "Bird");
                txtAnswer3.setText(isKurdish ? "پشیلە" : "Cat");
                break;

            case 9:
                correctAnswer = 3;
                txtQuestion.setText(isKurdish
                        ? "بۆ تەندروستی باش، پێویستە چی بکەین؟"
                        : "For good health, what should we do?");
                txtAnswer1.setText(isKurdish ? "زۆر شیرینی بخۆین" : "Eat too many sweets");
                txtAnswer2.setText(isKurdish ? "هەرگیز ئاو نەخۆین" : "Never drink water");
                txtAnswer3.setText(isKurdish ? "ئاو بخۆین و پاکوخاوێن بین" : "Drink water and stay clean");
                break;

            default:
                correctAnswer = 1;
                txtQuestion.setText(isKurdish
                        ? "زۆر باش! ئامادەی ئاستی دواتری؟"
                        : "Great! Are you ready for the next level?");
                txtAnswer1.setText(isKurdish ? "بەڵێ" : "Yes");
                txtAnswer2.setText(isKurdish ? "بەڵێ" : "Yes");
                txtAnswer3.setText(isKurdish ? "بەڵێ" : "Yes");
                break;
        }
    }

    private void checkAnswer(int selectedAnswer) {
        if (selectedAnswer == correctAnswer) {
            int coins = prefs.getInt("total_coins", 0);

            prefs.edit()
                    .putInt("total_coins", coins + 10)
                    .apply();

            Toast.makeText(this,
                    isKurdish ? "وەڵامی ڕاست! +١٠ سکە 🪙" : "Correct! +10 coins 🪙",
                    Toast.LENGTH_SHORT).show();
            MediaPlayer.create(this, R.raw.purchase_sound).start();
        } else {
            MediaPlayer.create(this, R.raw.lose_sound).start();
            Toast.makeText(this,
                    isKurdish ? "وەڵامەکەت ڕاست نییە 😢" : "Your answer is not correct 😢",
                    Toast.LENGTH_SHORT).show();
        }

        openNextLevel();
    }

    private void openNextLevel() {
        try {
            Class<?> nextClass = Class.forName(nextLevelClassName);
            startActivity(new Intent(this, nextClass));
        } catch (Exception e) {
            startActivity(new Intent(this, MainActivity.class));
        }

        finish();
    }
}