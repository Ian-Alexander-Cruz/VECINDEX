package com.ialexanderc.vecindex.modelo.utilidades;

import android.app.Application;

import androidx.appcompat.app.AppCompatDelegate;

public class VecindexApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        AppCompatDelegate.setDefaultNightMode(
                getSharedPreferences("theme", MODE_PRIVATE)
                        .getInt("night_mode", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM));
    }
}
