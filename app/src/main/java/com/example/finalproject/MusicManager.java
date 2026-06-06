package com.example.finalproject;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.MediaPlayer;

public class MusicManager {

    private static MediaPlayer mediaPlayer;

    public static void playMusic(Context context, int musicResId, boolean loop) {
        SharedPreferences settingsPrefs =
                context.getSharedPreferences("settings_prefs", Context.MODE_PRIVATE);

        boolean musicOn = settingsPrefs.getBoolean("music_on", true);
        if (!musicOn) return;

        stopMusic();

        mediaPlayer = MediaPlayer.create(context, musicResId);
        if (mediaPlayer != null) {
            mediaPlayer.setLooping(loop);
            mediaPlayer.start();
        }
    }

    public static void pauseMusic() {
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
        }
    }

    public static void resumeMusic(Context context) {
        SharedPreferences settingsPrefs =
                context.getSharedPreferences("settings_prefs", Context.MODE_PRIVATE);

        boolean musicOn = settingsPrefs.getBoolean("music_on", true);
        if (!musicOn) return;

        if (mediaPlayer != null) {
            mediaPlayer.start();
        }
    }

    public static void stopMusic() {
        if (mediaPlayer != null) {
            try {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.stop();
                }
            } catch (Exception ignored) {
            }

            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}