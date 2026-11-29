package com.ialexanderc.vecindex.fragmentos.habitante;

import static com.ialexanderc.vecindex.modelo.utilidades.XMLUtilities.irAActivityIzquierda;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ContentResolver;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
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
import com.ialexanderc.vecindex.databinding.FragmentCrearPeticionConMapaBinding;
import com.ialexanderc.vecindex.fragmentos.api.ApiVecindex;
import com.ialexanderc.vecindex.modelo.general.Peticion;
import com.ialexanderc.vecindex.modelo.general.TipoProblema;
import com.ialexanderc.vecindex.modelo.utilidades.Formulario;
import com.ialexanderc.vecindex.modelo.utilidades.Sesion;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CrearPeticionConMapa extends DialogFragment {
    private static final int MAXIMO_FOTOS = 5;
    private static final int LIMITE_FOTO = 5 * 1024 * 1024;

    private FragmentCrearPeticionConMapaBinding binding;
    private final List<TipoProblema> tipos = new ArrayList<>();
    private final ArrayList<Uri> fotos = new ArrayList<>();
    private final List<File> temporales = new ArrayList<>();
    private Uri fotoCamara;
    private boolean enviando;

    private final ActivityResultLauncher<String> elegirFotos =
            registerForActivityResult(new ActivityResultContracts.GetMultipleContents(), uris -> {
                if(uris != null) agregarFotos(uris);
            });

    private final ActivityResultLauncher<Uri> tomarFoto =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), exito -> {
                if(Boolean.TRUE.equals(exito) && fotoCamara != null){
                    List<Uri> nueva = new ArrayList<>();
                    nueva.add(fotoCamara);
                    agregarFotos(nueva);
                }
                fotoCamara = null;
            });

    public static CrearPeticionConMapa nueva(int idComunidad, double latitud, double longitud){
        CrearPeticionConMapa dialogo = new CrearPeticionConMapa();
        Bundle argumentos = new Bundle();
        argumentos.putInt("idComunidad", idComunidad);
        argumentos.putDouble("latitud", latitud);
        argumentos.putDouble("longitud", longitud);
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
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentCrearPeticionConMapaBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding.btnCerrarDialog.setOnClickListener(v -> dismiss());
        if(savedInstanceState != null){
            ArrayList<Uri> guardadas = savedInstanceState.getParcelableArrayList("fotos");
            if(guardadas != null) fotos.addAll(guardadas);
            fotoCamara = savedInstanceState.getParcelable("fotoCamara");
        }
        binding.btnGaleria.setOnClickListener(v -> elegirFotos.launch("image/*"));
        binding.btnTomarFoto.setOnClickListener(v -> abrirCamara());
        contador(binding.etTituloPeticion, binding.txtContTitulo, 50);
        contador(binding.etDescripcionPeticion, binding.txtContDescripcion, 100);
        contador(binding.etDireccionProblema, binding.txtContUbicacion, 100);
        contador(binding.etDetallesUbicacion, binding.txtContReferencias, 200);
        mostrarFotos();
        Formulario formulario = new Formulario(binding.btnEnviarPeticion, ContextCompat.getColor(requireContext(), R.color.azul));
        formulario.agregar(binding.etTituloPeticion, null, s -> textoValido(s, 50, true));
        formulario.agregar(binding.etDescripcionPeticion, null, s -> textoValido(s, 100, true));
        formulario.agregar(binding.etDireccionProblema, null, s -> textoValido(s, 100, true));
        formulario.agregar(binding.etDetallesUbicacion, null, s -> textoValido(s, 200, false));
        binding.btnEnviarPeticion.setOnClickListener(v -> enviar(formulario));
        cargarTipos();
    }

    private void contador(EditText campo, TextView contador, int maximo){
        contador.setText(getString(R.string.contador, campo.length(), maximo));
        campo.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                contador.setText(getString(R.string.contador, s.length(), maximo));
            }
        });
    }

    private void abrirCamara(){
        if(fotos.size() >= MAXIMO_FOTOS){
            Toast.makeText(requireContext(), R.string.error_fotos_maximo, Toast.LENGTH_SHORT).show();
            return;
        }
        File carpeta = new File(requireContext().getCacheDir(), "fotos");
        if(!carpeta.exists() && !carpeta.mkdirs()) return;
        File archivo = new File(carpeta, "foto_" + System.currentTimeMillis() + ".jpg");
        temporales.add(archivo);
        fotoCamara = FileProvider.getUriForFile(requireContext(), requireContext().getPackageName() + ".archivos", archivo);
        try {
            tomarFoto.launch(fotoCamara);
        } catch (ActivityNotFoundException e) {
            fotoCamara = null;
            Toast.makeText(requireContext(), R.string.sin_camara, Toast.LENGTH_SHORT).show();
        }
    }

    private void agregarFotos(List<Uri> nuevas){
        if(binding == null) return;
        for(Uri uri : nuevas){
            if(fotos.size() >= MAXIMO_FOTOS){
                Toast.makeText(requireContext(), R.string.error_fotos_maximo, Toast.LENGTH_SHORT).show();
                break;
            }
            fotos.add(uri);
        }
        mostrarFotos();
    }

    private void mostrarFotos(){
        binding.llFotos.removeAllViews();
        int tamano = (int) (72 * getResources().getDisplayMetrics().density);
        int margen = (int) (8 * getResources().getDisplayMetrics().density);
        for(Uri uri : fotos){
            ImageView miniatura = new ImageView(requireContext());
            LinearLayout.LayoutParams medidas = new LinearLayout.LayoutParams(tamano, tamano);
            medidas.setMarginEnd(margen);
            miniatura.setLayoutParams(medidas);
            miniatura.setScaleType(ImageView.ScaleType.CENTER_CROP);
            miniatura.setBackgroundResource(R.drawable.circulo);
            miniatura.setClipToOutline(true);
            miniatura.setContentDescription(getString(R.string.quitar_foto));
            miniatura.setImageURI(uri);
            miniatura.setOnClickListener(v -> {
                fotos.remove(uri);
                mostrarFotos();
            });
            binding.llFotos.addView(miniatura);
        }
        binding.txtFotosEvidencia.setText(fotos.isEmpty() ? "" :
                getResources().getQuantityString(R.plurals.fotos_seleccionadas, fotos.size(), fotos.size()));
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putParcelableArrayList("fotos", fotos);
        outState.putParcelable("fotoCamara", fotoCamara);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Activity actividad = getActivity();
        if(actividad != null && actividad.isChangingConfigurations()) return;
        for(File archivo : temporales) archivo.delete();
    }

    private boolean textoValido(String texto, int maximo, boolean requerido){
        String limpio = texto.trim();
        if(limpio.isEmpty()) return !requerido;
        return limpio.length() <= maximo && !limpio.contains("<") && !limpio.contains(">");
    }

    private void cargarTipos(){
        TipoProblema.listar(Sesion.getToken(requireContext()), new Callback<List<TipoProblema>>() {
            @Override
            public void onResponse(Call<List<TipoProblema>> call, Response<List<TipoProblema>> response) {
                if(!isAdded() || binding == null) return;
                if(response.isSuccessful() && response.body() != null){
                    tipos.clear();
                    tipos.addAll(response.body());
                    List<String> nombres = new ArrayList<>();
                    nombres.add(getString(R.string.selecciona_tipo_problema));
                    for(TipoProblema tipo : tipos) nombres.add(tipo.getNombre());
                    binding.spinnerTipoProblema.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, nombres));
                    return;
                }
                String error = ApiVecindex.leerError(response);
                Toast.makeText(requireContext(), error != null ? error : getString(R.string.error_generico), Toast.LENGTH_LONG).show();
            }

            @Override
            public void onFailure(Call<List<TipoProblema>> call, Throwable throwable) {
                if(!isAdded()) return;
                Toast.makeText(requireContext(), R.string.error_conectar_reintentar, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void enviar(Formulario formulario){
        if(enviando) return;
        if(!formulario.validar()){
            Toast.makeText(requireContext(), R.string.completa_campos_peticion, Toast.LENGTH_SHORT).show();
            return;
        }
        int posicion = binding.spinnerTipoProblema.getSelectedItemPosition();
        if(posicion <= 0 || posicion > tipos.size()){
            Toast.makeText(requireContext(), R.string.selecciona_tipo_problema, Toast.LENGTH_SHORT).show();
            return;
        }
        if(fotos.size() > MAXIMO_FOTOS){
            Toast.makeText(requireContext(), R.string.error_fotos_maximo, Toast.LENGTH_SHORT).show();
            return;
        }
        enviando = true;
        binding.btnEnviarPeticion.setEnabled(false);
        binding.btnEnviarPeticion.setText(R.string.enviando);
        Context contexto = requireContext().getApplicationContext();
        Bundle argumentos = requireArguments();
        int idTipo = tipos.get(posicion - 1).getId_tipo_problema();
        String titulo = binding.etTituloPeticion.getText().toString().trim();
        String descripcion = binding.etDescripcionPeticion.getText().toString().trim();
        String ubicacion = binding.etDireccionProblema.getText().toString().trim();
        String detalle = binding.etDetallesUbicacion.getText().toString().trim();
        List<Uri> elegidas = new ArrayList<>(fotos);
        new Thread(() -> {
            List<byte[]> datos = new ArrayList<>();
            List<String> formatos = new ArrayList<>();
            int error = leerFotos(contexto, elegidas, datos, formatos);
            Activity actividad = getActivity();
            if(actividad == null) return;
            actividad.runOnUiThread(() -> {
                if(!isAdded() || binding == null) return;
                if(error != 0){
                    terminarEnvio();
                    Toast.makeText(contexto, error, Toast.LENGTH_LONG).show();
                    return;
                }
                Peticion.crear(Sesion.getToken(contexto), argumentos.getInt("idComunidad"), idTipo, titulo, descripcion,
                        ubicacion, detalle, argumentos.getDouble("latitud"), argumentos.getDouble("longitud"),
                        datos, formatos, respuesta(contexto));
            });
        }).start();
    }

    private int leerFotos(Context contexto, List<Uri> uris, List<byte[]> datos, List<String> formatos){
        ContentResolver resolver = contexto.getContentResolver();
        for(Uri uri : uris){
            String formato = resolver.getType(uri);
            if(!"image/jpeg".equals(formato) && !"image/png".equals(formato)) return R.string.error_foto_formato;
            try (InputStream entrada = resolver.openInputStream(uri)){
                if(entrada == null) return R.string.error_foto_leer;
                ByteArrayOutputStream salida = new ByteArrayOutputStream();
                byte[] bufer = new byte[8192];
                int leidos;
                while((leidos = entrada.read(bufer)) != -1){
                    salida.write(bufer, 0, leidos);
                    if(salida.size() > LIMITE_FOTO) return R.string.error_foto_tamano;
                }
                datos.add(salida.toByteArray());
                formatos.add(formato);
            } catch (IOException e){
                return R.string.error_foto_leer;
            }
        }
        return 0;
    }

    private Callback<Peticion> respuesta(Context contexto){
        return new Callback<Peticion>() {
            @Override
            public void onResponse(Call<Peticion> call, Response<Peticion> response) {
                if(!isAdded() || binding == null) return;
                terminarEnvio();
                if(response.isSuccessful()){
                    Toast.makeText(contexto, R.string.peticion_registrada, Toast.LENGTH_SHORT).show();
                    getParentFragmentManager().setFragmentResult("peticion_creada", new Bundle());
                    dismiss();
                    return;
                }
                String error = ApiVecindex.leerError(response);
                Toast.makeText(contexto, error != null ? error : getString(R.string.error_generico), Toast.LENGTH_LONG).show();
                if(response.code() == 401){
                    Sesion.cerrar(contexto);
                    irAActivityIzquierda(requireActivity(), Acceso.class, true);
                }
            }

            @Override
            public void onFailure(Call<Peticion> call, Throwable throwable) {
                if(!isAdded() || binding == null) return;
                terminarEnvio();
                Toast.makeText(contexto, R.string.error_conectar_reintentar, Toast.LENGTH_SHORT).show();
            }
        };
    }

    private void terminarEnvio(){
        enviando = false;
        binding.btnEnviarPeticion.setEnabled(true);
        binding.btnEnviarPeticion.setText(R.string.enviar_peticion);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
