package com.ialexanderc.vecindex.modelo.general;

import android.view.View;
import android.widget.TextView;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.modelo.utilidades.ItemLista;

public class Publicacion implements ItemLista {
    private final String titulo, descripcion, fecha;

    public Publicacion(String titulo, String descripcion, String fecha) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.fecha = fecha;
    }

    @Override
    public int layout() { return R.layout.item_publicacion; }

    @Override
    public void enlazar(View v) {
        ((TextView) v.findViewById(R.id.txt_pub_titulo)).setText(titulo);
        ((TextView) v.findViewById(R.id.txt_pub_desc)).setText(descripcion);
        ((TextView) v.findViewById(R.id.txt_pub_fecha)).setText(fecha);
    }
}