package com.ialexanderc.vecindex.modelo.utilidades.membresias;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.databinding.ItemSolicitudComunidadBinding;
import com.ialexanderc.vecindex.modelo.habitante.Membresia;

import java.util.List;

public class SolicitudesAdapter extends RecyclerView.Adapter<SolicitudesAdapter.SolicitudesViewHolder> {
    private List<Membresia> solicitudes;

    public SolicitudesAdapter(List<Membresia> solicitudes){
        this.solicitudes = solicitudes;
    }

    @NonNull
    @Override
    public SolicitudesViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemSolicitudComunidadBinding binding = ItemSolicitudComunidadBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new SolicitudesViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull SolicitudesViewHolder holder, int position) {
        holder.bind(solicitudes.get(position));
    }

    @Override
    public int getItemCount() {
        return solicitudes.size();
    }


    public static class SolicitudesViewHolder extends RecyclerView.ViewHolder{
        private ItemSolicitudComunidadBinding binding;

        public SolicitudesViewHolder(@NonNull ItemSolicitudComunidadBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Membresia solicitud){
            binding.txtSolNombre.setText(solicitud.getComunidad());
            binding.txtSolEstado.setText(solicitud.getEstado());
            binding.txtSolFecha.setText(binding.getRoot().getContext().getString(R.string.solicitada_el, solicitud.getFechaCorta()));
        }
    }
}
