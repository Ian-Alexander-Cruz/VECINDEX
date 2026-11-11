package com.ialexanderc.vecindex.modelo.general;

import android.view.View;
import android.widget.TextView;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.modelo.utilidades.ItemLista;

public class SeparadorFecha implements ItemLista {
    private final String texto;

    public SeparadorFecha(String texto) { this.texto = texto; }

    @Override
    public int layout() { return R.layout.item_separador_fecha; }

    @Override
    public void enlazar(View v) {
        ((TextView) v.findViewById(R.id.txt_separador)).setText(texto);
    }
}