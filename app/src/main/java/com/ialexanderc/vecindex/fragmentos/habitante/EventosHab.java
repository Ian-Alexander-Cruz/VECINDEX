package com.ialexanderc.vecindex.fragmentos.habitante;

import static com.ialexanderc.vecindex.modelo.utilidades.XMLUtilities.irAActivityIzquierda;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.activities.Acceso;
import com.ialexanderc.vecindex.databinding.FragmentEventosHabBinding;
import com.ialexanderc.vecindex.fragmentos.api.ApiVecindex;
import com.ialexanderc.vecindex.modelo.general.Evento;
import com.ialexanderc.vecindex.modelo.habitante.Membresia;
import com.ialexanderc.vecindex.modelo.utilidades.Sesion;
import com.ialexanderc.vecindex.modelo.utilidades.eventos.EventosAdapter;
import com.ialexanderc.vecindex.viewmodels.HabitanteViewModel;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EventosHab extends Fragment {
    private FragmentEventosHabBinding binding;
    private HabitanteViewModel vm;
    private EventosAdapter adapter;
    private final List<Evento> eventos = new ArrayList<>();
    private int idComunidad;
    private boolean cargando;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentEventosHabBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        vm = new ViewModelProvider(requireActivity()).get(HabitanteViewModel.class);
        adapter = new EventosAdapter(eventos, evento -> mostrarDetalle(evento));
        binding.recyclerEventos.setAdapter(adapter);
        Membresia membresia = vm.getMembresia().getValue();
        if(membresia == null){
            binding.refresh.setEnabled(false);
            mostrar();
            return;
        }
        idComunidad = membresia.getId_comunidad();
        binding.refresh.setOnRefreshListener(() -> cargar());
        binding.refresh.setRefreshing(true);
        cargarLocal();
    }

    private void cargarLocal(){
        Context contexto = requireContext().getApplicationContext();
        new Thread(() -> {
            List<Evento> locales = Evento.obtenerLocales(contexto, idComunidad);
            Activity actividad = getActivity();
            if(actividad == null) return;
            actividad.runOnUiThread(() -> {
                if(!isAdded() || binding == null) return;
                eventos.clear();
                eventos.addAll(locales);
                mostrar();
                cargar();
            });
        }).start();
    }

    private void mostrar(){
        adapter.notifyDataSetChanged();
        binding.txtEventosVacio.setVisibility(eventos.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void cargar(){
        if(cargando) return;
        cargando = true;
        Context contexto = requireContext().getApplicationContext();
        Evento.listar(Sesion.getToken(contexto), idComunidad, new Callback<>() {
            @Override
            public void onResponse(Call<List<Evento>> call, Response<List<Evento>> response) {
                cargando = false;
                if (!isAdded() || binding == null) return;
                binding.refresh.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null) {
                    List<Evento> nuevos = response.body();
                    eventos.clear();
                    eventos.addAll(nuevos);
                    mostrar();
                    new Thread(() -> Evento.reemplazarLocales(contexto, idComunidad, nuevos)).start();
                    return;
                }
                String error = ApiVecindex.leerError(response);
                Toast.makeText(contexto, error != null ? error : getString(R.string.error_generico), Toast.LENGTH_LONG).show();
                if (response.code() == 401) {
                    Sesion.cerrar(contexto);
                    irAActivityIzquierda(requireActivity(), Acceso.class, true);
                } else if (response.code() == 403) {
                    vm.setConComunidad(false);
                }
            }

            @Override
            public void onFailure(Call<List<Evento>> call, Throwable throwable) {
                cargando = false;
                if (!isAdded() || binding == null) return;
                binding.refresh.setRefreshing(false);
                Toast.makeText(contexto, R.string.aviso_sin_conexion_lectura, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void mostrarDetalle(Evento evento){
        String tipo = evento.getTipoEvento() == null ? "" : evento.getTipoEvento();
        String descripcion = evento.getDescripcion() == null ? "" : evento.getDescripcion();
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(evento.getTitulo())
                .setMessage(getString(R.string.evento_detalle, tipo, evento.getFechaTexto(), descripcion))
                .setPositiveButton(R.string.aceptar, null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

}