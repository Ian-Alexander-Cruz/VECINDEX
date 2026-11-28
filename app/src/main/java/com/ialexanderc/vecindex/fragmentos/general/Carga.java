package com.ialexanderc.vecindex.fragmentos.general;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.google.gson.JsonObject;
import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.activities.HabitanteActivity;
import com.ialexanderc.vecindex.activities.RepresentanteActivity;
import com.ialexanderc.vecindex.fragmentos.api.ApiVecindex;
import com.ialexanderc.vecindex.modelo.habitante.Habitante;
import com.ialexanderc.vecindex.modelo.representante.Representante;
import com.ialexanderc.vecindex.modelo.utilidades.Sesion;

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
                //Todo: Lo hago cuando implemente la bd
                startActivity(new Intent(requireContext(), "habitante".equals(rol) ? HabitanteActivity.class : RepresentanteActivity.class));
                requireActivity().finish();
            }
        };
    }

    private void abrirInicio(JsonObject dato) {
        int idUsuario = dato.get("id_usuario").getAsInt();
        String nombre = dato.get("nombre").getAsString();
        String correo = dato.get("correo").getAsString();
        int idEstado = dato.get("id_estado").getAsInt();
        Intent intent;
        if ("habitante".equals(rol)) {
            Habitante habitante = new Habitante(idUsuario, rol, nombre, correo, null, null, dato.get("id_habitante").getAsInt(), idEstado);
            intent = new Intent(requireContext(), HabitanteActivity.class);
            intent.putExtra("HABITANTE", habitante);
        } else {
            Representante representante = new Representante(idUsuario, rol, nombre, correo, null, null, dato.get("id_representante").getAsInt(), null, null, idEstado);
            intent = new Intent(requireContext(), RepresentanteActivity.class);
            intent.putExtra("REPRESENTANTE", representante);
        }
        startActivity(intent);
        requireActivity().finish();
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