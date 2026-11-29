package com.ialexanderc.vecindex.modelo.utilidades.membresias;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.databinding.ItemComunidadNombreBinding;
import com.ialexanderc.vecindex.modelo.habitante.Membresia;

import java.util.List;
import java.util.function.Consumer;

public class MembresiasAdapter extends RecyclerView.Adapter<MembresiasAdapter.MembresiasViewHolder> {
    private List<Membresia> membresias;
    private Consumer<Membresia> accion;

    public MembresiasAdapter(List<Membresia> membresias, Consumer<Membresia> accion) {
        this.membresias = membresias;
        this.accion = accion;
    }

    @NonNull
    @Override
    public MembresiasViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemComunidadNombreBinding binding = ItemComunidadNombreBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new MembresiasViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull MembresiasViewHolder holder, int position) {
        Membresia membresia = membresias.get(position);
        holder.bind(membresia, accion);
    }

    @Override
    public int getItemCount() {
        return membresias.size();
    }

    public static class MembresiasViewHolder extends RecyclerView.ViewHolder{
        ItemComunidadNombreBinding binding;

        public MembresiasViewHolder(@NonNull ItemComunidadNombreBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind (Membresia membresia, Consumer<Membresia> accion){
            binding.txtComNombre.setText(membresia.getComunidad());
            binding.txtComFecha.setText(binding.getRoot().getContext().getString(R.string.miembro_desde, membresia.getFechaCorta()));
            binding.getRoot().setOnClickListener(v -> accion.accept(membresia));
        }
    }
}
