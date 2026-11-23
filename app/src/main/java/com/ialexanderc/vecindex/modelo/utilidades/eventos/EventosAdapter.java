package com.ialexanderc.vecindex.modelo.utilidades.eventos;

import android.media.metrics.Event;
import android.text.Layout;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.databinding.ItemEventoBinding;
import com.ialexanderc.vecindex.modelo.general.Evento;

import java.util.List;
import java.util.function.Consumer;
import java.util.zip.Inflater;

public class EventosAdapter extends RecyclerView.Adapter<EventosAdapter.EventosViewHolder> {
    List<Evento> eventos;
    Consumer<Evento> accion;

    @NonNull
    @Override
    public EventosViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_evento, parent, false);
        return new EventosViewHolder(view);
    }


        @Override
    public void onBindViewHolder(@NonNull EventosViewHolder holder, int position) {
        Evento evento = eventos.get(position);
        holder.bind(evento, accion);
    }

    @Override
    public int getItemCount() {
        return eventos.size();
    }

    public static class EventosViewHolder extends RecyclerView.ViewHolder {

        public EventosViewHolder(@NonNull View itemView) {
            super(itemView);
        }

        public void bind (Evento evento, Consumer<Evento> accion){

        }
    }
}
