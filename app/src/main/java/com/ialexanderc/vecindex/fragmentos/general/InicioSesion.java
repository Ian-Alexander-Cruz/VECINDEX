package com.ialexanderc.vecindex.fragmentos.general;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;


import com.google.gson.JsonObject;
import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.activities.HabitanteActivity;
import com.ialexanderc.vecindex.activities.RepresentanteActivity;
import com.ialexanderc.vecindex.databinding.FragmentInicioSesionBinding;
import com.ialexanderc.vecindex.fragmentos.api.ApiVecindex;
import com.ialexanderc.vecindex.modelo.habitante.Habitante;
import com.ialexanderc.vecindex.modelo.habitante.Usuario;
import com.ialexanderc.vecindex.modelo.representante.Representante;
import com.ialexanderc.vecindex.modelo.utilidades.Formulario;
import com.ialexanderc.vecindex.modelo.utilidades.Sesion;
import com.ialexanderc.vecindex.modelo.utilidades.Validador;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class InicioSesion extends Fragment {
    FragmentInicioSesionBinding binding;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentInicioSesionBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Formulario formulario = new Formulario(binding.btnIniciarSesion, Color.parseColor("#201C4E"));
        formulario.agregar(binding.etEmail, binding.txtErrCorreoIs, Validador::validarCorreo);
        formulario.agregar(binding.etContraseA, binding.txtErrContraIs, Validador::validarContra);
        binding.btnIniciarSesion.setOnClickListener(v->{
            if (!formulario.validar()){
                Toast.makeText(v.getContext(), getString(R.string.aviso_ingresa_campos), Toast.LENGTH_SHORT).show();
            }else{
                binding.btnIniciarSesion.setEnabled(false);
                binding.btnIniciarSesion.setText(R.string.iniciando_sesion);
                Usuario usuario = new Usuario();
                usuario.setCorreo(binding.etEmail.getText().toString());
                usuario.setContra(binding.etContraseA.getText().toString());
                inciarSesion(usuario);
            }
        });

    }

    public void inciarSesion(Usuario usuario){
        usuario.iniciarSesion(new Callback<>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (!isAdded()) return;
                if (response.isSuccessful() && response.body() != null) {
                    JsonObject dato = response.body().getAsJsonObject("usuario");
                    String token = response.body().get("token").getAsString();
                    abrirInicio(token, dato);
                } else {
                    String error = ApiVecindex.leerError(response);
                    Toast.makeText(requireContext(), error != null ? error : getString(R.string.error_generico), Toast.LENGTH_LONG).show();
                    restaurarBoton();
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), R.string.error_conectar_reintentar, Toast.LENGTH_LONG).show();
                restaurarBoton();
            }
        });
    }

    private void abrirInicio(String token, JsonObject dato) {
        Intent intent;
        int idUsuario = dato.get("id_usuario").getAsInt();
        String correo = dato.get("correo").getAsString();
        String nombre = dato.get("nombre").getAsString();
        String rol = dato.get("rol").getAsString();
        int idEstado = dato.get("id_estado").getAsInt();
        if (rol.equals("habitante")){
            Habitante habitante = new Habitante(idUsuario, rol, nombre, correo, null, null, dato.get("id_habitante").getAsInt(), idEstado);
            intent = new Intent(requireContext(), HabitanteActivity.class);
            intent.putExtra("HABITANTE", habitante);
        }else if (rol.equals("representante")){
            Representante representante = new Representante(idUsuario, rol, nombre, correo, null, null, dato.get("id_representante").getAsInt(), null, null, idEstado);
            intent = new Intent(requireContext(), RepresentanteActivity.class);
            intent.putExtra("REPRESENTANTE", representante);
        }else {
            Toast.makeText(requireContext(), R.string.error_tipo_cuenta, Toast.LENGTH_SHORT).show();
            restaurarBoton();
            return;
        }
        Sesion.guardar(requireContext(), token, rol);
        startActivity(intent);
        requireActivity().finish();
    }

    private void restaurarBoton() {
        binding.btnIniciarSesion.setEnabled(true);
        binding.btnIniciarSesion.setText(R.string.iniciar_sesion);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}