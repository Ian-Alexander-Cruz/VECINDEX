package com.ialexanderc.vecindex.modelo.utilidades;

import android.content.Context;
import android.content.SharedPreferences;

import com.ialexanderc.vecindex.modelo.bd.HabitanteDAO;
import com.ialexanderc.vecindex.modelo.bd.IntegranteDAO;

public class Sesion {
    private static final String ARCHIVO = "sesion";
    private static final String TOKEN = "token";
    private static final String ROL = "rol";

    private static SharedPreferences preferencias(Context context){
        return context.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE);
    }

    public static void guardar(Context context, String token, String rol){
        preferencias(context).edit().putString(TOKEN, token).putString(ROL, rol).apply();
    }

    public static String getToken(Context context){
        return preferencias(context).getString(TOKEN, null);
    }

    public static String getRol(Context context){
        return preferencias(context).getString(ROL, null);
    }

    public static void cerrar(Context context){
        preferencias(context).edit().clear().apply();
        Context app = context.getApplicationContext();
        new Thread(() -> {
            HabitanteDAO habitanteDAO = new HabitanteDAO(app);
            habitanteDAO.borrar();
            habitanteDAO.cerrar();

            IntegranteDAO integranteDAO = new IntegranteDAO(app);
            integranteDAO.borrar();
            integranteDAO.cerrar();
        }).start();
    }
}
