package com.ialexanderc.vecindex.modelo.utilidades.inicioHab;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.databinding.ItemComunidadBinding;
import com.ialexanderc.vecindex.databinding.ItemEncuestaBinding;
import com.ialexanderc.vecindex.databinding.ItemOpcionEncuestaBinding;
import com.ialexanderc.vecindex.databinding.ItemPeticionBinding;
import com.ialexanderc.vecindex.databinding.ItemPublicacionBinding;
import com.ialexanderc.vecindex.modelo.general.Comunidad;
import com.ialexanderc.vecindex.modelo.general.Encuesta;
import com.ialexanderc.vecindex.modelo.general.OpcionEncuesta;
import com.ialexanderc.vecindex.modelo.general.Peticion;
import com.ialexanderc.vecindex.modelo.general.Publicacion;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class InicioAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private List<ItemsInicioHab> items;
    private final BiConsumer<Encuesta, OpcionEncuesta> votar;
    private final Consumer<Peticion> apoyar;
    private final Consumer<Peticion> abrir;

    public InicioAdapter(List<ItemsInicioHab> items, BiConsumer<Encuesta, OpcionEncuesta> votar,
                         Consumer<Peticion> apoyar, Consumer<Peticion> abrir) {
        this.apoyar = apoyar;
        this.abrir = abrir;
        this.items = items;
        this.votar = votar;
    }

    public void actualizar(List<ItemsInicioHab> nuevos) {
        items = nuevos;
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position).getTipoItem();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if(viewType == ItemsInicioHab.COMUNIDAD)
            return new CabeceraViewHolder(ItemComunidadBinding.inflate(inflater, parent, false));
        if(viewType == ItemsInicioHab.PUBLICACIONES)
            return new PublicacionViewHolder(ItemPublicacionBinding.inflate(inflater, parent, false));
        if(viewType == ItemsInicioHab.ENCUESTAS)
            return new EncuestaViewHolder(ItemEncuestaBinding.inflate(inflater, parent, false));
        return new PeticionViewHolder(ItemPeticionBinding.inflate(inflater, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        ItemsInicioHab item = items.get(position);
        if(holder instanceof CabeceraViewHolder){
            ((CabeceraViewHolder) holder).bind((Comunidad) item);
        } else if(holder instanceof PublicacionViewHolder){
            ((PublicacionViewHolder) holder).bind((Publicacion) item);
        } else if(holder instanceof EncuestaViewHolder){
            ((EncuestaViewHolder) holder).bind((Encuesta) item, votar);
        } else {
            ((PeticionViewHolder) holder).bind((Peticion) item, apoyar, abrir);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class CabeceraViewHolder extends RecyclerView.ViewHolder {
        private final ItemComunidadBinding binding;

        public CabeceraViewHolder(@NonNull ItemComunidadBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Comunidad comunidad){
            Context contexto = binding.getRoot().getContext();
            binding.txtComNombre.setText(comunidad.getNombre());
            binding.txtComDesc.setText(comunidad.getDescripcion());
            binding.txtComIntegrantes.setText(contexto.getString(R.string.cupo_habitantes, comunidad.getMaximo_habitantes()));
        }
    }

    public static class PublicacionViewHolder extends RecyclerView.ViewHolder {
        private final ItemPublicacionBinding binding;

        public PublicacionViewHolder(@NonNull ItemPublicacionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Publicacion publicacion){
            binding.txtPubTitulo.setText(publicacion.getTitulo());
            binding.txtPubDesc.setText(publicacion.getDescripcion());
            binding.txtPubFecha.setText(ItemsInicioHab.fechaCorta(publicacion.getFecha_publicacion()));
            binding.getRoot().setTag(publicacion);
            if(publicacion.getBitmap() != null){
                binding.imgPubImagen.setImageBitmap(publicacion.getBitmap());
                return;
            }
            binding.imgPubImagen.setImageResource(android.R.drawable.ic_menu_camera);
            new Thread(() -> {
                Bitmap imagen = publicacion.descargarImagen();
                if(imagen == null) return;
                binding.getRoot().post(() -> {
                    if(binding.getRoot().getTag() == publicacion) binding.imgPubImagen.setImageBitmap(imagen);
                });
            }).start();
        }
    }

    public static class EncuestaViewHolder extends RecyclerView.ViewHolder {
        private final ItemEncuestaBinding binding;

        public EncuestaViewHolder(@NonNull ItemEncuestaBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Encuesta encuesta, BiConsumer<Encuesta, OpcionEncuesta> votar) {
            Context contexto = binding.getRoot().getContext();
            binding.txtEncPregunta.setText(encuesta.getTitulo());
            binding.llEncOpciones.removeAllViews();
            Integer miVoto = encuesta.getMi_voto();
            if (encuesta.getOpciones() != null) {
                LayoutInflater inflater = LayoutInflater.from(contexto);
                for (OpcionEncuesta opcion : encuesta.getOpciones()) {
                    ItemOpcionEncuestaBinding fila = ItemOpcionEncuestaBinding.inflate(inflater, binding.llEncOpciones, true);
                    int porcentaje = encuesta.getTotal_votos() == 0 ? 0 : Math.round(opcion.getTotal_votos() * 100f / encuesta.getTotal_votos());
                    boolean esMiVoto = miVoto != null && miVoto == opcion.getId_opcion();
                    fila.txtOpcTexto.setText(esMiVoto ? contexto.getString(R.string.opcion_tu_voto, opcion.getOpcion()) : opcion.getOpcion());
                    fila.txtOpcTexto.setTypeface(null, esMiVoto ? Typeface.BOLD : Typeface.NORMAL);
                    fila.txtOpcPorcentaje.setText(contexto.getString(R.string.porcentaje, porcentaje));
                    fila.progOpc.setProgress(porcentaje);
                    fila.getRoot().setAlpha(miVoto == null || esMiVoto ? 1f : 0.5f);
                    if(votar != null) fila.getRoot().setOnClickListener(v -> votar.accept(encuesta, opcion));
                }
            }
            String aviso = votar == null ? null : contexto.getString(miVoto == null ? R.string.encuesta_toca_votar : R.string.encuesta_toca_quitar);
            if(!encuesta.isAbierta()){
                binding.txtEncCierre.setText(R.string.encuesta_cerrada);
            } else if(encuesta.getFecha_cierre() != null){
                String cierre = contexto.getString(R.string.encuesta_cierra, ItemsInicioHab.fechaCorta(encuesta.getFecha_cierre()));
                binding.txtEncCierre.setText(aviso != null ? cierre + " · " + aviso : cierre);
            } else {
                binding.txtEncCierre.setText(aviso != null ? aviso : "");
            }
        }
    }

    public static class PeticionViewHolder extends RecyclerView.ViewHolder {
        private final ItemPeticionBinding binding;

        public PeticionViewHolder(@NonNull ItemPeticionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Peticion peticion, Consumer<Peticion> apoyar, Consumer<Peticion> abrir){
            Context contexto = binding.getRoot().getContext();
            binding.txtPetTipo.setText(peticion.getTipo_problema());
            binding.txtPetEstatus.setText(peticion.getEstatus());
            binding.txtPetTitulo.setText(peticion.getTitulo());
            binding.getRoot().setOnClickListener(v -> abrir.accept(peticion));
            binding.btnApoyar.setOnClickListener(v -> apoyar.accept(peticion));
            if(apoyar == null || peticion.isEs_mia()){
                binding.btnApoyar.setEnabled(false);
                binding.btnApoyar.setText(contexto.getResources().getQuantityString(
                        R.plurals.peticion_apoyos, peticion.getTotal_apoyos(), peticion.getTotal_apoyos()));
            } else if(peticion.isAtendida()){
                binding.btnApoyar.setEnabled(false);
                binding.btnApoyar.setText(R.string.peticion_atendida);
            } else {
                binding.btnApoyar.setEnabled(true);
                binding.btnApoyar.setText(contexto.getString(
                        peticion.isMi_apoyo() ? R.string.apoyada_cantidad : R.string.apoyar_cantidad,
                        peticion.getTotal_apoyos()));
            }
        }
    }
}