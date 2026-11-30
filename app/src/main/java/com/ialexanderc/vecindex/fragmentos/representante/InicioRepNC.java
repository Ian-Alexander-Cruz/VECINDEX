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

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.activities.Acceso;
import com.ialexanderc.vecindex.databinding.FragmentInicioRepNCBinding;
import com.ialexanderc.vecindex.fragmentos.api.ApiVecindex;
import com.ialexanderc.vecindex.modelo.general.Comunidad;
import com.ialexanderc.vecindex.modelo.representante.Representante;
import com.ialexanderc.vecindex.modelo.utilidades.Sesion;
import com.ialexanderc.vecindex.modelo.utilidades.comunidad.ComunidadRepAdapter;
import com.ialexanderc.vecindex.viewmodels.RepresentanteViewModel;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class InicioRepNC extends Fragment {
    private FragmentInicioRepNCBinding binding;
    private RepresentanteViewModel vm;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentInicioRepNCBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        vm = new ViewModelProvider(requireActivity()).get(RepresentanteViewModel.class);
        binding.refresh.setOnRefreshListener(this::recargar);
        cargar();
        binding.refresh.setRefreshing(true);
        recargar();
    }

    private void cargar(){
        Context contexto = requireContext().getApplicationContext();
        new Thread(() -> {
            Representante representante = Representante.obtenerLocal(contexto);
            Comunidad comunidad = representante != null && representante.getId_comunidad() > 0
                    ? Comunidad.obtenerLocal(contexto, representante.getId_comunidad()) : null;
            Activity actividad = getActivity();
            if(actividad == null) return;
            actividad.runOnUiThread(() -> {
                if(!isAdded() || binding == null) return;
                if(comunidad == null) mostrar(null, 0, null);
                else mostrar(comunidad, representante.getId_estado_comunidad(), representante.getEstado_comunidad());
            });
        }).start();
    }

    private void recargar(){
        Context contexto = requireContext().getApplicationContext();
        Representante representante = vm.getRepresentante().getValue();
        new Representante().obtenerComunidad(Sesion.getToken(contexto), new Callback<Comunidad>() {
            @Override
            public void onResponse(Call<Comunidad> call, Response<Comunidad> response) {
                if(!isAdded() || binding == null) return;
                Comunidad comunidad = response.isSuccessful() ? response.body() : null;
                if(comunidad == null && response.code() != 404){
                    binding.refresh.setRefreshing(false);
                    String error = ApiVecindex.leerError(response);
                    Toast.makeText(contexto, error != null ? error : getString(R.string.error_generico), Toast.LENGTH_LONG).show();
                    if(response.code() == 401 || response.code() == 403){
                        Sesion.cerrar(contexto);
                        irAActivityIzquierda(requireActivity(), Acceso.class, true);
                    }
                    return;
                }
                if(representante != null){
                    if(comunidad == null) representante.setComunidad(0, 0, null);
                    else representante.setComunidad(comunidad.getId_comunidad(), comunidad.getId_estado(), comunidad.getEstado());
                }
                new Thread(() -> {
                    if(comunidad != null) comunidad.guardarLocal(contexto);
                    if(representante != null) representante.actualizarLocal(contexto);
                    Activity actividad = getActivity();
                    if(actividad == null) return;
                    actividad.runOnUiThread(() -> {
                        if(!isAdded() || binding == null) return;
                        binding.refresh.setRefreshing(false);
                        if(comunidad == null) mostrar(null, 0, null);
                        else mostrar(comunidad, comunidad.getId_estado(), comunidad.getEstado());
                    });
                }).start();
            }

            @Override
            public void onFailure(Call<Comunidad> call, Throwable throwable) {
                if(!isAdded() || binding == null) return;
                binding.refresh.setRefreshing(false);
                Toast.makeText(contexto, R.string.aviso_sin_conexion_lectura, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void mostrar(Comunidad comunidad, int idEstado, String estado){
        List<Comunidad> comunidades = new ArrayList<>();
        if(comunidad != null) comunidades.add(comunidad);
        binding.layoutSinComunidad.setVisibility(comunidades.isEmpty() ? View.VISIBLE : View.GONE);
        binding.rvComunidad.setAdapter(new ComunidadRepAdapter(comunidades, idEstado, estado, () -> vm.setConComunidad(true)));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
