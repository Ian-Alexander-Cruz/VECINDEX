package com.ialexanderc.vecindex.fragmentos.general;

import static com.ialexanderc.vecindex.modelo.utilidades.XMLUtilities.irAActivityDerecha;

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

import com.ialexanderc.vecindex.activities.HabitanteActivity;
import com.google.android.material.button.MaterialButton;
import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.modelo.utilidades.Formulario;
import com.ialexanderc.vecindex.modelo.utilidades.Validador;

import java.util.function.Predicate;

public class Registro extends Fragment {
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
                irAActivityDerecha(requireActivity(), HabitanteActivity.class, true);
            }



        });



    }


}
