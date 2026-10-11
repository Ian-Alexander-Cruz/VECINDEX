package com.ialexanderc.vecindex.modelo.utilidades;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.google.android.material.button.MaterialButton;
import com.ialexanderc.vecindex.R;

public class XMLUtilities {
    public static void irA(FragmentManager fragmentManager, Fragment destino) {
        fragmentManager.beginTransaction()
                .setCustomAnimations(
                        R.anim.deslizar_derecha_entrada,
                        R.anim.deslizar_izquierda_salida,
                        R.anim.deslizar_izquierda_entrada,
                        R.anim.deslizar_derecha_salida)
                .addToBackStack(null)
                .commit();
    }


    public static Intent irAActivityDerecha(Activity origen, Class<?> destino, boolean finish) {
        Intent intent = new Intent(origen, destino);
        origen.startActivity(intent);
        origen.overridePendingTransition(R.anim.deslizar_derecha_entrada, R.anim.deslizar_izquierda_salida);
        if (finish){
            origen.finish();
        }
        return intent;
    }

    public static Intent irAActivityIzquierda(Activity origen, Class<?> destino, boolean finish) {
        Intent intent = new Intent(origen, destino);
        origen.startActivity(intent);
        origen.overridePendingTransition(R.anim.deslizar_izquierda_entrada, R.anim.deslizar_derecha_salida);
        if (finish){
            origen.finish();
        }
        return intent;
    }

    public static void colorearBoton(MaterialButton boton, boolean valido, int colorBoton) {
        int color = valido ? colorBoton : ContextCompat.getColor(boton.getContext(), R.color.rosa);
        boton.setBackgroundTintList(ColorStateList.valueOf(color));
    }
}