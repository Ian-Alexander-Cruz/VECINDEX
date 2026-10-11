package com.ialexanderc.vecindex.modelo.general;

import android.view.View;
import android.widget.TextView;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.modelo.utilidades.ItemLista;

import java.util.function.Consumer;

public class EventoItem implements ItemLista {
    private final Evento evento;
    private final Consumer<Evento> alAbrir;

    public EventoItem(Evento evento, Consumer<Evento> alAbrir) {
        this.evento = evento;
        this.alAbrir = alAbrir;
    }

    @Override
    public int layout() { return R.layout.item_evento; }

    @Override
    public void enlazar(View v) {
        ((TextView) v.findViewById(R.id.txt_evt_tipo)).setText(evento.getTipo());
        ((TextView) v.findViewById(R.id.txt_evt_titulo)).setText(evento.getTitulo());
        ((TextView) v.findViewById(R.id.txt_evt_fecha)).setText(evento.getFecha());
        ((TextView) v.findViewById(R.id.txt_evt_desc)).setText(evento.getDescripcion());
        v.findViewById(R.id.txt_evt_chat).setVisibility(evento.isTieneChat() ? View.VISIBLE : View.GONE);
        v.setOnClickListener(x -> alAbrir.accept(evento));
    }
}