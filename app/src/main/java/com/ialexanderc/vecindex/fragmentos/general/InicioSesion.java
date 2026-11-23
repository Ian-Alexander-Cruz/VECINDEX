package com.ialexanderc.vecindex.fragmentos.general;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;


import com.google.android.material.button.MaterialButton;
import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.modelo.utilidades.Formulario;
import com.ialexanderc.vecindex.modelo.utilidades.Validador;


public class InicioSesion extends Fragment {
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_inicio_sesion, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        EditText etCorreo = view.findViewById(R.id.et_email);
        EditText etContra = view.findViewById(R.id.et_contraseña);
        TextView txtCorreo = view.findViewById(R.id.txt_err_correo_is);
        TextView txtContra = view.findViewById(R.id.txt_err_contra_is);

        MaterialButton btnIniciarSesion = view.findViewById(R.id.btn_iniciar_sesion);

        Formulario formulario = new Formulario(btnIniciarSesion, Color.parseColor("#201C4E"));
        formulario.agregar(etCorreo, txtCorreo, Validador::validarCorreo);
        formulario.agregar(etContra, txtContra, Validador::validarContra);
        btnIniciarSesion.setOnClickListener(a->{
            if (!formulario.validar()){
                Toast.makeText(view.getContext(), "Ingresa los campos correctamente", Toast.LENGTH_SHORT).show();
            }else{
                Toast.makeText(view.getContext(), "Inicio de sesion correcto", Toast.LENGTH_SHORT).show();
            }
        });

    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
    }
}