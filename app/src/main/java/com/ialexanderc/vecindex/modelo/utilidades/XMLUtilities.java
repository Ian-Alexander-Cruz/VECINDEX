package com.ialexanderc.vecindex.modelo.utilidades;

import android.app.Activity;
import android.content.Intent;

import com.ialexanderc.vecindex.R;

public class XMLUtilities {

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
}