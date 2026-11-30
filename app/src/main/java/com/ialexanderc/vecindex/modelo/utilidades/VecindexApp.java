package com.ialexanderc.vecindex.modelo.utilidades;

import android.app.ActivityManager;
import android.app.Application;
import android.content.Context;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

import org.maplibre.android.MapLibre;
import org.maplibre.android.WellKnownTileServer;

public class VecindexApp extends Application {
    private static boolean mapaListo;

    @Override
    public void onCreate() {
        super.onCreate();
        try {
            MapLibre.getInstance(this, null, WellKnownTileServer.MapLibre);
            mapaListo = true;
        } catch (RuntimeException | UnsatisfiedLinkError e) {
            mapaListo = false;
        }
        AppCompatDelegate.setDefaultNightMode(
                getSharedPreferences("theme", MODE_PRIVATE)
                        .getInt("night_mode", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM));
        String idioma = getSharedPreferences("idioma", MODE_PRIVATE).getString("idioma", null);
        if(idioma != null && AppCompatDelegate.getApplicationLocales().isEmpty()){
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(idioma));
        }
    }

    public static boolean mapaCompatible(Context context){
        ActivityManager administrador = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        return mapaListo && administrador != null
                && administrador.getDeviceConfigurationInfo().reqGlEsVersion >= 0x30000;
    }
}
