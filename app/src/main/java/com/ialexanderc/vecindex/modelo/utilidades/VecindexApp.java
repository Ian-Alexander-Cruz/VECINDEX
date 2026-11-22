package com.ialexanderc.vecindex.modelo.utilidades;

import android.app.Application;
import android.content.Context;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

import java.util.Locale;

public class VecindexApp extends Application {

    // Códigos de idioma que entiende la app. Deben coincidir con res/xml/locales_config.xml.
    public static final String IDIOMA_ESPANOL = "es";
    public static final String IDIOMA_INGLES = "en";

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

    /**
     * Idioma que se está viendo ahora mismo.
     * Si el usuario nunca lo cambió, devuelve el del teléfono.
     */
    public static String idiomaActual() {
        LocaleListCompat elegido = AppCompatDelegate.getApplicationLocales();
        if (!elegido.isEmpty()) {
            return elegido.toLanguageTags();
        }
        return Locale.getDefault().getLanguage();
    }

    /**
     * Cambia el idioma de los textos de la app.
     * Android guarda la elección por su cuenta y vuelve a abrir la pantalla,
     * así que no hace falta guardarla en SharedPreferences.
     */
    public static void aplicarIdioma(String codigo) {
        if (codigo == null || codigo.isEmpty()) {
            return;
        }
        LocaleListCompat elegido = AppCompatDelegate.getApplicationLocales();
        if (!elegido.isEmpty() && elegido.toLanguageTags().startsWith(codigo)) {
            return; // Ya está en ese idioma: no se reabre la pantalla.
        }
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(codigo));
    }
}
