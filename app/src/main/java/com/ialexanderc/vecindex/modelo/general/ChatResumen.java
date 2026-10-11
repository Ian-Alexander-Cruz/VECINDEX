package com.ialexanderc.vecindex.modelo.general;

import android.view.View;
import android.widget.TextView;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.modelo.utilidades.ItemLista;

public class ChatResumen implements ItemLista {
    private final String titulo, tipo, ultimo, hora;
    private final Runnable alAbrir;

    public ChatResumen(String titulo, String tipo, String ultimo, String hora, Runnable alAbrir) {
        this.titulo = titulo; this.tipo = tipo; this.ultimo = ultimo;
        this.hora = hora; this.alAbrir = alAbrir;
    }

    @Override public int layout() { return R.layout.item_chat; }

    @Override
    public void enlazar(View v) {
        ((TextView) v.findViewById(R.id.txt_chat_titulo)).setText(titulo);
        ((TextView) v.findViewById(R.id.txt_chat_tipo)).setText(tipo);
        ((TextView) v.findViewById(R.id.txt_chat_ultimo)).setText(ultimo);
        ((TextView) v.findViewById(R.id.txt_chat_hora)).setText(hora);
        v.setOnClickListener(x -> alAbrir.run());
    }
}