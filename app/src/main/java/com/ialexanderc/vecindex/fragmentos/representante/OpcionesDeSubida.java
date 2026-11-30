package com.ialexanderc.vecindex.fragmentos.representante;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.google.android.material.button.MaterialButton;
import com.ialexanderc.vecindex.R;


public class OpcionesDeSubida extends DialogFragment {

    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            getDialog().getWindow().setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_opciones_de_subida, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        MaterialButton btnEvento = view.findViewById(R.id.btn_evento);

        MaterialButton btnInfo = view.findViewById(R.id.btn_info);

        Button btnCerrar = view.findViewById(R.id.btn_cerrar_dialog);

        btnEvento.setOnClickListener(v -> {
            dismiss();
            CrearEvento crearEvento = new CrearEvento();
            crearEvento.show(getParentFragmentManager(), "CrearEvento");
        });

        btnInfo.setOnClickListener(v -> {
            dismiss();
            AgregarInformacion agregarInfo = new AgregarInformacion();
            agregarInfo.show(getParentFragmentManager(), "Agregar informacion");
        });
        view.findViewById(R.id.btn_encuesta).setOnClickListener(v -> {
            dismiss();
            new CrearEncuesta().show(getParentFragmentManager(), "CrearEncuesta");
        });
        btnCerrar.setOnClickListener(v -> dismiss());
    }
}