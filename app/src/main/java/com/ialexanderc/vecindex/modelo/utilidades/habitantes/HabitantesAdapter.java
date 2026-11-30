package com.ialexanderc.vecindex.modelo.utilidades.habitantes;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.PopupMenu;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.databinding.ItemHabitanteBinding;
import com.ialexanderc.vecindex.modelo.representante.Integrante;
import com.ialexanderc.vecindex.modelo.utilidades.inicioHab.ItemsInicioHab;

import java.util.List;
import java.util.function.Consumer;

public class HabitantesAdapter extends RecyclerView.Adapter<HabitantesAdapter.HabitanteViewHolder> {
    private List<Integrante> items;
    private final Consumer<Integrante> eliminar;

    public HabitantesAdapter(List<Integrante> items, Consumer<Integrante> eliminar) {
        this.items = items;
        this.eliminar = eliminar;
    }

    public void actualizar(List<Integrante> nuevos) {
        items = nuevos;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public HabitanteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new HabitanteViewHolder(ItemHabitanteBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull HabitanteViewHolder holder, int position) {
        holder.bind(items.get(position), eliminar);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class HabitanteViewHolder extends RecyclerView.ViewHolder {
        private final ItemHabitanteBinding binding;

        public HabitanteViewHolder(@NonNull ItemHabitanteBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Integrante integrante, Consumer<Integrante> eliminar) {
            binding.txtHabNombre.setText(integrante.getNombre());
            binding.txtHabCorreo.setText(integrante.getCorreo());
            binding.txtHabFecha.setText(binding.getRoot().getContext().getString(R.string.miembro_desde,
                    ItemsInicioHab.fechaCorta(integrante.getFecha_ingreso())));
            binding.getRoot().setOnLongClickListener(v -> {
                PopupMenu menu = new PopupMenu(v.getContext(), v);
                menu.inflate(R.menu.menu_habitante);
                menu.setOnMenuItemClickListener(opcion -> {
                    eliminar.accept(integrante);
                    return true;
                });
                menu.show();
                return true;
            });
        }
    }
}
