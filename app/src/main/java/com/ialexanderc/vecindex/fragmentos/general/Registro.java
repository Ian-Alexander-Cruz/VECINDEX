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
import com.ialexanderc.vecindex.modelo.habitante.Habitante;
import com.ialexanderc.vecindex.modelo.utilidades.Formulario;
import com.ialexanderc.vecindex.modelo.utilidades.Validador;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Registro extends Fragment {
    boolean exito = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_registro, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        EditText etNombre = view.findViewById(R.id.et_nombre);
        EditText etCorreo = view.findViewById(R.id.et_correo);
        EditText etContra = view.findViewById(R.id.et_contra);
        EditText etContraR = view.findViewById(R.id.et_contra_r);
        TextView txtNombre = view.findViewById(R.id.txt_nombre);
        TextView txtCorreo = view.findViewById(R.id.txt_correo);
        TextView txtContra = view.findViewById(R.id.txt_err_contra);
        TextView txtContraR = view.findViewById(R.id.txt_err_contra_r);

        MaterialButton btnRegistro = view.findViewById(R.id.btn_registro);

        Formulario formulario = new Formulario(btnRegistro, Color.parseColor("#201C4E"));
        formulario.agregar(etNombre, txtNombre, Validador::validarNombre);
        formulario.agregar(etCorreo, txtCorreo, Validador::validarCorreo);
        formulario.agregar(etContra, txtContra, Validador::validarContra);
        formulario.agregar(etContraR, txtContraR, s -> s.equals(etContra.getText().toString()));


        btnRegistro.setOnClickListener(v -> {
            if(!formulario.validar()){
                Toast.makeText(view.getContext(), "Ingresa los campos correctamente", Toast.LENGTH_SHORT).show();

            } else{
                btnRegistro.setEnabled(false);
                btnRegistro.setText(R.string.registrandose);
                Habitante habitante = new Habitante();
                habitante.setCorreo(etCorreo.getText().toString());
                habitante.setContra(etContra.getText().toString());
                habitante.setNombre(etNombre.getText().toString());
                exito = false;
                registrar(habitante, btnRegistro);
            }



        });



    }

    public void registrar(Habitante habitante, MaterialButton view){
        habitante.registrar(new Callback<Habitante>() {
            @Override
            public void onResponse(Call<Habitante> call, Response<Habitante> response) {
                Gson gson = new Gson();
                if(response.isSuccessful() && response.body() != null){
                    Log.d("VECINDEX", "Respuesta: " + gson.toJson(response.body()));
                    Toast.makeText(view.getContext(), "Registrado Correctamente", Toast.LENGTH_SHORT).show();
                    NavHostFragment.findNavController(Registro.this).navigate(R.id.action_registro_a_login);
                }else {
                    try {
                        String crudo = response.errorBody() != null ? response.errorBody().string() : "";
                        Log.d("VECINDEX", "HTTP" + response.code() + " -> " + crudo);
                        JsonObject error = JsonParser.parseString(crudo).getAsJsonObject();
                        Toast.makeText(view.getContext(), error.get("error").getAsString(), Toast.LENGTH_LONG).show();
                    }catch (Exception e){
                        Log.e("Vecindex", "No se pudo leer el error", e);
                        Toast.makeText(view.getContext(), "Error HTTP " + response.code(), Toast.LENGTH_LONG).show();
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
                Toast.makeText(requireContext(), "No se pudo conectar, intenta de nuevo", Toast.LENGTH_LONG).show();
                view.setEnabled(true);
                view.setText(R.string.registrarse);
            }
        });
    }


}
