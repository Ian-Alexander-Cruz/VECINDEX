package com.ialexanderc.vecindex.modelo.utilidades.habitantes;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.databinding.ItemSolicitudIngresoBinding;
import com.ialexanderc.vecindex.modelo.representante.Integrante;
import com.ialexanderc.vecindex.modelo.utilidades.inicioHab.ItemsInicioHab;

import java.util.List;
import java.util.function.Consumer;

public class SolicitudesAdapter extends RecyclerView.Adapter<SolicitudesAdapter.SolicitudViewHolder> {
    private List<Integrante> items;
    private final Consumer<Integrante> aceptar;
    private final Consumer<Integrante> rechazar;

    public SolicitudesAdapter(List<Integrante> items, Consumer<Integrante> aceptar, Consumer<Integrante> rechazar) {
        this.items = items;
        this.aceptar = aceptar;
        this.rechazar = rechazar;
    }

    public void actualizar(List<Integrante> nuevos) {
        items = nuevos;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SolicitudViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new SolicitudViewHolder(ItemSolicitudIngresoBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull SolicitudViewHolder holder, int position) {
        holder.bind(items.get(position), aceptar, rechazar);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class SolicitudViewHolder extends RecyclerView.ViewHolder {
        private final ItemSolicitudIngresoBinding binding;

        public SolicitudViewHolder(@NonNull ItemSolicitudIngresoBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Integrante solicitud, Consumer<Integrante> aceptar, Consumer<Integrante> rechazar) {
            binding.txtSolNombre.setText(solicitud.getNombre());
            binding.txtSolCorreo.setText(solicitud.getCorreo());
            binding.txtSolFecha.setText(binding.getRoot().getContext().getString(R.string.solicitada_el,
                    ItemsInicioHab.fechaCorta(solicitud.getFecha_solicitud())));
            binding.btnSolAceptar.setOnClickListener(v -> aceptar.accept(solicitud));
            binding.btnSolRechazar.setOnClickListener(v -> rechazar.accept(solicitud));
        }
    }
}
