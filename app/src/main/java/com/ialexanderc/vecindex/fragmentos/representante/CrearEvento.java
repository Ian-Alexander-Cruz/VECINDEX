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
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.activities.Acceso;
import com.ialexanderc.vecindex.databinding.FragmentCrearEventoBinding;
import com.ialexanderc.vecindex.fragmentos.api.ApiVecindex;
import com.ialexanderc.vecindex.modelo.general.Evento;
import com.ialexanderc.vecindex.modelo.general.TipoEvento;
import com.ialexanderc.vecindex.modelo.utilidades.Formulario;
import com.ialexanderc.vecindex.modelo.utilidades.Sesion;
import com.ialexanderc.vecindex.viewmodels.RepresentanteViewModel;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CrearEvento extends DialogFragment {
    private FragmentCrearEventoBinding binding;
    private RepresentanteViewModel vm;
    private final List<TipoEvento> tipos = new ArrayList<>();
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
        binding = FragmentCrearEventoBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if(savedInstanceState != null) fechaApi = savedInstanceState.getString("fechaApi");
        vm = new ViewModelProvider(requireActivity()).get(RepresentanteViewModel.class);

        Formulario formulario = new Formulario(binding.btnCrearEvento, ContextCompat.getColor(requireContext(), R.color.azul));
        formulario.agregar(binding.etTituloEvento, null, s -> !s.trim().isEmpty() && s.trim().length() <= 150 && sinEtiquetas(s));
        formulario.agregar(binding.etDescripcionEvento, null, s -> s.trim().length() <= 1000 && sinEtiquetas(s));
        formulario.agregar(binding.etFechaEvento, null, s -> !s.trim().isEmpty());

        binding.etFechaEvento.setOnClickListener(v -> elegirFecha());
        binding.btnCerrarDialog.setOnClickListener(v -> dismiss());
        binding.btnCrearEvento.setOnClickListener(v -> enviar(formulario));
        cargarTipos();
    }

    private boolean sinEtiquetas(String texto){
        return !texto.contains("<") && !texto.contains(">");
    }

    private void elegirFecha(){
        Calendar hoy = Calendar.getInstance();
        DatePickerDialog calendario = new DatePickerDialog(requireContext(), (vista, anio, mes, dia) -> {
            fechaApi = String.format(Locale.US, "%04d-%02d-%02d", anio, mes + 1, dia);
            binding.etFechaEvento.setText(String.format(Locale.getDefault(), "%02d/%02d/%d", dia, mes + 1, anio));
        }, hoy.get(Calendar.YEAR), hoy.get(Calendar.MONTH), hoy.get(Calendar.DAY_OF_MONTH));
        calendario.getDatePicker().setMinDate(System.currentTimeMillis());
        calendario.show();
    }

    private void cargarTipos(){
        TipoEvento.listar(Sesion.getToken(requireContext()), new Callback<List<TipoEvento>>() {
            @Override
            public void onResponse(Call<List<TipoEvento>> call, Response<List<TipoEvento>> response) {
                if(!isAdded() || binding == null) return;
                if(response.isSuccessful() && response.body() != null){
                    tipos.clear();
                    tipos.addAll(response.body());
                    List<String> nombres = new ArrayList<>();
                    nombres.add(getString(R.string.selecciona_tipo_evento));
                    for(TipoEvento tipo : tipos) nombres.add(tipo.getNombre());
                    binding.spinnerTipoEvento.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, nombres));
                    return;
                }
                String error = ApiVecindex.leerError(response);
                Toast.makeText(requireContext(), error != null ? error : getString(R.string.error_generico), Toast.LENGTH_LONG).show();
            }

            @Override
            public void onFailure(Call<List<TipoEvento>> call, Throwable throwable) {
                if(!isAdded()) return;
                Toast.makeText(requireContext(), R.string.error_conectar_reintentar, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void enviar(Formulario formulario){
        if(enviando) return;
        if(!formulario.validar() || fechaApi == null){
            Toast.makeText(requireContext(), R.string.completa_campos_peticion, Toast.LENGTH_SHORT).show();
            return;
        }
        int posicion = binding.spinnerTipoEvento.getSelectedItemPosition();
        if(posicion <= 0 || posicion > tipos.size()){
            Toast.makeText(requireContext(), R.string.selecciona_tipo_evento, Toast.LENGTH_SHORT).show();
            return;
        }
        enviando = true;
        binding.btnCrearEvento.setEnabled(false);
        binding.btnCrearEvento.setText(R.string.enviando);
        Context contexto = requireContext().getApplicationContext();
        String titulo = binding.etTituloEvento.getText().toString().trim();
        String descripcion = binding.etDescripcionEvento.getText().toString().trim();
        Evento.crear(Sesion.getToken(contexto), tipos.get(posicion - 1).getId_tipo_evento(), titulo,
                descripcion.isEmpty() ? null : descripcion, fechaApi, new Callback<Evento>() {
            @Override
            public void onResponse(Call<Evento> call, Response<Evento> response) {
                if(!isAdded() || binding == null) return;
                if(response.isSuccessful() && response.body() != null){
                    Evento creado = response.body();
                    ArrayList<Evento> lista = new ArrayList<>();
                    lista.add(creado);
                    if(vm.getEventos().getValue() != null) lista.addAll(vm.getEventos().getValue());
                    vm.setEventos(lista);
                    new Thread(() -> Evento.reemplazarLocales(contexto, creado.getIdComunidad(), lista)).start();
                    Toast.makeText(contexto, R.string.aviso_evento_creado, Toast.LENGTH_SHORT).show();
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
            public void onFailure(Call<Evento> call, Throwable throwable) {
                if(!isAdded() || binding == null) return;
                terminarEnvio();
                Toast.makeText(contexto, R.string.error_conectar_reintentar, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void terminarEnvio(){
        enviando = false;
        binding.btnCrearEvento.setEnabled(true);
        binding.btnCrearEvento.setText(R.string.crear_evento);
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("fechaApi", fechaApi);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
