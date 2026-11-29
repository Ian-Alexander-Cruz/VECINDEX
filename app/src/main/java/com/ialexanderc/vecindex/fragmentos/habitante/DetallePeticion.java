package com.ialexanderc.vecindex.fragmentos.habitante;

import static com.ialexanderc.vecindex.modelo.utilidades.XMLUtilities.irAActivityIzquierda;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.activities.Acceso;
import com.ialexanderc.vecindex.databinding.DialogDetallePeticionBinding;
import com.ialexanderc.vecindex.fragmentos.api.ApiVecindex;
import com.ialexanderc.vecindex.modelo.general.Evidencia;
import com.ialexanderc.vecindex.modelo.general.Peticion;
import com.ialexanderc.vecindex.modelo.utilidades.Sesion;
import com.ialexanderc.vecindex.modelo.utilidades.inicioHab.ItemsInicioHab;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DetallePeticion extends DialogFragment {
    private DialogDetallePeticionBinding binding;

    public static DetallePeticion nueva(int idPeticion){
        DetallePeticion dialogo = new DetallePeticion();
        Bundle argumentos = new Bundle();
        argumentos.putInt("idPeticion", idPeticion);
        dialogo.setArguments(argumentos);
        return dialogo;
    }

    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int alto = (int) (getResources().getDisplayMetrics().heightPixels * 0.85f);
            getDialog().getWindow().setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, alto);
        }
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = DialogDetallePeticionBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding.btnCerrar.setOnClickListener(v -> dismiss());
        Context contexto = requireContext().getApplicationContext();
        Peticion.obtener(Sesion.getToken(contexto), requireArguments().getInt("idPeticion"), new Callback<Peticion>() {
            @Override
            public void onResponse(Call<Peticion> call, Response<Peticion> response) {
                if(!isAdded() || binding == null) return;
                if(response.isSuccessful() && response.body() != null){
                    mostrar(response.body());
                    return;
                }
                String error = ApiVecindex.leerError(response);
                Toast.makeText(contexto, error != null ? error : getString(R.string.error_generico), Toast.LENGTH_LONG).show();
                if(response.code() == 401){
                    Sesion.cerrar(contexto);
                    irAActivityIzquierda(requireActivity(), Acceso.class, true);
                }
                dismiss();
            }

            @Override
            public void onFailure(Call<Peticion> call, Throwable throwable) {
                if(!isAdded() || binding == null) return;
                Toast.makeText(contexto, R.string.error_conectar_reintentar, Toast.LENGTH_SHORT).show();
                dismiss();
            }
        });
    }

    private void mostrar(Peticion peticion){
        binding.progreso.setVisibility(View.GONE);
        binding.contenido.setVisibility(View.VISIBLE);
        binding.txtTipo.setText(peticion.getTipo_problema());
        binding.txtEstatus.setText(peticion.getEstatus());
        binding.txtTitulo.setText(peticion.getTitulo());
        poner(binding.txtAutor, R.string.peticion_autor, peticion.getAutor());
        poner(binding.txtFecha, R.string.peticion_creada, ItemsInicioHab.fechaCorta(peticion.getFecha_creacion()));
        poner(binding.txtDescripcion, 0, peticion.getDescripcion());
        poner(binding.txtUbicacion, R.string.peticion_ubicacion, peticion.getUbicacion());
        poner(binding.txtReferencia, R.string.peticion_referencia, peticion.getDetalle_ubicacion());
        binding.txtApoyos.setText(getResources().getQuantityString(R.plurals.peticion_apoyos, peticion.getTotal_apoyos(), peticion.getTotal_apoyos()));
        boolean sinEvidencias = peticion.getEvidencias() == null || peticion.getEvidencias().isEmpty();
        binding.txtSinEvidencias.setVisibility(sinEvidencias ? View.VISIBLE : View.GONE);
        if(sinEvidencias) return;
        for(Evidencia evidencia : peticion.getEvidencias()) agregarEvidencia(evidencia);
    }

    private void agregarEvidencia(Evidencia evidencia){
        float densidad = getResources().getDisplayMetrics().density;
        ImageView imagen = new ImageView(requireContext());
        LinearLayout.LayoutParams medidas = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (int) (180 * densidad));
        medidas.topMargin = (int) (10 * densidad);
        imagen.setLayoutParams(medidas);
        imagen.setScaleType(ImageView.ScaleType.CENTER_CROP);
        imagen.setBackgroundResource(R.drawable.circulo);
        imagen.setClipToOutline(true);
        imagen.setContentDescription(getString(R.string.evidencia));
        binding.llEvidencias.addView(imagen);
        if(evidencia.getDescripcion() != null && !evidencia.getDescripcion().trim().isEmpty()){
            TextView texto = new TextView(requireContext());
            texto.setText(evidencia.getDescripcion());
            binding.llEvidencias.addView(texto);
        }
        String url = evidencia.getFoto();
        if(url == null) return;
        new Thread(() -> {
            Bitmap foto = ApiVecindex.descargarImagen(url, 2);
            Activity actividad = getActivity();
            if(actividad == null || foto == null) return;
            actividad.runOnUiThread(() -> {
                if(binding != null) imagen.setImageBitmap(foto);
            });
        }).start();
    }

    private void poner(TextView vista, int formato, String valor){
        boolean vacio = valor == null || valor.trim().isEmpty();
        vista.setVisibility(vacio ? View.GONE : View.VISIBLE);
        if(!vacio) vista.setText(formato == 0 ? valor : getString(formato, valor));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
