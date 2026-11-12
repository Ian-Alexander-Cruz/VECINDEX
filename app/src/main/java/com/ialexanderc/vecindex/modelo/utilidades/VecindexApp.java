package com.ialexanderc.vecindex.modelo.utilidades;

import android.app.Application;
import android.content.Context;

import androidx.appcompat.app.AppCompatDelegate;

public class VecindexApp extends Application {

    private static Context contexto;

    public static Context contexto() {
        return contexto;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        contexto = getApplicationContext();
        AppCompatDelegate.setDefaultNightMode(
                getSharedPreferences("theme", MODE_PRIVATE)
                        .getInt("night_mode", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM));
    }
}
