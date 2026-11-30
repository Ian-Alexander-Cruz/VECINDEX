package com.ialexanderc.vecindex.modelo.utilidades.comunidad;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.databinding.ItemComunidadNombreBinding;
import com.ialexanderc.vecindex.databinding.ItemSolicitudComunidadBinding;
import com.ialexanderc.vecindex.modelo.general.Comunidad;

import java.util.List;

public class ComunidadRepAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final int TIPO_NORMAL = 1;
    private static final int TIPO_ESTADO = 2;
    private final List<Comunidad> comunidades;
    private final int idEstado;
    private final String estado;
    private final Runnable entrar;

    public ComunidadRepAdapter(List<Comunidad> comunidades, int idEstado, String estado, Runnable entrar) {
        this.comunidades = comunidades;
        this.idEstado = idEstado;
        this.estado = estado;
        this.entrar = entrar;
    }

    @Override
    public int getItemViewType(int position) {
        return idEstado == 1 ? TIPO_NORMAL : TIPO_ESTADO;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == TIPO_NORMAL)
            return new NormalViewHolder(ItemComunidadNombreBinding.inflate(inflater, parent, false));
        return new EstadoViewHolder(ItemSolicitudComunidadBinding.inflate(inflater, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Comunidad comunidad = comunidades.get(position);
        if (holder instanceof NormalViewHolder) {
            ((NormalViewHolder) holder).bind(comunidad, entrar);
        } else {
            ((EstadoViewHolder) holder).bind(comunidad, estado);
        }
    }

    @Override
    public int getItemCount() {
        return comunidades.size();
    }

    public static class NormalViewHolder extends RecyclerView.ViewHolder {
        private final ItemComunidadNombreBinding binding;

        public NormalViewHolder(@NonNull ItemComunidadNombreBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Comunidad comunidad, Runnable entrar) {
            Context contexto = binding.getRoot().getContext();
            binding.txtComNombre.setText(comunidad.getNombre());
            binding.txtComFecha.setText(contexto.getString(R.string.cupo_habitantes, comunidad.getMaximo_habitantes()));
            binding.getRoot().setOnClickListener(v -> entrar.run());
        }
    }

    public static class EstadoViewHolder extends RecyclerView.ViewHolder {
        private final ItemSolicitudComunidadBinding binding;

        public EstadoViewHolder(@NonNull ItemSolicitudComunidadBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Comunidad comunidad, String estado) {
            Context contexto = binding.getRoot().getContext();
            binding.txtSolNombre.setText(comunidad.getNombre());
            binding.txtSolEstado.setText(estado);
            binding.txtSolFecha.setText(contexto.getString(R.string.cupo_habitantes, comunidad.getMaximo_habitantes()));
        }
    }
}
