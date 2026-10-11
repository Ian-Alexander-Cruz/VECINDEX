package com.ialexanderc.vecindex.modelo.general;

import android.view.View;
import android.widget.TextView;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.modelo.utilidades.ItemLista;

public class Comunidad implements ItemLista {
    private final String nombre, descripcion, integrantes;

    public Comunidad(String nombre, String descripcion, String integrantes){
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.integrantes = integrantes;
    }


    @Override
    public int layout() {
        return R.layout.item_comunidad;
    }

    @Override
    public void enlazar(View v) {
        ((TextView) v.findViewById(R.id.txt_com_nombre)).setText(nombre);
        ((TextView) v.findViewById(R.id.txt_com_desc)).setText(descripcion);
        ((TextView) v.findViewById(R.id.txt_com_integrantes)).setText(integrantes);
    }
}

