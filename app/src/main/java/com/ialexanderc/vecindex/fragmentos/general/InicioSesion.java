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

import com.google.android.material.button.MaterialButton;
import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.modelo.utilidades.Formulario;


public class InicioSesion extends Fragment {

    private static final String REGEX_EMAIL = "^[\\w.+-]{1,60}@[a-zA-Z0-9-]+(\\.[a-zA-Z0-9-]+)*\\.[a-zA-Z]{2,}$";
    private Formulario formulario;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_inicio_sesion, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        MaterialButton btnIniciarSesion = view.findViewById(R.id.btn_iniciar_sesion);

        formulario = new Formulario(btnIniciarSesion, Color.parseColor("#201C4E"))
                .agregar(view.findViewById(R.id.et_email), view.findViewById(R.id.txt_err_correo_is),
                        s -> s.matches(REGEX_EMAIL))
                .agregar(view.findViewById(R.id.et_contraseña), null,
                        s -> !s.isEmpty());
        btnIniciarSesion.setOnClickListener(v -> {
            if (!formulario.validar()) {
                Toast.makeText(requireContext(), "Ingresa los campos correctamente", Toast.LENGTH_SHORT).show();
                return;
            }
            //intent para la siguiente Activity
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        formulario = null;
    }
}