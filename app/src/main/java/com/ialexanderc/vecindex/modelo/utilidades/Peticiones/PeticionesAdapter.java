package com.ialexanderc.vecindex.modelo.utilidades.Peticiones;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.ialexanderc.vecindex.R;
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
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_peticion, parent, false);
        return new PeticionesViewHolder(view);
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
        private final TextView tipo, estatus, titulo;
        private final MaterialButton apoyar;

        PeticionesViewHolder(@NonNull View itemView) {
            super(itemView);
            tipo    = itemView.findViewById(R.id.txt_pet_tipo);
            estatus = itemView.findViewById(R.id.txt_pet_estatus);
            titulo  = itemView.findViewById(R.id.txt_pet_titulo);
            apoyar  = itemView.findViewById(R.id.btn_apoyar);
        }
        //        <item>Banquetas</item>
        //        <item>Jardines</item>
        //        <item>Suelo</item>
        //        <item>Estetica</item>
        //        <item>Edificios</item>
        //        <item>Calles</item>
        //        <item>Deterioro</item>


        public void bind(Peticion peticion, Consumer<Peticion> alApoyar) {
            String tipoPeticion = "";
            switch (peticion.getIdTipoProblema()){
                case 1:
                    tipoPeticion = "Banquetas";
                    break;
                case 2:
                    tipoPeticion = "Jardines";

                    break;
                case 3:
                    tipoPeticion = "Suelo";
                    break;
                case 4:
                    tipoPeticion = "Estetica";
                    break;
                case 5:
                    tipoPeticion = "Edificios";
                    break;
                case 6:
                    tipoPeticion = "Calles";
                    break;
                case 7:
                    tipoPeticion = "Deterioro";
                    break;
                default:
            }

        }
    }
}
