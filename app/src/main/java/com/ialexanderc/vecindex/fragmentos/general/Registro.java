package com.ialexanderc.vecindex.fragmentos.general;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.modelo.habitante.Habitante;
import com.ialexanderc.vecindex.modelo.utilidades.Formulario;

import org.json.JSONObject;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;

public class Registro extends Fragment {
    private static final String REGEX_NOMBRE = "^[a-zA-ZáéíóúÁÉÍÓÚñÑüÜ ]{1,30}$";
    private static final String REGEX_EMAIL = "^[\\w.+-]{1,60}@[a-zA-Z0-9-]+(\\.[a-zA-Z0-9-]+)*\\.[a-zA-Z]{2,}$";
    private static final String REGEX_CONTRA = "^(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9\\s])\\S{6,}$";
    private Formulario formulario;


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
        MaterialButton btnRegistro = view.findViewById(R.id.btn_registro);

        formulario = new Formulario(btnRegistro, Color.parseColor("#201C4E"))
                .agregar(etNombre, view.findViewById(R.id.txt_err_nombre),
                        s -> s.trim().matches(REGEX_NOMBRE))
                .agregar(etCorreo, view.findViewById(R.id.txt_err_correo),
                        s -> s.trim().matches(REGEX_EMAIL))
                .agregar(etContra, view.findViewById(R.id.txt_err_contra),
                        s -> s.matches(REGEX_CONTRA))
                .agregar(view.findViewById(R.id.et_contra_r), view.findViewById(R.id.txt_err_contra_r),
                        s -> s.equals(etContra.getText().toString()));

        btnRegistro.setOnClickListener(v -> {
            if (!formulario.validar()){
                Toast.makeText(requireContext(), "Ingresa los campos correctamente", Toast.LENGTH_SHORT).show();
                return;
            }
            Habitante habitante = new Habitante(etCorreo.getText().toString(), etNombre.getText().toString(), etContra.getText().toString());
            habitante.registrar(habitante, view);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        formulario = null;
    }
}
