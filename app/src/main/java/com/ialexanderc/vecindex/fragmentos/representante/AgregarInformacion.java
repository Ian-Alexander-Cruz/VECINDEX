package com.ialexanderc.vecindex.fragmentos.representante;

import static com.ialexanderc.vecindex.modelo.utilidades.XMLUtilities.irAActivityIzquierda;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ContentResolver;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.fragment.app.DialogFragment;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.activities.Acceso;
import com.ialexanderc.vecindex.databinding.FragmentAgregarInformacionBinding;
import com.ialexanderc.vecindex.fragmentos.api.ApiVecindex;
import com.ialexanderc.vecindex.modelo.general.Publicacion;
import com.ialexanderc.vecindex.modelo.utilidades.Formulario;
import com.ialexanderc.vecindex.modelo.utilidades.Sesion;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AgregarInformacion extends DialogFragment {
    private static final int LIMITE_FOTO = 5 * 1024 * 1024;
    private static final int ESTATUS_EN_PROCESO = 3;
    private static final int ESTATUS_ATENDIDA = 4;

    private FragmentAgregarInformacionBinding binding;
    private Uri foto;
    private Uri fotoCamara;
    private File temporal;
    private boolean enviando;

    private final ActivityResultLauncher<String> elegirFoto =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if(uri != null) ponerFoto(uri);
            });

    private final ActivityResultLauncher<Uri> tomarFoto =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), exito -> {
                if(Boolean.TRUE.equals(exito) && fotoCamara != null) ponerFoto(fotoCamara);
                fotoCamara = null;
            });

    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            getDialog().getWindow().setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAgregarInformacionBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if(savedInstanceState != null){
            fotoCamara = savedInstanceState.getParcelable("fotoCamara");
            Uri guardada = savedInstanceState.getParcelable("foto");
            if(guardada != null) ponerFoto(guardada);
        }
        Formulario formulario = new Formulario(binding.btnPublicarInformacion, ContextCompat.getColor(requireContext(), R.color.azul));
        formulario.agregar(binding.etTituloInformacion, null, s -> textoValido(s, 150));
        formulario.agregar(binding.etDescripcionInformacion, null, s -> textoValido(s, 1000));
        binding.btnTomarFoto.setOnClickListener(v -> abrirCamara());
        binding.btnGaleria.setOnClickListener(v -> elegirFoto.launch("image/*"));
        binding.btnCerrarDialog.setOnClickListener(v -> dismiss());
        binding.btnPublicarInformacion.setOnClickListener(v -> enviar(formulario));
    }

    private boolean textoValido(String texto, int maximo){
        String limpio = texto.trim();
        return !limpio.isEmpty() && limpio.length() <= maximo && !limpio.contains("<") && !limpio.contains(">");
    }

    private void abrirCamara(){
        File carpeta = new File(requireContext().getCacheDir(), "fotos");
        if(!carpeta.exists() && !carpeta.mkdirs()) return;
        temporal = new File(carpeta, "publicacion_" + System.currentTimeMillis() + ".jpg");
        fotoCamara = FileProvider.getUriForFile(requireContext(), requireContext().getPackageName() + ".archivos", temporal);
        try {
            tomarFoto.launch(fotoCamara);
        } catch (ActivityNotFoundException e) {
            fotoCamara = null;
            Toast.makeText(requireContext(), R.string.sin_camara, Toast.LENGTH_SHORT).show();
        }
    }

    private void ponerFoto(Uri uri){
        foto = uri;
        if(binding == null) return;
        binding.imgInformacion.setPadding(0, 0, 0, 0);
        binding.imgInformacion.setImageTintList(null);
        binding.imgInformacion.setScaleType(ImageView.ScaleType.CENTER_CROP);
        binding.imgInformacion.setClipToOutline(true);
        binding.imgInformacion.setImageURI(uri);
    }

    private void enviar(Formulario formulario){
        if(enviando) return;
        if(!formulario.validar()){
            Toast.makeText(requireContext(), R.string.completa_campos_peticion, Toast.LENGTH_SHORT).show();
            return;
        }
        enviando = true;
        binding.btnPublicarInformacion.setEnabled(false);
        binding.btnPublicarInformacion.setText(R.string.enviando);
        Context contexto = requireContext().getApplicationContext();
        String titulo = binding.etTituloInformacion.getText().toString().trim();
        String descripcion = binding.etDescripcionInformacion.getText().toString().trim();
        int idEstatus = binding.rgEstatus.getCheckedRadioButtonId() == R.id.rb_en_proceso ? ESTATUS_EN_PROCESO : ESTATUS_ATENDIDA;
        Uri elegida = foto;
        new Thread(() -> {
            String formato = elegida == null ? null : contexto.getContentResolver().getType(elegida);
            int[] error = {0};
            byte[] datos = elegida == null ? null : leerFoto(contexto, elegida, formato, error);
            Activity actividad = getActivity();
            if(actividad == null) return;
            actividad.runOnUiThread(() -> {
                if(!isAdded() || binding == null) return;
                if(error[0] != 0){
                    terminarEnvio();
                    Toast.makeText(contexto, error[0], Toast.LENGTH_LONG).show();
                    return;
                }
                Publicacion.crear(Sesion.getToken(contexto), titulo, descripcion, idEstatus, datos, formato, respuesta(contexto));
            });
        }).start();
    }

    private byte[] leerFoto(Context contexto, Uri uri, String formato, int[] error){
        if(!"image/jpeg".equals(formato) && !"image/png".equals(formato)){
            error[0] = R.string.error_foto_formato;
            return null;
        }
        ContentResolver resolver = contexto.getContentResolver();
        try (InputStream entrada = resolver.openInputStream(uri)){
            if(entrada == null){
                error[0] = R.string.error_foto_leer;
                return null;
            }
            ByteArrayOutputStream salida = new ByteArrayOutputStream();
            byte[] bufer = new byte[8192];
            int leidos;
            while((leidos = entrada.read(bufer)) != -1){
                salida.write(bufer, 0, leidos);
                if(salida.size() > LIMITE_FOTO){
                    error[0] = R.string.error_foto_tamano;
                    return null;
                }
            }
            return salida.toByteArray();
        } catch (IOException e){
            error[0] = R.string.error_foto_leer;
            return null;
        }
    }

    private Callback<Publicacion> respuesta(Context contexto){
        return new Callback<Publicacion>() {
            @Override
            public void onResponse(Call<Publicacion> call, Response<Publicacion> response) {
                if(!isAdded() || binding == null) return;
                if(response.isSuccessful()){
                    Toast.makeText(contexto, R.string.publicacion_creada, Toast.LENGTH_SHORT).show();
                    getParentFragmentManager().setFragmentResult("contenido_creado", new Bundle());
                    dismiss();
                    return;
                }
                terminarEnvio();
                String error = ApiVecindex.leerError(response);
                Toast.makeText(contexto, error != null ? error : getString(R.string.error_generico), Toast.LENGTH_LONG).show();
                if(response.code() == 401 || response.code() == 403){
                    Sesion.cerrar(contexto);
                    irAActivityIzquierda(requireActivity(), Acceso.class, true);
                }
            }

            @Override
            public void onFailure(Call<Publicacion> call, Throwable throwable) {
                if(!isAdded() || binding == null) return;
                terminarEnvio();
                Toast.makeText(contexto, R.string.error_conectar_reintentar, Toast.LENGTH_SHORT).show();
            }
        };
    }

    private void terminarEnvio(){
        enviando = false;
        binding.btnPublicarInformacion.setEnabled(true);
        binding.btnPublicarInformacion.setText(R.string.publicar_informacion);
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putParcelable("foto", foto);
        outState.putParcelable("fotoCamara", fotoCamara);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Activity actividad = getActivity();
        if(actividad != null && actividad.isChangingConfigurations()) return;
        if(temporal != null) temporal.delete();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
