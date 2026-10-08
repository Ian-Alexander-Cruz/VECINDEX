package com.ialexanderc.vecindex.fragmentos.general;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.ialexanderc.vecindex.R;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;

public class Registro extends Fragment {
    private static final String REGEX_NOMBRE = "^[a-zA-ZáéíóúÁÉÍÓÚñÑüÜ ]{1,30}$";
    private static final String REGEX_EMAIL = "^[\\w.+-]{1,60}@[a-zA-Z0-9-]+(\\.[a-zA-Z0-9-]+)*\\.[a-zA-Z]{2,}$";
    private static final String REGEX_CONTRA = "^(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9\\s])\\S{6,}$";
    private static final int COLOR_BOTON = Color.parseColor("#201C4E");

    private final Set<EditText> tocados = new HashSet<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_registro, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        tocados.clear();
        MaterialButton btnRegistro = view.findViewById(R.id.btn_registro);

        HashMap<TextView, EditText> campos = new LinkedHashMap<>();
        TextView txtNombre = view.findViewById(R.id.txt_err_nombre);
        TextView txtCorreo = view.findViewById(R.id.txt_err_correo);
        TextView txtContra = view.findViewById(R.id.txt_err_contra);
        TextView txtContraR = view.findViewById(R.id.txt_err_contra_r);

        EditText etNombre = view.findViewById(R.id.et_nombre);
        EditText etCorreo = view.findViewById(R.id.et_correo);
        EditText etContra = view.findViewById(R.id.et_contra);
        EditText etContraR = view.findViewById(R.id.et_contra_r);

        campos.put(txtNombre, etNombre);
        campos.put(txtCorreo, etCorreo);
        campos.put(txtContra, etContra);
        campos.put(txtContraR, etContraR);

        Map<EditText, Predicate<String>> validaciones = new HashMap<>();
        validaciones.put(etNombre, s -> s.matches(REGEX_NOMBRE));
        validaciones.put(etCorreo, s -> s.matches(REGEX_EMAIL));
        validaciones.put(etContra, s -> s.matches(REGEX_CONTRA));
        validaciones.put(etContraR, s -> !s.isEmpty() && s.equals(etContra.getText().toString()));

        actualizarCampo(campos, validaciones);

        btnRegistro.setOnClickListener(v ->{
            tocados.addAll(campos.values());
            if (!refrescar(campos, validaciones)){
                Toast.makeText(requireContext(), "Ingresa los campos correctamente", Toast.LENGTH_SHORT).show();
                return;
            }
            //Logica para cambiar de activity orita la hago
        });
    }

    private void aplicarEstilo(EditText campo, boolean esValido) {
        int color = ContextCompat.getColor(requireContext(), esValido ? R.color.terciario : R.color.rosa);
        campo.setBackgroundResource(esValido ? R.drawable.circulo : R.drawable.circulo_error);
        campo.setTextColor(color);
        campo.setHintTextColor(color);
    }

    private void colorearBoton(MaterialButton botonRegistro, boolean esValido) {
        int color = esValido ? COLOR_BOTON : ContextCompat.getColor(requireContext(), R.color.rosa);
        botonRegistro.setBackgroundTintList(ColorStateList.valueOf(color));
    }


    private boolean refrescar(HashMap<TextView, EditText> campos, Map<EditText, Predicate<String>> validaciones){
        boolean todoValido = true;
        boolean hayError = false;

        for (Map.Entry<TextView, EditText> entrada : campos.entrySet()){
            EditText campo = entrada.getValue();
            boolean valido = Objects.requireNonNull(validaciones.get(campo)).test(campo.getText().toString());
            boolean mostrarError = !valido && tocados.contains(campo);
            entrada.getKey().setVisibility(mostrarError ? View.VISIBLE : View.INVISIBLE);
            aplicarEstilo(campo, !mostrarError);
            todoValido &= valido;
            hayError |= mostrarError;
        }
        colorearBoton(requireView().findViewById(R.id.btn_registro), !hayError);
        return todoValido;
    }

    public void actualizarCampo(HashMap<TextView, EditText> campos, Map<EditText, Predicate<String>> validaciones){
        for (EditText campo : campos.values()){
            campo.addTextChangedListener(new TextWatcher() {

                @Override
                public void afterTextChanged(Editable s) {

                }

                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {

                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    tocados.add(campo);
                    refrescar(campos, validaciones);
                }
            });
        }
    }
}
