package com.ialexanderc.vecindex.modelo.general;

import android.view.View;
import android.widget.TextView;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.modelo.utilidades.ItemLista;

public class MensajeRecibido implements ItemLista {
    private final String autor, texto, hora;

    public MensajeRecibido(String autor, String texto, String hora) {
        this.autor = autor;
        this.texto = texto;
        this.hora = hora;
    }


    @Override
    public int layout() { return R.layout.item_mensaje_recibido; }

    @Override
    public void enlazar(View v) {
        ((TextView) v.findViewById(R.id.txt_msg_autor)).setText(autor);
        ((TextView) v.findViewById(R.id.txt_msg_texto)).setText(texto);
        ((TextView) v.findViewById(R.id.txt_msg_hora)).setText(hora);
    }
}