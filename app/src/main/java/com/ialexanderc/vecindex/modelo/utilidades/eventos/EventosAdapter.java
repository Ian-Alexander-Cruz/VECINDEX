package com.ialexanderc.vecindex.modelo.utilidades.eventos;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ialexanderc.vecindex.databinding.ItemEventoBinding;
import com.ialexanderc.vecindex.modelo.general.Evento;

import java.util.List;
import java.util.function.Consumer;

public class EventosAdapter extends RecyclerView.Adapter<EventosAdapter.EventosViewHolder> {

    private List<Evento> eventos;
    private Consumer<Evento> accion;

    public EventosAdapter(List<Evento> eventos, Consumer<Evento> accion) {
        this.eventos = eventos;
        this.accion = accion;
    }

    @NonNull
    @Override
    public EventosViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemEventoBinding binding = ItemEventoBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new EventosViewHolder(binding);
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
        private ItemEventoBinding binding;
        public EventosViewHolder(@NonNull ItemEventoBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Evento evento, Consumer<Evento> accion) {
            binding.txtEvtTitulo.setText(evento.getTitulo());
            binding.txtEvtFecha.setText(evento.getFechaEvento());

            if (evento.getDescripcion() == null || evento.getDescripcion().isEmpty()) {
                binding.txtEvtDesc.setVisibility(View.GONE);
            } else {
                binding.txtEvtDesc.setText(evento.getDescripcion());
                binding.txtEvtDesc.setVisibility(View.VISIBLE);
            }

            binding.txtEvtChat.setVisibility(View.GONE);

            // FALTA: aqui deberia ir el nombre del tipo, no el numero.
            // Falta la tabla ctipoevento para traducir el id a palabra
            binding.txtEvtTipo.setText(String.valueOf(evento.getIdTipoEvento()));

            // El clic manda el objeto completo, no el id
            binding.getRoot().setOnClickListener(a -> accion.accept(evento));
        }
    }
}