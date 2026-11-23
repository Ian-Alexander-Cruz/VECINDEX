package com.ialexanderc.vecindex.fragmentos.general;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.android.material.button.MaterialButton;
import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.databinding.FragmentRegistroBinding;
import com.ialexanderc.vecindex.modelo.habitante.Habitante;
import com.ialexanderc.vecindex.modelo.utilidades.Formulario;
import com.ialexanderc.vecindex.modelo.utilidades.Validador;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Registro extends Fragment {
    FragmentRegistroBinding binding;
    boolean exito = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentRegistroBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Formulario formulario = new Formulario(binding.btnRegistro, Color.parseColor("#201C4E"));
        formulario.agregar(binding.etNombre, binding.txtErrNombre, Validador::validarNombre);
        formulario.agregar(binding.etCorreo, binding.txtErrCorreo, Validador::validarCorreo);
        formulario.agregar(binding.etContra, binding.txtErrContra, Validador::validarContra);
        formulario.agregar(binding.etContraR, binding.txtErrContraR, s -> s.equals(binding.etContra.getText().toString()));


        binding.btnRegistro.setOnClickListener(v -> {
            if(!formulario.validar()){
                Toast.makeText(view.getContext(), R.string.aviso_ingresa_campos, Toast.LENGTH_SHORT).show();

            } else{
                binding.btnRegistro.setEnabled(false);
                binding.btnRegistro.setText(R.string.registrandose);
                Habitante habitante = new Habitante();
                habitante.setCorreo(binding.etCorreo.getText().toString());
                habitante.setContra(binding.etContra.getText().toString());
                habitante.setNombre(binding.etNombre.getText().toString());
                exito = false;
                registrar(habitante, binding.btnRegistro);
            }



        });

    }

    public void registrar(Habitante habitante, MaterialButton view){
        habitante.registrar(new Callback<>() {
            @Override
            public void onResponse(Call<Habitante> call, Response<Habitante> response) {
                Gson gson = new Gson();
                if(!isAdded()) return;
                if(response.isSuccessful() && response.body() != null){
                    Log.d("VECINDEX", "Respuesta: " + gson.toJson(response.body()));
                    Toast.makeText(view.getContext(), R.string.aviso_registrado, Toast.LENGTH_SHORT).show();
                    NavHostFragment.findNavController(Registro.this).navigate(R.id.action_registro_a_login);
                    return;
                }else {
                    try {
                        String crudo = response.errorBody() != null ? response.errorBody().string() : "";
                        Log.d("VECINDEX", "HTTP" + response.code() + " -> " + crudo);
                        JsonObject error = JsonParser.parseString(crudo).getAsJsonObject();
                        Toast.makeText(view.getContext(), error.get("error").getAsString(), Toast.LENGTH_LONG).show();
                    }catch (Exception e){
                        Log.e("Vecindex", "No se pudo leer el error", e);
                        Toast.makeText(view.getContext(), getString(R.string.error_http, response.code()), Toast.LENGTH_LONG).show();
                    }
                }
                view.setEnabled(true);
                view.setText(R.string.registrarse);
            }

            @Override
            public void onFailure(Call<Habitante> call, Throwable t) {
                if (!isAdded()) return;
                view.setEnabled(true);
                Log.e("VECINDEX", "Error de red", t);
                Toast.makeText(requireContext(), R.string.error_conectar_reintentar, Toast.LENGTH_LONG).show();
                view.setEnabled(true);
                view.setText(R.string.registrarse);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
