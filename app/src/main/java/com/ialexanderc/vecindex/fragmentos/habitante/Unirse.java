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
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.viewmodels.HabitanteViewModel;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link Unirse#newInstance} factory method to
 * create an instance of this fragment.
 */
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
        HabitanteViewModel vm = new ViewModelProvider(requireActivity()).get(HabitanteViewModel.class);
        view.findViewById(R.id.btn_cerrar_dialog).setOnClickListener(v -> dismiss());

        view.findViewById(R.id.btn_unirse_codigo).setOnClickListener(v -> {
            vm.setConComunidad(true);
            dismiss();
        });

        view.findViewById(R.id.btn_buscar_comunidad).setOnClickListener(v -> {

        });

    }
}