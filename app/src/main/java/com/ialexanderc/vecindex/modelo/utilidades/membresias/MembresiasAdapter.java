package com.ialexanderc.vecindex.modelo.utilidades.membresias;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.PopupMenu;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.databinding.ItemComunidadNombreBinding;
import com.ialexanderc.vecindex.databinding.ItemSolicitudComunidadBinding;
import com.ialexanderc.vecindex.databinding.ItemTituloSeccionBinding;
import com.ialexanderc.vecindex.modelo.habitante.Membresia;

import java.util.List;
import java.util.function.Consumer;

public class MembresiasAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private List<ItemInicio> items;
    private Consumer<Membresia> accion;
    private Consumer<Membresia> accionSolicitud;

    public MembresiasAdapter(List<ItemInicio> items, Consumer<Membresia> accion, Consumer<Membresia> accionSolicitud) {
        this.items = items;
        this.accion = accion;
        this.accionSolicitud = accionSolicitud;
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position).gettipoItem();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == ItemInicio.TIPO_TITULO)
            return new TituloViewHolder(ItemTituloSeccionBinding.inflate(inflater, parent, false));
        if (viewType == ItemInicio.TIPO_COMUNIDAD)
            return new ComunidadViewHolder(ItemComunidadNombreBinding.inflate(inflater, parent, false));
        return new SolicitudViewHolder(ItemSolicitudComunidadBinding.inflate(inflater, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        ItemInicio item = items.get(position);
        if (holder instanceof TituloViewHolder) {
            ((TituloViewHolder) holder).bind((Titulo) item);
        } else if (holder instanceof ComunidadViewHolder) {
            ((ComunidadViewHolder) holder).bind((Membresia) item, accion);
        } else {
            ((SolicitudViewHolder) holder).bind((Membresia) item, accionSolicitud);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class TituloViewHolder extends RecyclerView.ViewHolder {
        private ItemTituloSeccionBinding binding;

        public TituloViewHolder(@NonNull ItemTituloSeccionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Titulo titulo) {
            binding.txtTitulo.setText(titulo.getTexto());
        }
    }

    public static class ComunidadViewHolder extends RecyclerView.ViewHolder {
        private ItemComunidadNombreBinding binding;

        public ComunidadViewHolder(@NonNull ItemComunidadNombreBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Membresia membresia, Consumer<Membresia> accion) {
            binding.txtComNombre.setText(membresia.getComunidad());
            binding.txtComFecha.setText(binding.getRoot().getContext().getString(R.string.miembro_desde, membresia.getFechaCorta()));
            binding.getRoot().setOnClickListener(v -> accion.accept(membresia));
        }
    }

    public static class SolicitudViewHolder extends RecyclerView.ViewHolder {
        private ItemSolicitudComunidadBinding binding;

        public SolicitudViewHolder(@NonNull ItemSolicitudComunidadBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Membresia solicitud, Consumer<Membresia> accion) {
            binding.txtSolNombre.setText(solicitud.getComunidad());
            binding.txtSolEstado.setText(solicitud.getEstado());
            binding.txtSolFecha.setText(binding.getRoot().getContext().getString(R.string.solicitada_el, solicitud.getFechaCorta()));
            if(!solicitud.esPendiente()){
                binding.getRoot().setOnClickListener(null);
                binding.getRoot().setClickable(false);
                return;
            }
            binding.getRoot().setOnClickListener(v -> {
                PopupMenu menu = new PopupMenu(v.getContext(), v);
                menu.inflate(R.menu.menu_solicitud);
                menu.setOnMenuItemClickListener(opcion -> {
                    accion.accept(solicitud);
                    return true;
                });
                menu.show();
            });
        }
    }
}
