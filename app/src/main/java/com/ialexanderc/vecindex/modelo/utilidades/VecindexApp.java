package com.ialexanderc.vecindex.modelo.utilidades;

import android.app.Application;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

import org.maplibre.android.MapLibre;
import org.maplibre.android.WellKnownTileServer;

public class VecindexApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        // MapLibre debe inicializarse antes de inflar cualquier MapView.
        // OpenFreeMap no requiere API key, por eso se pasa null.
        MapLibre.getInstance(this, null, WellKnownTileServer.MapLibre);
        AppCompatDelegate.setDefaultNightMode(
                getSharedPreferences("theme", MODE_PRIVATE)
                        .getInt("night_mode", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM));
        String idioma = getSharedPreferences("idioma", MODE_PRIVATE).getString("idioma", null);
        if(idioma != null && AppCompatDelegate.getApplicationLocales().isEmpty()){
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(idioma));
        }
    }
}
