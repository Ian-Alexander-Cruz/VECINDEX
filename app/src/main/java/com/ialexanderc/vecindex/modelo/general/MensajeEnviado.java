package com.ialexanderc.vecindex.modelo.general;

import android.view.View;
import android.widget.TextView;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.modelo.utilidades.ItemLista;

public class MensajeEnviado implements ItemLista {
    private final String texto, hora;

    public MensajeEnviado(String texto, String hora) {
        this.texto = texto;
        this.hora = hora;
    }

    @Override
    public int layout() { return R.layout.item_mensaje_enviado; }

    @Override
    public void enlazar(View v) {
        ((TextView) v.findViewById(R.id.txt_msg_texto)).setText(texto);
        ((TextView) v.findViewById(R.id.txt_msg_hora)).setText(hora);
    }
}