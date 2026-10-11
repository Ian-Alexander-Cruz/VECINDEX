package com.ialexanderc.vecindex.fragmentos.habitante;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.ialexanderc.vecindex.R;


public class CrearPeticionPregunta extends DialogFragment {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_crear_peticion_pregunta, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        view.findViewById(R.id.btn_peticion_sin_mapa).setOnClickListener(v ->{
            CrearPeticionSinMapa cpsm = new CrearPeticionSinMapa();
            cpsm.show(getParentFragmentManager(), "CrearPeticionSinMapa");
            dismiss();
        });

        view.findViewById(R.id.btn_peticion_con_mapa).setOnClickListener(v ->{
            CrearPeticionConMapa cpcm = new CrearPeticionConMapa();
            cpcm.show(getParentFragmentManager(), "CrearPeticionConMapa");
            dismiss();
        });

        view.findViewById(R.id.btn_cerrar_dialog).setOnClickListener(v -> dismiss());
    }
}