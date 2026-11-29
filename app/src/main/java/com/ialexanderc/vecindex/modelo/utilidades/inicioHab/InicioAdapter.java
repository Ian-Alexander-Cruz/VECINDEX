package com.ialexanderc.vecindex.modelo.utilidades.inicioHab;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ialexanderc.vecindex.databinding.ItemEncuestaBinding;
import com.ialexanderc.vecindex.databinding.ItemPeticionBinding;
import com.ialexanderc.vecindex.databinding.ItemPublicacionBinding;
import com.ialexanderc.vecindex.modelo.general.Publicacion;

import java.util.List;
import java.util.function.Consumer;

public class InicioAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private List<ItemsInicioHab> items;
    private Consumer<ItemsInicioHab> accion;

    public InicioAdapter(List<ItemsInicioHab> items, Consumer<ItemsInicioHab> accion) {
        this.items = items;
        this.accion = accion;
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position).getTipoItem();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == ItemsInicioHab.PUBLICACIONES)
            return new PublicacionViewHolder(ItemPublicacionBinding.inflate(inflater, parent, false));
        if (viewType == ItemsInicioHab.ENCUESTAS)
            return new EncuestaViewHolder(ItemEncuestaBinding.inflate(inflater, parent, false));
        return new PeticionViewHolder(ItemPeticionBinding.inflate(inflater, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        ItemsInicioHab item = items.get(position);
        if (holder instanceof PublicacionViewHolder) {
            ((PublicacionViewHolder) holder).bind((Publicacion) item, accion);
        } else if (holder instanceof EncuestaViewHolder) {
            ((EncuestaViewHolder) holder).bind();
        } else {
            ((PeticionViewHolder) holder).bind();
        }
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

        public void bind(Publicacion publicacion, Consumer<ItemsInicioHab> accion) {
            binding.txtPubTitulo.setText(publicacion.getTitulo());
            binding.txtPubFecha.setText(publicacion.getFechaCreacion());

            if (publicacion.getDescripcion() == null || publicacion.getDescripcion().isEmpty()) {
                binding.txtPubDesc.setVisibility(View.GONE);
            } else {
                binding.txtPubDesc.setText(publicacion.getDescripcion());
                binding.txtPubDesc.setVisibility(View.VISIBLE);
            }

            if (publicacion.getImagen() == null || publicacion.getImagen().isEmpty()) {
                binding.imgPubFoto.setImageResource(android.R.drawable.ic_menu_camera);
            } else {
                binding.imgPubFoto.setImageURI(Uri.parse(publicacion.getImagen()));
            }

            binding.getRoot().setOnClickListener(a -> accion.accept(publicacion));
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