package com.ialexanderc.vecindex.fragmentos.general;

import static com.ialexanderc.vecindex.modelo.utilidades.XMLUtilities.irAActivityIzquierda;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.activities.Acceso;
import com.ialexanderc.vecindex.databinding.FragmentBuscarComunidadBinding;
import com.ialexanderc.vecindex.fragmentos.api.ApiVecindex;
import com.ialexanderc.vecindex.modelo.general.Comunidad;
import com.ialexanderc.vecindex.modelo.habitante.Membresia;
import com.ialexanderc.vecindex.modelo.utilidades.Sesion;
import com.ialexanderc.vecindex.modelo.utilidades.comunidad.ComunidadesAdapter;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BuscarComunidad extends DialogFragment {
    private FragmentBuscarComunidadBinding binding;
    private final List<Comunidad> comunidades = new ArrayList<>();
    private ComunidadesAdapter adapter;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentBuscarComunidadBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding.btnCerrarBuscar.setOnClickListener(v -> dismiss());
        adapter = new ComunidadesAdapter(new ArrayList<>(), this::confirmar);
        binding.rvComunidades.setAdapter(adapter);
        binding.btnBuscarConfirmar.setOnClickListener(v -> filtrar());
        binding.etBuscarComunidad.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                filtrar();
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }
        });
        cargar();
    }

    private void cargar(){
        Context contexto = requireContext().getApplicationContext();
        new Thread(() -> {
            List<Integer> ocupadas = new ArrayList<>();
            for(Membresia membresia : Membresia.obtenerLocales(contexto)) ocupadas.add(membresia.getId_comunidad());
            for(Membresia solicitud : Membresia.obtenerSolicitudesLocales(contexto)){
                if(solicitud.esPendiente()) ocupadas.add(solicitud.getId_comunidad());
            }
            Activity actividad = getActivity();
            if(actividad == null) return;
            actividad.runOnUiThread(() -> {
                if(isAdded() && binding != null) pedirComunidades(contexto, ocupadas);
            });
        }).start();
    }

    private void pedirComunidades(Context contexto, List<Integer> ocupadas){
        Comunidad.listar(Sesion.getToken(contexto), new Callback<List<Comunidad>>() {
            @Override
            public void onResponse(Call<List<Comunidad>> call, Response<List<Comunidad>> response) {
                if(!isAdded() || binding == null) return;
                if(response.isSuccessful() && response.body() != null){
                    comunidades.clear();
                    comunidades.addAll(response.body().stream()
                            .filter(comunidad -> !ocupadas.contains(comunidad.getId_comunidad()))
                            .collect(Collectors.toList()));
                    filtrar();
                    String codigo = getArguments() != null ? getArguments().getString("CODIGO") : null;
                    if(codigo != null) buscarCodigo(codigo, response.body(), ocupadas);
                    return;
                }
                mostrarError(contexto, response);
            }

            @Override
            public void onFailure(Call<List<Comunidad>> call, Throwable throwable) {
                if(!isAdded() || binding == null) return;
                Toast.makeText(contexto, R.string.error_sin_conexion, Toast.LENGTH_SHORT).show();
                binding.txtSinResultados.setVisibility(View.VISIBLE);
            }
        });
    }

    private void buscarCodigo(String codigo, List<Comunidad> todas, List<Integer> ocupadas){
        for(Comunidad comunidad : todas){
            if(codigo.equalsIgnoreCase(comunidad.getCodigo())){
                if(ocupadas.contains(comunidad.getId_comunidad())){
                    Toast.makeText(requireContext(), R.string.ya_en_comunidad, Toast.LENGTH_LONG).show();
                } else {
                    confirmar(comunidad);
                }
                return;
            }
        }
        Toast.makeText(requireContext(), R.string.codigo_no_encontrado, Toast.LENGTH_LONG).show();
    }

    private void filtrar(){
        String texto = normalizar(binding.etBuscarComunidad.getText().toString());
        List<Comunidad> resultado = comunidades.stream()
                .filter(comunidad -> normalizar(comunidad.getNombre()).contains(texto))
                .collect(Collectors.toList());
        adapter.actualizar(resultado);
        binding.txtSinResultados.setVisibility(resultado.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private String normalizar(String texto){
        if(texto == null) return "";
        return Normalizer.normalize(texto.trim().toLowerCase(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }

    private void confirmar(Comunidad comunidad){
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(comunidad.getNombre())
                .setMessage(R.string.confirmar_solicitud)
                .setNegativeButton(R.string.cancelar, null)
                .setPositiveButton(R.string.enviar_solicitud, (dialogo, boton) -> enviar(comunidad))
                .show();
    }

    private void enviar(Comunidad comunidad){
        Context contexto = requireContext().getApplicationContext();
        comunidad.solicitarIngreso(Sesion.getToken(contexto), new Callback<Membresia>() {
            @Override
            public void onResponse(Call<Membresia> call, Response<Membresia> response) {
                if(!isAdded()) return;
                if(response.isSuccessful() && response.body() != null){
                    Membresia solicitud = response.body();
                    solicitud.setComunidad(comunidad.getNombre());
                    new Thread(() -> {
                        solicitud.guardarLocal(contexto);
                        Activity actividad = getActivity();
                        if(actividad == null) return;
                        actividad.runOnUiThread(() -> {
                            if(!isAdded()) return;
                            Toast.makeText(contexto, R.string.solicitud_enviada, Toast.LENGTH_SHORT).show();
                            getParentFragmentManager().setFragmentResult("solicitud_enviada", new Bundle());
                            dismiss();
                        });
                    }).start();
                    return;
                }
                mostrarError(contexto, response);
            }

            @Override
            public void onFailure(Call<Membresia> call, Throwable throwable) {
                if(!isAdded()) return;
                Toast.makeText(contexto, R.string.error_conectar_reintentar, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void mostrarError(Context contexto, Response<?> response){
        String error = ApiVecindex.leerError(response);
        Toast.makeText(contexto, error != null ? error : getString(R.string.error_generico), Toast.LENGTH_LONG).show();
        if(response.code() == 401 || response.code() == 403){
            Sesion.cerrar(contexto);
            irAActivityIzquierda(requireActivity(), Acceso.class, true);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
