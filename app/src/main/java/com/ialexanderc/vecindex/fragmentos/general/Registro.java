package com.ialexanderc.vecindex.fragmentos.general;

import static com.ialexanderc.vecindex.modelo.utilidades.XMLUtilities.irAActivityDerecha;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.ialexanderc.vecindex.activities.HabitanteActivity;
import com.google.android.material.button.MaterialButton;
import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.modelo.utilidades.Formulario;

public class Registro extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_registro, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        MaterialButton btnRegistro = view.findViewById(R.id.btn_registro);
        btnRegistro.setOnClickListener(v -> {
            irAActivityDerecha(requireActivity(), HabitanteActivity.class, true);
        });
    }

}
