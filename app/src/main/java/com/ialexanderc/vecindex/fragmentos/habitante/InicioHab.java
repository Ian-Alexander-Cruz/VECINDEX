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

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.activities.Acceso;
import com.ialexanderc.vecindex.databinding.FragmentInicioHabBinding;
import com.ialexanderc.vecindex.fragmentos.api.ApiVecindex;
import com.ialexanderc.vecindex.modelo.general.Comunidad;
import com.ialexanderc.vecindex.modelo.general.Encuesta;
import com.ialexanderc.vecindex.modelo.general.OpcionEncuesta;
import com.ialexanderc.vecindex.modelo.general.Peticion;
import com.ialexanderc.vecindex.modelo.general.Publicacion;
import com.ialexanderc.vecindex.modelo.habitante.Membresia;
import com.ialexanderc.vecindex.modelo.utilidades.Sesion;
import com.ialexanderc.vecindex.modelo.utilidades.inicioHab.InicioAdapter;
import com.ialexanderc.vecindex.modelo.utilidades.inicioHab.ItemsInicioHab;
import com.ialexanderc.vecindex.viewmodels.HabitanteViewModel;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class InicioHab extends Fragment {
    private FragmentInicioHabBinding binding;
    private HabitanteViewModel vm;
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
    private boolean votando;
    private boolean apoyando;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentInicioHabBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        vm = new ViewModelProvider(requireActivity()).get(HabitanteViewModel.class);
        adapter = new InicioAdapter(new ArrayList<>(), (encuesta, opcion) -> votar(encuesta, opcion),
                peticion -> apoyar(peticion),
                peticion -> DetallePeticion.nueva(peticion.getId_peticion()).show(getChildFragmentManager(), "DetallePeticion"));
        binding.recycler.setAdapter(adapter);
        binding.chips.setOnCheckedStateChangeListener((grupo, ids) -> mostrar());
        Membresia membresia = vm.getMembresia().getValue();
        if(membresia != null){
            idComunidad = membresia.getId_comunidad();
            binding.refresh.setOnRefreshListener(this::recargar);
            binding.refresh.setRefreshing(true);
            cargarLocal();
        }else {
            binding.refresh.setRefreshing(false);
        }
    }

    private void cargarLocal(){
        Context context = requireContext().getApplicationContext();
        new Thread(() -> {
            Comunidad comunidad = Comunidad.obtenerLocal(context, idComunidad);
            List<ItemsInicioHab> locales = new ArrayList<>();
            locales.addAll(Publicacion.obtenerLocales(context, idComunidad));
            locales.addAll(Encuesta.obtenerLocales(context, idComunidad));
            locales.addAll(Peticion.obtenerLocales(context, idComunidad));
            Activity activity = getActivity();

            if(activity == null) return;
            activity.runOnUiThread(() -> {
                if(!isAdded() || binding == null)return;
                cabecera = comunidad;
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

    private void apoyar(Peticion peticion){
        if(apoyando) return;
        apoyando = true;
        Context contexto = requireContext().getApplicationContext();
        Callback<Peticion> callback = new Callback<Peticion>() {
            @Override
            public void onResponse(Call<Peticion> call, Response<Peticion> response) {
                apoyando = false;
                if(!isAdded() || binding == null) return;
                if(response.isSuccessful() && response.body() != null){
                    Peticion actualizada = response.body();
                    int indice = contenido.indexOf(peticion);
                    if(indice >= 0) contenido.set(indice, actualizada);
                    mostrar();
                    new Thread(() -> actualizada.guardarLocal(contexto)).start();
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
            public void onFailure(Call<Peticion> call, Throwable throwable) {
                apoyando = false;
                if(!isAdded() || binding == null) return;
                Toast.makeText(contexto, R.string.error_conectar_reintentar, Toast.LENGTH_SHORT).show();
            }
        };
        String token = Sesion.getToken(contexto);
        if(peticion.isMi_apoyo()) peticion.quitarApoyo(token, callback);
        else peticion.apoyar(token, callback);
    }

    private void votar(Encuesta encuesta, OpcionEncuesta opcion){
        Integer miVoto = encuesta.getMi_voto();
        if(!encuesta.isAbierta()){
            Toast.makeText(requireContext(), R.string.encuesta_cerrada_aviso, Toast.LENGTH_SHORT).show();
            return;
        }
        if(miVoto != null && miVoto != opcion.getId_opcion()){
            Toast.makeText(requireContext(), R.string.encuesta_quita_primero, Toast.LENGTH_SHORT).show();
            return;
        }
        if(votando) return;
        votando = true;
        Context contexto = requireContext().getApplicationContext();
        String token = Sesion.getToken(contexto);
        Callback<Encuesta> callback = new Callback<>() {
            @Override
            public void onResponse(Call<Encuesta> call, Response<Encuesta> response) {
                votando = false;
                if (!isAdded() || binding == null) return;
                if (response.isSuccessful() && response.body() != null) {
                    Encuesta actualizada = response.body();
                    int indice = contenido.indexOf(encuesta);
                    if (indice >= 0) contenido.set(indice, actualizada);
                    mostrar();
                    Toast.makeText(contexto, actualizada.getMi_voto() == null ? R.string.voto_quitado : R.string.voto_registrado, Toast.LENGTH_SHORT).show();
                    new Thread(() -> actualizada.guardarLocal(contexto)).start();
                    return;
                }
                String error = ApiVecindex.leerError(response);
                Toast.makeText(contexto, error != null ? error : getString(R.string.error_generico), Toast.LENGTH_LONG).show();
                if (response.code() == 401 || response.code() == 403) {
                    Sesion.cerrar(contexto);
                    irAActivityIzquierda(requireActivity(), Acceso.class, true);
                }
            }

            @Override
            public void onFailure(Call<Encuesta> call, Throwable throwable) {
                votando = false;
                if (!isAdded() || binding == null) return;
                Toast.makeText(contexto, R.string.error_conectar_reintentar, Toast.LENGTH_SHORT).show();
            }
        };
        if(miVoto != null && miVoto == opcion.getId_opcion()) encuesta.quitarVoto(token, callback);
        else encuesta.votar(token, opcion.getId_opcion(), callback);
    }

    private void cargar(){
        String token = Sesion.getToken(requireContext());
        pendientes = 4;

        Comunidad.obtener(token, idComunidad, new Callback<>() {
            @Override
            public void onResponse(Call<Comunidad> call, Response<Comunidad> response) {
                if (revisar(response)) comunidadApi = response.body();
                terminar();
            }

            @Override
            public void onFailure(Call<Comunidad> call, Throwable throwable) {
                fallo();
            }
        });

        Publicacion.listar(token, idComunidad, new Callback<>() {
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

        Encuesta.listar(token, idComunidad, new Callback<>() {
            @Override
            public void onResponse(Call<List<Encuesta>> call, Response<List<Encuesta>> response) {
                if (revisar(response)) encuestasApi = response.body();
                terminar();
            }

            @Override
            public void onFailure(Call<List<Encuesta>> call, Throwable throwable) {
                fallo();
            }
        });

        Peticion.listar(token, idComunidad, new Callback<List<Peticion>>() {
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
        if(response.code() == 401){
            Sesion.cerrar(requireContext());
            irAActivityIzquierda(requireActivity(), Acceso.class, true);
        } else if(response.code() == 403){
            Toast.makeText(getContext(), R.string.error_sin_permiso_accion, Toast.LENGTH_SHORT).show();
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
        if(comunidadApi != null) cabecera = comunidadApi;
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
        if(Sesion.getToken(context) == null) return;
        Comunidad comunidad = comunidadApi;
        List<Publicacion> publicaciones = publicacionesApi;
        List<Encuesta> encuestas = encuestasApi;
        List<Peticion> peticiones = peticionesApi;

        new Thread(() -> {
            if(comunidad != null) comunidad.guardarLocal(context);
            if(publicaciones != null) Publicacion.reemplazarLocales(context, idComunidad, publicaciones);
            if(encuestas != null) Encuesta.reemplazarLocales(context, idComunidad, encuestas);
            if(peticiones != null) Peticion.reemplazarLocales(context, idComunidad, peticiones);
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
        items.addAll(contenido.stream()
                .filter(item -> tipo == -1 || item.getTipoItem() == tipo)
                .collect(Collectors.toList()));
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