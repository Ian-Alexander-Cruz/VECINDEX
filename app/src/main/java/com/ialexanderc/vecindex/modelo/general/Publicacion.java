package com.ialexanderc.vecindex.modelo.general;

import android.view.View;
import android.widget.TextView;

import com.ialexanderc.vecindex.R;

public class Publicacion{
    private final String titulo, descripcion, fecha;

    public Publicacion(String titulo, String descripcion, String fecha) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.fecha = fecha;
    }
}