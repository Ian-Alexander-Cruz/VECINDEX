package com.ialexanderc.vecindex.modelo.utilidades.comunidad;

import android.graphics.Bitmap;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.databinding.ItemBuscarComunidadBinding;
import com.ialexanderc.vecindex.modelo.general.Comunidad;
import com.ialexanderc.vecindex.modelo.utilidades.membresias.MembresiasAdapter;

import java.util.List;
import java.util.function.Consumer;

public class ComunidadesAdapter extends RecyclerView.Adapter<ComunidadesAdapter.ComunidadViewHolder> {
    private List<Comunidad> comunidades;
    private Consumer<Comunidad> accion;

    public ComunidadesAdapter(List<Comunidad> comunidades, Consumer<Comunidad> accion) {
        this.comunidades = comunidades;
        this.accion = accion;
    }

    public void actualizar(List<Comunidad> nuevas){
        comunidades = nuevas;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ComunidadViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ComunidadViewHolder(ItemBuscarComunidadBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ComunidadViewHolder holder, int position) {
        holder.bind(comunidades.get(position), accion);
    }

    @Override
    public int getItemCount() {
        return comunidades.size();
    }

    public static class ComunidadViewHolder extends RecyclerView.ViewHolder{
        private ItemBuscarComunidadBinding binding;

        public ComunidadViewHolder(@NonNull ItemBuscarComunidadBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Comunidad comunidad, Consumer<Comunidad> accion){
            binding.txtBuscarNombre.setText(comunidad.getNombre());
            binding.txtBuscarDesc.setText(comunidad.getDescripcion());
            binding.getRoot().setOnClickListener(v -> accion.accept(comunidad));
            binding.getRoot().setTag(comunidad);
            if(comunidad.getImagen() != null){
                binding.imgBuscarFoto.setImageBitmap(comunidad.getImagen());
                return;
            }
            binding.imgBuscarFoto.setImageResource(R.drawable.img);
            new Thread(() -> {
                Bitmap imagen = comunidad.descargarFoto();
                if(imagen == null) return;
                binding.getRoot().post(() -> {
                    if(binding.getRoot().getTag() == comunidad) binding.imgBuscarFoto.setImageBitmap(imagen);
                });
            }).start();
        }
    }
}
