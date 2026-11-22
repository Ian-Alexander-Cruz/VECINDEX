package com.ialexanderc.vecindex.fragmentos.habitante;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.activities.HabitanteActivity;
import com.ialexanderc.vecindex.activities.RepresentanteActivity;
import com.ialexanderc.vecindex.fragmentos.general.BuscarComunidad;
import com.ialexanderc.vecindex.viewmodels.HabitanteViewModel;
import com.ialexanderc.vecindex.viewmodels.RepresentanteViewModel;

public class Unirse extends DialogFragment {

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_unirse, container, false);
    }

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

        view.findViewById(R.id.btn_cerrar_dialog).setOnClickListener(v -> dismiss());

        view.findViewById(R.id.btn_unirse_codigo).setOnClickListener(v -> {
            if (requireActivity() instanceof RepresentanteActivity) {
                RepresentanteViewModel vm = new ViewModelProvider(requireActivity()).get(RepresentanteViewModel.class);
                vm.setConComunidad(true);
            } else if (requireActivity() instanceof HabitanteActivity) {
                HabitanteViewModel vm = new ViewModelProvider(requireActivity()).get(HabitanteViewModel.class);
                vm.setConComunidad(true);
            }
            dismiss();
        });

        view.findViewById(R.id.btn_buscar_comunidad).setOnClickListener(v -> {
            if (requireActivity() instanceof RepresentanteActivity) {
                BuscarComunidad fragmentBuscar = new BuscarComunidad();
                fragmentBuscar.show(getParentFragmentManager(), "BuscarComunidad");
            } else if (requireActivity() instanceof HabitanteActivity) {
                BuscarComunidad fragmentBuscar = new BuscarComunidad();
                fragmentBuscar.show(getParentFragmentManager(), "BuscarComunidad");
            }
            dismiss();
        });
    }
}