package com.ialexanderc.vecindex.fragmentos.general;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Parcelable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.activities.HabitanteActivity;
import com.ialexanderc.vecindex.activities.RepresentanteActivity;
import com.ialexanderc.vecindex.fragmentos.api.ApiVecindex;
import com.ialexanderc.vecindex.modelo.habitante.Habitante;
import com.ialexanderc.vecindex.modelo.habitante.Membresia;
import com.ialexanderc.vecindex.modelo.representante.Representante;
import com.ialexanderc.vecindex.modelo.utilidades.Sesion;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Carga extends Fragment {
    private String rol;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_carga, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        String token = Sesion.getToken(requireContext());
        rol = Sesion.getRol(requireContext());

        if(token == null){
            despertar();
        }else if("habitante".equals(rol)){
            new Habitante().obtenerPerfil(token, perfil());
        }else if ("representante".equals(rol)){
            new Representante().obtenerPerfil(token, perfil());
        }else {
            Sesion.cerrar(requireContext());
            despertar();
        }
    }

    private Callback<JsonObject> perfil(){
        return new Callback<>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (!isAdded()) return;
                if (response.isSuccessful() && response.body() != null) {
                    abrirInicio(response.body());
                    return;
                }
                if (response.code() == 401 || response.code() == 403)
                    Sesion.cerrar(requireContext());
                String error = ApiVecindex.leerError(response);
                Toast.makeText(requireContext(), error != null ? error : getString(R.string.error_generico), Toast.LENGTH_LONG).show();
                irAPrimerPantalla();
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), R.string.aviso_sin_conexion_lectura, Toast.LENGTH_LONG).show();
                abrirLocal();
            }
        };
    }

    private void abrirInicio(JsonObject dato) {
        int idUsuario = dato.get("id_usuario").getAsInt();
        String nombre = dato.get("nombre").getAsString();
        String correo = dato.get("correo").getAsString();
        String fechaRegistro = texto(dato, "fecha_registro");
        int idEstado = dato.get("id_estado").getAsInt();
        Context contexto = requireContext().getApplicationContext();
        if ("habitante".equals(rol)) {
            Habitante habitante = new Habitante(idUsuario, rol, nombre, correo, null, fechaRegistro, dato.get("id_habitante").getAsInt(), idEstado);
            List<Membresia> membresias = new ArrayList<>();
            agregarIntegrantes(dato.getAsJsonArray("membresias"), membresias);
            agregarIntegrantes(dato.getAsJsonArray("solicitudes"), membresias);
            new Thread(() -> {
                habitante.guardarLocal(contexto, membresias);
                Activity actividad = getActivity();
                if (actividad == null) return;
                actividad.runOnUiThread(() -> {
                    if (isAdded()) abrir(habitante);
                });
            }).start();
        } else {
            Representante representante = new Representante(idUsuario, rol, nombre, correo, null, fechaRegistro, dato.get("id_representante").getAsInt(), null, texto(dato, "vigencia"), idEstado);
            new Thread(() -> {
                Representante local = Representante.obtenerLocal(contexto);
                if (local != null) representante.setComunidad(local.getId_comunidad(), local.getId_estado_comunidad(), local.getEstado_comunidad());
                representante.actualizarLocal(contexto);
                Activity actividad = getActivity();
                if (actividad == null) return;
                actividad.runOnUiThread(() -> {
                    if (isAdded()) abrir(representante);
                });
            }).start();
        }
    }

    private void abrirLocal() {
        Context contexto = requireContext().getApplicationContext();
        new Thread(() -> {
            Parcelable usuario = "habitante".equals(rol) ? Habitante.obtenerLocal(contexto) : Representante.obtenerLocal(contexto);
            Activity actividad = getActivity();
            if (actividad == null) return;
            actividad.runOnUiThread(() -> {
                if (isAdded()) abrir(usuario);
            });
        }).start();
    }

    private void abrir(Parcelable usuario) {
        boolean esHabitante = "habitante".equals(rol);
        Intent intent = new Intent(requireContext(), esHabitante ? HabitanteActivity.class : RepresentanteActivity.class);
        if (usuario != null) intent.putExtra(esHabitante ? "HABITANTE" : "REPRESENTANTE", usuario);
        startActivity(intent);
        requireActivity().finish();
    }

    private void agregarIntegrantes(JsonArray arreglo, List<Membresia> lista) {
        if (arreglo == null) return;
        for (JsonElement elemento : arreglo) {
            JsonObject m = elemento.getAsJsonObject();
            lista.add(new Membresia(
                    m.get("id_integrante").getAsInt(),
                    m.get("id_estado").getAsInt(),
                    m.get("id_comunidad").getAsInt(),
                    m.has("silenciado") && !m.get("silenciado").isJsonNull() && m.get("silenciado").getAsBoolean(),
                    texto(m, "fecha_solicitud"),
                    texto(m, "estado"),
                    texto(m, "comunidad")));
        }
    }

    private String texto(JsonObject objeto, String clave) {
        JsonElement valor = objeto.get(clave);
        return valor == null || valor.isJsonNull() ? null : valor.getAsString();
    }

    private void despertar(){
        ApiVecindex.despertar(new Callback<>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                irAPrimerPantalla();
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                irAPrimerPantalla();
            }
        });
    }

    private void irAPrimerPantalla(){
        if(!isAdded()) return;
        NavHostFragment.findNavController(this).navigate(R.id.action_carga_a_primer);
    }
}