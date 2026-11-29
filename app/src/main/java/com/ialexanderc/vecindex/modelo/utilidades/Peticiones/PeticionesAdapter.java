package com.ialexanderc.vecindex.modelo.utilidades.Peticiones;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.databinding.ItemPeticionBinding;
import com.ialexanderc.vecindex.modelo.general.Peticion;

import java.util.List;
import java.util.function.Consumer;

public class PeticionesAdapter extends RecyclerView.Adapter<PeticionesAdapter.PeticionesViewHolder> {
    private List<Peticion> peticiones;
    private final Consumer<Peticion> alApoyar;
    public PeticionesAdapter(List<Peticion> peticiones, Consumer<Peticion> alApoyar) {
        this.peticiones = peticiones;
        this.alApoyar = alApoyar;
    }

    @NonNull
    @Override
    public PeticionesViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPeticionBinding binding = ItemPeticionBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new PeticionesAdapter.PeticionesViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull PeticionesViewHolder holder, int position) {
        holder.bind(peticiones.get(position), alApoyar);
    }

    @Override public int getItemCount() { return peticiones.size(); }

    public void mostrar(List<Peticion> nuevas) {
        peticiones = nuevas;
        notifyDataSetChanged();
    }

    public static class PeticionesViewHolder extends RecyclerView.ViewHolder {

        TextView tipo, estatus, titulo;
        MaterialButton apoyar;

        public PeticionesViewHolder(@NonNull ItemPeticionBinding binding) {
            super(binding.getRoot());
            tipo = binding.txtPetTipo;
            estatus = binding.txtPetEstatus;
            titulo = binding.txtPetTitulo;
            apoyar = binding.btnApoyar;
        }

        public void bind(Peticion peticion, Consumer<Peticion> accion) {
            titulo.setText(peticion.getTitulo());

            // tipo_peticion tiene en la posición 0 "Select an option"; los tipos son 1..7
            String[] tipos = itemView.getResources().getStringArray(R.array.tipo_peticion);
            int idTipo = peticion.getIdTipoProblema();
            tipo.setText(idTipo > 0 && idTipo < tipos.length ? tipos[idTipo] : tipos[0]);

            estatus.setText(textoEstatus(itemView.getContext(), peticion.getIdEstatus()));

            apoyar.setText(R.string.apoyar);
            apoyar.setOnClickListener(v -> {
                if (accion != null) accion.accept(peticion);
            });
        }

        private static String textoEstatus(Context ctx, int id) {
            switch (id) {
                case 2: return ctx.getString(R.string.en_revision);
                case 3: return ctx.getString(R.string.en_proceso);
                case 4: return ctx.getString(R.string.resuelta);
                default: return ctx.getString(R.string.pendiente);
            }
        }
    }
}
