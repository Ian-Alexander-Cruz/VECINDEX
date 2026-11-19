package com.ialexanderc.vecindex.modelo.general;

import android.view.View;
import android.widget.TextView;

import com.google.android.material.button.MaterialButton;
import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.modelo.utilidades.ItemLista;

public class Peticion implements ItemLista {
    private final String titulo, tipo, estatus;
    private final int apoyos;
    private final double latitud, longitud;

    public Peticion(String titulo, String tipo, String estatus, int apoyos) {
        this(titulo, tipo, estatus, apoyos, Double.NaN, Double.NaN);
    }

    public Peticion(String titulo, String tipo, String estatus, int apoyos, double latitud, double longitud) {
        this.titulo = titulo;
        this.tipo = tipo;
        this.estatus = estatus;
        this.apoyos = apoyos;
        this.latitud = latitud;
        this.longitud = longitud;
    }

    public String getTitulo() { return titulo; }
    public String getTipo() { return tipo; }
    public String getEstatus() { return estatus; }
    public int getApoyos() { return apoyos; }
    public double getLatitud() { return latitud; }
    public double getLongitud() { return longitud; }
    public boolean tieneUbicacion() { return !Double.isNaN(latitud) && !Double.isNaN(longitud); }

    @Override
    public int layout() { return R.layout.item_peticion; }

    @Override
    public void enlazar(View v) {
        ((TextView) v.findViewById(R.id.txt_pet_titulo)).setText(titulo);
        ((TextView) v.findViewById(R.id.txt_pet_tipo)).setText(tipo);
        ((TextView) v.findViewById(R.id.txt_pet_estatus)).setText(estatus);
        ((MaterialButton) v.findViewById(R.id.btn_apoyar)).setText(v.getContext().getString(R.string.apoyar_formato, apoyos));
    }
}