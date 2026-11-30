package com.ialexanderc.vecindex.fragmentos.representante;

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

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.gson.JsonObject;
import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.activities.Acceso;
import com.ialexanderc.vecindex.databinding.FragmentHabitantesRepBinding;
import com.ialexanderc.vecindex.fragmentos.api.ApiVecindex;
import com.ialexanderc.vecindex.modelo.representante.Integrante;
import com.ialexanderc.vecindex.modelo.utilidades.Sesion;
import com.ialexanderc.vecindex.modelo.utilidades.habitantes.HabitantesAdapter;
import com.ialexanderc.vecindex.viewmodels.RepresentanteViewModel;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HabitantesRep extends Fragment {
    private FragmentHabitantesRepBinding binding;
    private RepresentanteViewModel vm;
    private HabitantesAdapter adapter;
    private boolean eliminando;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHabitantesRepBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        vm = new ViewModelProvider(requireActivity()).get(RepresentanteViewModel.class);
        adapter = new HabitantesAdapter(new ArrayList<>(), this::confirmar);
        binding.recycler.setAdapter(adapter);
        binding.refresh.setOnRefreshListener(this::cargar);
        binding.refresh.setRefreshing(true);
        cargarLocal();
    }

    private void cargarLocal(){
        Context contexto = requireContext().getApplicationContext();
        new Thread(() -> {
            List<Integrante> locales = Integrante.obtenerLocales(contexto);
            Activity actividad = getActivity();
            if(actividad == null) return;
            actividad.runOnUiThread(() -> {
                if(!isAdded() || binding == null) return;
                adapter.actualizar(locales);
                cargar();
            });
        }).start();
    }

    private void cargar(){
        Context contexto = requireContext().getApplicationContext();
        Integrante.listar(Sesion.getToken(contexto), new Callback<List<Integrante>>() {
            @Override
            public void onResponse(Call<List<Integrante>> call, Response<List<Integrante>> response) {
                if(!isAdded() || binding == null) return;
                binding.refresh.setRefreshing(false);
                if(response.isSuccessful() && response.body() != null){
                    List<Integrante> integrantes = response.body();
                    adapter.actualizar(integrantes);
                    binding.txtSinHabitantes.setVisibility(integrantes.isEmpty() ? View.VISIBLE : View.GONE);
                    new Thread(() -> Integrante.reemplazarLocales(contexto, integrantes)).start();
                    return;
                }
                error(contexto, response);
                if(response.code() == 404) vm.setConComunidad(false);
            }

            @Override
            public void onFailure(Call<List<Integrante>> call, Throwable throwable) {
                if(!isAdded() || binding == null) return;
                binding.refresh.setRefreshing(false);
                Toast.makeText(contexto, R.string.aviso_sin_conexion_lectura, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void confirmar(Integrante integrante){
        new MaterialAlertDialogBuilder(requireContext())
                .setMessage(getString(R.string.eliminar_habitante_confirmar, integrante.getNombre()))
                .setNegativeButton(R.string.cancelar, null)
                .setPositiveButton(R.string.eliminar, (dialogo, boton) -> eliminar(integrante))
                .show();
    }

    private void eliminar(Integrante integrante){
        if(eliminando) return;
        eliminando = true;
        Context contexto = requireContext().getApplicationContext();
        Toast.makeText(contexto, R.string.estado_eliminando, Toast.LENGTH_SHORT).show();
        integrante.eliminar(Sesion.getToken(contexto), new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                eliminando = false;
                if(!isAdded() || binding == null) return;
                if(response.isSuccessful()){
                    Toast.makeText(contexto, R.string.habitante_eliminado, Toast.LENGTH_SHORT).show();
                    new Thread(() -> integrante.borrarLocal(contexto)).start();
                    cargar();
                    return;
                }
                error(contexto, response);
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable throwable) {
                eliminando = false;
                if(!isAdded() || binding == null) return;
                Toast.makeText(contexto, R.string.error_conectar_reintentar, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void error(Context contexto, Response<?> response){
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
