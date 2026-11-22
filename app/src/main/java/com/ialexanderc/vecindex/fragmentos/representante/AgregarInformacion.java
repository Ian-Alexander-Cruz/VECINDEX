package com.ialexanderc.vecindex.fragmentos.representante;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.google.android.material.button.MaterialButton;
import com.ialexanderc.vecindex.R;

public class AgregarInformacion extends DialogFragment {
    private static final String ARG_EDITAR = "editar";


    public AgregarInformacion() { super(R.layout.fragment_agregar_informacion); }

    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            getDialog().getWindow().setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        boolean editar = getArguments() != null && getArguments().getBoolean(ARG_EDITAR);
        if (editar) {
            ((TextView) view.findViewById(R.id.tv_titulo_dialog)).setText(getString(R.string.editar_informacion));
            ((MaterialButton) view.findViewById(R.id.btn_publicar_informacion)).setText(getString(R.string.guardar_cambios));
            view.findViewById(R.id.btn_eliminar_informacion).setVisibility(View.VISIBLE);
        }

        view.findViewById(R.id.btn_cerrar_dialog).setOnClickListener(v -> dismiss());
    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();
    }
}