package com.ialexanderc.vecindex.fragmentos.general;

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
import com.ialexanderc.vecindex.activities.HabitanteActivity;
import com.ialexanderc.vecindex.activities.RepresentanteActivity;

import static com.ialexanderc.vecindex.modelo.utilidades.XMLUtilities.*;


public class InicioSesion extends Fragment {
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_inicio_sesion, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        EditText etCorreo = view.findViewById(R.id.et_email);
        MaterialButton btnIniciarSesion = view.findViewById(R.id.btn_iniciar_sesion);
        btnIniciarSesion.setOnClickListener(v -> {
//            if (etCorreo.getText().toString().equals("HABITANTE")) {
//                irAActivityDerecha(requireActivity(), HabitanteActivity.class, true);
//            }else if (etCorreo.getText().toString().equals("REPRESENTANTE")) {
//                irAActivityDerecha(requireActivity(), RepresentanteActivity.class, true);
//            }else {
//                Toast.makeText(this.getContext(), "Ingresa Habitante o Representante", Toast.LENGTH_SHORT).show();
//            }
            irAActivityDerecha(requireActivity(), RepresentanteActivity.class, true);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
    }
}