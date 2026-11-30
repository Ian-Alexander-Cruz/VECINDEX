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
import com.ialexanderc.vecindex.databinding.FragmentInicioRepBinding;
import com.ialexanderc.vecindex.fragmentos.api.ApiVecindex;
import com.ialexanderc.vecindex.fragmentos.habitante.DetallePeticion;
import com.ialexanderc.vecindex.modelo.general.Comunidad;
import com.ialexanderc.vecindex.modelo.general.Encuesta;
import com.ialexanderc.vecindex.modelo.general.Peticion;
import com.ialexanderc.vecindex.modelo.general.Publicacion;
import com.ialexanderc.vecindex.modelo.representante.Representante;
import com.ialexanderc.vecindex.modelo.utilidades.Sesion;
import com.ialexanderc.vecindex.modelo.utilidades.inicioHab.InicioAdapter;
import com.ialexanderc.vecindex.modelo.utilidades.inicioHab.ItemsInicioHab;
import com.ialexanderc.vecindex.viewmodels.RepresentanteViewModel;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class InicioRep extends Fragment {
    private FragmentInicioRepBinding binding;
    private RepresentanteViewModel vm;
    private InicioAdapter adapter;
    private int idComunidad;
    private Comunidad cabecera;
    private final List<ItemsInicioHab> contenido = new ArrayList<>();
    private Comunidad comunidadApi;
    private List<Publicacion> publicacionesApi;
    private List<Encuesta> encuestasApi;
    private List<Peticion> peticionesApi;
    private int pendientes;
    private boolean errorMostrado;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentInicioRepBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        vm = new ViewModelProvider(requireActivity()).get(RepresentanteViewModel.class);
        adapter = new InicioAdapter(new ArrayList<>(), null, null,
                peticion -> DetallePeticion.nueva(peticion.getId_peticion()).show(getChildFragmentManager(), "DetallePeticion"));
        binding.recycler.setAdapter(adapter);
        binding.chips.setOnCheckedStateChangeListener((grupo, ids) -> mostrar());
        binding.btnSolicitudes.setOnClickListener(v -> mostrarSolicitudes());
        binding.refresh.setOnRefreshListener(this::recargar);
        requireActivity().getSupportFragmentManager().setFragmentResultListener("contenido_creado",
                getViewLifecycleOwner(), (clave, datos) -> recargar());
        binding.refresh.setRefreshing(true);
        cargarLocal();
    }

    private void mostrarSolicitudes() {
        new SolicitudesEntrada().show(getChildFragmentManager(), "SolicitudesEntrada");
    }

    private void cargarLocal(){
        Context context = requireContext().getApplicationContext();
        new Thread(() -> {
            Representante representante = Representante.obtenerLocal(context);
            int id = representante != null ? representante.getId_comunidad() : 0;
            Comunidad comunidad = null;
            List<ItemsInicioHab> locales = new ArrayList<>();
            if(id > 0){
                comunidad = Comunidad.obtenerLocal(context, id);
                locales.addAll(Publicacion.obtenerLocales(context, id));
                locales.addAll(Encuesta.obtenerLocales(context, id));
                locales.addAll(Peticion.obtenerLocales(context, id));
            }
            Comunidad local = comunidad;
            Activity activity = getActivity();
            if(activity == null) return;
            activity.runOnUiThread(() -> {
                if(!isAdded() || binding == null) return;
                idComunidad = id;
                cabecera = local;
                contenido.clear();
                contenido.addAll(locales);
                ordenar();
                cargar();
                mostrar();
            });
        }).start();
    }

    private void recargar(){
        if(pendientes > 0) return;
        comunidadApi = null;
        publicacionesApi = null;
        encuestasApi = null;
        peticionesApi = null;
        errorMostrado = false;
        cargar();
    }

    private void cargar(){
        String token = Sesion.getToken(requireContext());
        pendientes = 4;

        new Representante().obtenerComunidad(token, new Callback<>() {
            @Override
            public void onResponse(Call<Comunidad> call, Response<Comunidad> response) {
                if(revisar(response)) comunidadApi = response.body();
                terminar();
            }

            @Override
            public void onFailure(Call<Comunidad> call, Throwable throwable) {
                fallo();
            }
        });

        Publicacion.listarMias(token, new Callback<>() {
            @Override
            public void onResponse(Call<List<Publicacion>> call, Response<List<Publicacion>> response) {
                if(revisar(response)) publicacionesApi = response.body();
                terminar();
            }

            @Override
            public void onFailure(Call<List<Publicacion>> call, Throwable throwable) {
                fallo();
            }
        });

        Encuesta.listarMias(token, new Callback<>() {
            @Override
            public void onResponse(Call<List<Encuesta>> call, Response<List<Encuesta>> response) {
                if(revisar(response)) encuestasApi = response.body();
                terminar();
            }

            @Override
            public void onFailure(Call<List<Encuesta>> call, Throwable throwable) {
                fallo();
            }
        });

        Peticion.listarMias(token, new Callback<>() {
            @Override
            public void onResponse(Call<List<Peticion>> call, Response<List<Peticion>> response) {
                if(revisar(response)) peticionesApi = response.body();
                terminar();
            }

            @Override
            public void onFailure(Call<List<Peticion>> call, Throwable throwable) {
                fallo();
            }
        });
    }

    private boolean revisar(Response<?> response){
        if(!isAdded() || binding == null) return false;
        if(response.isSuccessful() && response.body() != null) return true;
        if(errorMostrado) return false;
        errorMostrado = true;
        String error = ApiVecindex.leerError(response);
        Toast.makeText(requireContext(), error != null ? error : getString(R.string.error_generico), Toast.LENGTH_LONG).show();
        if(response.code() == 401 || response.code() == 403){
            Sesion.cerrar(requireContext());
            irAActivityIzquierda(requireActivity(), Acceso.class, true);
        } else if(response.code() == 404){
            vm.setConComunidad(false);
        }
        return false;
    }

    private void fallo(){
        if(isAdded() && binding != null && !errorMostrado){
            errorMostrado = true;
            Toast.makeText(requireContext(), R.string.aviso_sin_conexion_lectura, Toast.LENGTH_SHORT).show();
        }
        terminar();
    }

    private void terminar(){
        pendientes--;
        if(pendientes > 0 || !isAdded() || binding == null) return;
        binding.refresh.setRefreshing(false);
        if(comunidadApi != null){
            if(comunidadApi.getId_estado() != 1){
                vm.setConComunidad(false);
                return;
            }
            cabecera = comunidadApi;
            idComunidad = comunidadApi.getId_comunidad();
        }
        if(publicacionesApi != null){
            quitar(ItemsInicioHab.PUBLICACIONES);
            contenido.addAll(publicacionesApi);
        }
        if(encuestasApi != null){
            quitar(ItemsInicioHab.ENCUESTAS);
            contenido.addAll(encuestasApi);
        }
        if(peticionesApi != null){
            quitar(ItemsInicioHab.PETICIONES);
            contenido.addAll(peticionesApi);
        }
        ordenar();
        mostrar();
        guardarLocal();
    }

    private void quitar(int tipo){
        contenido.removeIf(item -> item.getTipoItem() == tipo);
    }

    private void guardarLocal(){
        Context context = requireContext().getApplicationContext();
        if(Sesion.getToken(context) == null || idComunidad <= 0) return;
        int id = idComunidad;
        Comunidad comunidad = comunidadApi;
        List<Publicacion> publicaciones = publicacionesApi;
        List<Encuesta> encuestas = encuestasApi;
        List<Peticion> peticiones = peticionesApi;

        new Thread(() -> {
            if(comunidad != null) comunidad.guardarLocal(context);
            if(publicaciones != null) Publicacion.reemplazarLocales(context, id, publicaciones);
            if(encuestas != null) Encuesta.reemplazarLocales(context, id, encuestas);
            if(peticiones != null) Peticion.reemplazarLocales(context, id, peticiones);
        }).start();
    }

    private void ordenar(){
        contenido.sort((a, b) -> fechaOrden(b).compareTo(fechaOrden(a)));
    }

    private String fechaOrden(ItemsInicioHab item){
        return item.getFecha() == null ? "" : item.getFecha();
    }

    private void mostrar(){
        int tipo = tipoSeleccionado();
        List<ItemsInicioHab> items = new ArrayList<>();
        if(cabecera != null) items.add(cabecera);
        List<ItemsInicioHab> filtrados = contenido.stream()
                .filter(item -> tipo == -1 || item.getTipoItem() == tipo)
                .collect(Collectors.toList());
        if(tipo == ItemsInicioHab.PETICIONES)
            filtrados.sort((a, b) -> ((Peticion) b).getTotal_apoyos() - ((Peticion) a).getTotal_apoyos());
        items.addAll(filtrados);
        adapter.actualizar(items);
        boolean vacio = items.size() == (cabecera != null ? 1 : 0);
        binding.txtSinContenido.setVisibility(vacio && pendientes == 0 ? View.VISIBLE : View.GONE);
    }

    private int tipoSeleccionado(){
        int id = binding.chips.getCheckedChipId();
        if(id == R.id.chip_publicaciones) return ItemsInicioHab.PUBLICACIONES;
        if(id == R.id.chip_encuestas) return ItemsInicioHab.ENCUESTAS;
        if(id == R.id.chip_peticiones) return ItemsInicioHab.PETICIONES;
        return -1;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
