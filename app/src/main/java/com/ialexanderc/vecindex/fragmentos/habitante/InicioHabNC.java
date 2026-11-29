package com.ialexanderc.vecindex.fragmentos.habitante;

import static com.ialexanderc.vecindex.modelo.utilidades.XMLUtilities.irAActivityIzquierda;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.gson.JsonObject;
import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.activities.Acceso;
import com.ialexanderc.vecindex.databinding.FragmentInicioHabNCBinding;
import com.ialexanderc.vecindex.fragmentos.api.ApiVecindex;
import com.ialexanderc.vecindex.modelo.habitante.Habitante;
import com.ialexanderc.vecindex.modelo.habitante.Membresia;
import com.ialexanderc.vecindex.modelo.utilidades.Sesion;
import com.ialexanderc.vecindex.modelo.utilidades.membresias.ItemInicio;
import com.ialexanderc.vecindex.modelo.utilidades.membresias.MembresiasAdapter;
import com.ialexanderc.vecindex.modelo.utilidades.membresias.Titulo;
import com.ialexanderc.vecindex.viewmodels.HabitanteViewModel;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class InicioHabNC extends Fragment {
    private FragmentInicioHabNCBinding binding;
    private HabitanteViewModel vm;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentInicioHabNCBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        vm = new ViewModelProvider(requireActivity()).get(HabitanteViewModel.class);
        getParentFragmentManager().setFragmentResultListener("solicitud_enviada", getViewLifecycleOwner(), (clave, datos) -> cargar());
        binding.refresh.setOnRefreshListener(this::recargar);
        cargar();
    }

    private void cargar(){
        Context contexto = requireContext().getApplicationContext();
        new Thread(() -> {
            List<Membresia> membresias = Membresia.obtenerLocales(contexto);
            List<Membresia> solicitudes = Membresia.obtenerSolicitudesLocales(contexto);
            Activity actividad = getActivity();
            if(actividad == null) return;
            actividad.runOnUiThread(() -> {
                if(isAdded() && binding != null) mostrar(membresias, solicitudes);
            });
        }).start();
    }

    private void recargar(){
        Context contexto = requireContext().getApplicationContext();
        new Habitante().obtenerPerfil(Sesion.getToken(contexto), new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if(!isAdded() || binding == null) return;
                if(response.isSuccessful() && response.body() != null){
                    List<Membresia> membresias = Membresia.desdePerfil(response.body());
                    new Thread(() -> {
                        Membresia.reemplazarLocales(contexto, membresias);
                        Activity actividad = getActivity();
                        if(actividad == null) return;
                        actividad.runOnUiThread(() -> {
                            if(!isAdded() || binding == null) return;
                            binding.refresh.setRefreshing(false);
                            cargar();
                        });
                    }).start();
                    return;
                }
                binding.refresh.setRefreshing(false);
                String error = ApiVecindex.leerError(response);
                Toast.makeText(contexto, error != null ? error : getString(R.string.error_generico), Toast.LENGTH_LONG).show();
                if(response.code() == 401 || response.code() == 403){
                    Sesion.cerrar(contexto);
                    irAActivityIzquierda(requireActivity(), Acceso.class, true);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable throwable) {
                if(!isAdded() || binding == null) return;
                binding.refresh.setRefreshing(false);
                Toast.makeText(contexto, R.string.aviso_sin_conexion_lectura, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void mostrar(List<Membresia> membresias, List<Membresia> solicitudes){
        List<ItemInicio> items = new ArrayList<>();
        if(!membresias.isEmpty()){
            items.add(titulo(R.string.tus_comunidades));
            items.addAll(membresias);
        }
        if(!solicitudes.isEmpty()){
            items.add(titulo(R.string.tus_solicitudes));
            items.addAll(solicitudes);
        }
        binding.layoutSinComunidad.setVisibility(membresias.isEmpty() ? View.VISIBLE : View.GONE);
        binding.rvMembresias.setAdapter(new MembresiasAdapter(items, membresia -> {
            vm.setMembresia(membresia);
            vm.setConComunidad(true);
        }, this::borrarSolicitud));
    }

    private void borrarSolicitud(Membresia solicitud){
        Context contexto = requireContext().getApplicationContext();
        Toast.makeText(contexto, R.string.estado_eliminando, Toast.LENGTH_SHORT).show();
        solicitud.borrarSolicitud(Sesion.getToken(contexto), new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if(!isAdded()) return;
                if(response.isSuccessful()){
                    new Thread(() -> {
                        solicitud.borrarLocal(contexto);
                        Activity actividad = getActivity();
                        if(actividad == null) return;
                        actividad.runOnUiThread(() -> {
                            if(!isAdded() || binding == null) return;
                            Toast.makeText(contexto, R.string.solicitud_borrada, Toast.LENGTH_SHORT).show();
                            cargar();
                        });
                    }).start();
                    return;
                }
                String error = ApiVecindex.leerError(response);
                Toast.makeText(contexto, error != null ? error : getString(R.string.error_generico), Toast.LENGTH_LONG).show();
                if(response.code() == 401 || response.code() == 403){
                    Sesion.cerrar(contexto);
                    irAActivityIzquierda(requireActivity(), Acceso.class, true);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable throwable) {
                if(!isAdded()) return;
                Toast.makeText(contexto, R.string.error_conectar_reintentar, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private Titulo titulo(int idTexto){
        Titulo titulo = new Titulo();
        titulo.setTexto(getString(idTexto));
        return  titulo;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}