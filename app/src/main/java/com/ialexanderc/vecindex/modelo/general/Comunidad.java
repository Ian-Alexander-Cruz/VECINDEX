package com.ialexanderc.vecindex.modelo.general;

import android.view.View;
import android.widget.TextView;

import com.ialexanderc.vecindex.R;

public class Comunidad {
    private final String nombre, descripcion, integrantes;

    public Comunidad(String nombre, String descripcion, String integrantes){
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.integrantes = integrantes;
    }
}
