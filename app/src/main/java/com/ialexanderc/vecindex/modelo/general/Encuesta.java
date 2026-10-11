package com.ialexanderc.vecindex.modelo.general;


import android.view.View;
import android.widget.TextView;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.modelo.utilidades.ItemLista;

public class Encuesta implements ItemLista {
    private final String pregunta, cierre;

    public Encuesta(String pregunta, String cierre) {
        this.pregunta = pregunta;
        this.cierre = cierre;
    }

    @Override
    public int layout() { return R.layout.item_encuesta; }

    @Override
    public void enlazar(View v) {
        ((TextView) v.findViewById(R.id.txt_enc_pregunta)).setText(pregunta);
        ((TextView) v.findViewById(R.id.txt_enc_cierre)).setText(cierre);
    }
}
