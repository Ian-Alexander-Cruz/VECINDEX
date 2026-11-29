package com.ialexanderc.vecindex.modelo.utilidades.inicioHab;

import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ialexanderc.vecindex.databinding.ItemEncuestaBinding;
import com.ialexanderc.vecindex.databinding.ItemPeticionBinding;
import com.ialexanderc.vecindex.databinding.ItemPublicacionBinding;

import java.util.List;
import java.util.function.Consumer;


//TODO: Cascaron para el recyclerView
public class InicioAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    List<ItemsInicioHab> items;
    Consumer<ItemsInicioHab> accion;

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return null;
    }

    @Override
    public int getItemViewType(int position) {
        return super.getItemViewType(position);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {

    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class PublicacionViewHolder extends RecyclerView.ViewHolder {
        final ItemPublicacionBinding binding;

        public PublicacionViewHolder(@NonNull ItemPublicacionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        //TODO: Publicacion publicacion, Consumer<ItemsInicioHab> accion
        public void bind(){
            //TODO: Lógica aqui la hacen
        }
    }

    public static class EncuestaViewHolder extends RecyclerView.ViewHolder {
        final ItemEncuestaBinding binding;

        public EncuestaViewHolder(@NonNull ItemEncuestaBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        //TODO: Encuesta encuesta, Consumer<ItemsInicioHab> accion
        public void bind(){
            //TODO: Lógica aqui la hacen
        }
    }


    public static class PeticionViewHolder extends RecyclerView.ViewHolder {
        final ItemPeticionBinding binding;

        public PeticionViewHolder(@NonNull ItemPeticionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        //TODO: Peticion peticion, Consumer<ItemsInicioHab> accion
        public void bind(){
            //TODO: Lógica aqui la hacen
        }
    }
}
