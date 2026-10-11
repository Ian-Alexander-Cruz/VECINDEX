package com.ialexanderc.vecindex.modelo.general;

import android.view.View;
import android.widget.TextView;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.modelo.utilidades.ItemLista;

import java.util.function.Consumer;

public class Evento implements ItemLista {
    private final String titulo, tipo, descripcion, fecha;
    private final boolean tieneChat;
    private final Consumer<Evento> alAbrir;

    public Evento(String titulo, String tipo, String descripcion, String fecha,
                  boolean tieneChat, Consumer<Evento> alAbrir) {
        this.titulo = titulo;
        this.tipo = tipo;
        this.descripcion = descripcion;
        this.fecha = fecha;
        this.tieneChat = tieneChat;
        this.alAbrir = alAbrir;
    }

    public String getTitulo() { return titulo; }
    public String getTipo() { return tipo; }
    public String getDescripcion() { return descripcion; }
    public String getFecha() { return fecha; }
    public boolean isTieneChat() { return tieneChat; }

    @Override
    public int layout() { return R.layout.item_evento; }

    @Override
    public void enlazar(View v) {
        ((TextView) v.findViewById(R.id.txt_evt_tipo)).setText(tipo);
        ((TextView) v.findViewById(R.id.txt_evt_titulo)).setText(titulo);
        ((TextView) v.findViewById(R.id.txt_evt_fecha)).setText(fecha);
        ((TextView) v.findViewById(R.id.txt_evt_desc)).setText(descripcion);
        v.findViewById(R.id.txt_evt_chat).setVisibility(tieneChat ? View.VISIBLE : View.GONE);
        v.setOnClickListener(x -> alAbrir.accept(this));
    }
}