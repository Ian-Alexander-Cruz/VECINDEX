package com.ialexanderc.vecindex.fragmentos.general;

import android.graphics.Color;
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
import com.ialexanderc.vecindex.databinding.FragmentInicioSesionBinding;
import com.ialexanderc.vecindex.fragmentos.api.ApiVecindex;
import com.ialexanderc.vecindex.modelo.habitante.Usuario;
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
                if (response.isSuccessful() && response.body() != null
                        && response.body().has("token") && response.body().has("usuario")) {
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
        String rol = dato.get("rol").getAsString();
        if(!rol.equals("habitante") && !rol.equals("representante")){
            Toast.makeText(requireContext(), R.string.error_tipo_cuenta, Toast.LENGTH_SHORT).show();
            restaurarBoton();
            return;
        }
        Sesion.guardar(requireContext(), token, rol);
        NavHostFragment.findNavController(this).navigate(R.id.action_fragmentoInicioSesion_to_fragmentCarga);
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