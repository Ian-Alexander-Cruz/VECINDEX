package com.ialexanderc.vecindex.fragmentos.representante;

import static com.ialexanderc.vecindex.modelo.utilidades.XMLUtilities.irAActivityIzquierda;

import android.app.DatePickerDialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.DialogFragment;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.activities.Acceso;
import com.ialexanderc.vecindex.databinding.FragmentCrearEncuestaBinding;
import com.ialexanderc.vecindex.databinding.ItemOpcionCrearEncuestaBinding;
import com.ialexanderc.vecindex.fragmentos.api.ApiVecindex;
import com.ialexanderc.vecindex.modelo.general.Encuesta;
import com.ialexanderc.vecindex.modelo.utilidades.Formulario;
import com.ialexanderc.vecindex.modelo.utilidades.Sesion;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CrearEncuesta extends DialogFragment {
    private static final int MINIMO_OPCIONES = 2;
    private static final int MAXIMO_OPCIONES = 20;

    private FragmentCrearEncuestaBinding binding;
    private final List<EditText> opciones = new ArrayList<>();
    private String fechaApi;
    private boolean enviando;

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
        binding = FragmentCrearEncuestaBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if(savedInstanceState != null) fechaApi = savedInstanceState.getString("fechaApi");
        Formulario formulario = new Formulario(binding.btnCrearEncuesta, ContextCompat.getColor(requireContext(), R.color.azul));
        formulario.agregar(binding.etTituloEncuesta, null, s -> !s.trim().isEmpty() && s.trim().length() <= 150 && sinEtiquetas(s));
        for(int i = 0; i < MINIMO_OPCIONES; i++) agregarOpcion();
        binding.btnAgregarOpcion.setOnClickListener(v -> agregarOpcion());
        binding.etFechaCierre.setOnClickListener(v -> elegirFecha());
        binding.btnCerrarDialog.setOnClickListener(v -> dismiss());
        binding.btnCrearEncuesta.setOnClickListener(v -> enviar(formulario));
    }

    private boolean sinEtiquetas(String texto){
        return !texto.contains("<") && !texto.contains(">");
    }

    private void agregarOpcion(){
        if(opciones.size() >= MAXIMO_OPCIONES){
            Toast.makeText(requireContext(), R.string.error_maximo_opciones, Toast.LENGTH_SHORT).show();
            return;
        }
        ItemOpcionCrearEncuestaBinding fila = ItemOpcionCrearEncuestaBinding.inflate(getLayoutInflater(), binding.llOpciones, true);
        fila.etOpcion.setHint(getString(R.string.opcion_hint, opciones.size() + 1));
        opciones.add(fila.etOpcion);
    }

    private void elegirFecha(){
        Calendar hoy = Calendar.getInstance();
        DatePickerDialog calendario = new DatePickerDialog(requireContext(), (vista, anio, mes, dia) -> {
            fechaApi = String.format(Locale.US, "%04d-%02d-%02d", anio, mes + 1, dia);
            binding.etFechaCierre.setText(String.format(Locale.getDefault(), "%02d/%02d/%d", dia, mes + 1, anio));
        }, hoy.get(Calendar.YEAR), hoy.get(Calendar.MONTH), hoy.get(Calendar.DAY_OF_MONTH));
        calendario.getDatePicker().setMinDate(System.currentTimeMillis());
        calendario.show();
    }

    private List<String> leerOpciones(){
        List<String> textos = new ArrayList<>();
        Set<String> unicas = new HashSet<>();
        for(EditText campo : opciones){
            String texto = campo.getText().toString().trim();
            if(texto.isEmpty()) continue;
            if(texto.length() > 120 || !sinEtiquetas(texto) || !unicas.add(texto.toLowerCase(Locale.ROOT))) return null;
            textos.add(texto);
        }
        return textos.size() >= MINIMO_OPCIONES ? textos : null;
    }

    private void enviar(Formulario formulario){
        if(enviando) return;
        if(!formulario.validar()){
            Toast.makeText(requireContext(), R.string.completa_campos_peticion, Toast.LENGTH_SHORT).show();
            return;
        }
        List<String> textos = leerOpciones();
        if(textos == null){
            Toast.makeText(requireContext(), R.string.error_opciones_encuesta, Toast.LENGTH_LONG).show();
            return;
        }
        enviando = true;
        binding.btnCrearEncuesta.setEnabled(false);
        binding.btnCrearEncuesta.setText(R.string.enviando);
        Context contexto = requireContext().getApplicationContext();
        String titulo = binding.etTituloEncuesta.getText().toString().trim();
        Encuesta.crear(Sesion.getToken(contexto), titulo, textos, fechaApi, new Callback<Encuesta>() {
            @Override
            public void onResponse(Call<Encuesta> call, Response<Encuesta> response) {
                if(!isAdded() || binding == null) return;
                if(response.isSuccessful()){
                    Toast.makeText(contexto, R.string.encuesta_creada, Toast.LENGTH_SHORT).show();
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
            public void onFailure(Call<Encuesta> call, Throwable throwable) {
                if(!isAdded() || binding == null) return;
                terminarEnvio();
                Toast.makeText(contexto, R.string.error_conectar_reintentar, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void terminarEnvio(){
        enviando = false;
        binding.btnCrearEncuesta.setEnabled(true);
        binding.btnCrearEncuesta.setText(R.string.crear_encuesta);
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("fechaApi", fechaApi);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        opciones.clear();
        binding = null;
    }
}
