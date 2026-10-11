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

    public static void agregarFragmentAlContenedor(Fragment fragment, LinearLayout linearLayoutContenedor, FragmentManager fragmentManager) {
        if (linearLayoutContenedor == null || fragmentManager == null || fragment == null) return;

        Context context = linearLayoutContenedor.getContext();
        if (context == null) return;

        LinearLayout contenedorHijo = new LinearLayout(context);
        contenedorHijo.setId(View.generateViewId());

        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        contenedorHijo.setLayoutParams(layoutParams);

        linearLayoutContenedor.addView(contenedorHijo);

        fragmentManager.beginTransaction()
                .add(contenedorHijo.getId(), fragment)
                .commit();
    }

    public static void limpiarContenedor(LinearLayout linearLayoutContenedor) {
        linearLayoutContenedor.removeAllViews();
    }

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