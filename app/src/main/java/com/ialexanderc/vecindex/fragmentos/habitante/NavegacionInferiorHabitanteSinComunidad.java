package com.ialexanderc.vecindex.fragmentos.habitante;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.viewmodels.HabitanteViewModel;

public class NavegacionInferiorHabitanteSinComunidad extends Fragment {
    private View[] items;


    public NavegacionInferiorHabitanteSinComunidad() {

    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_navegacion_inferior_habitante_sin_comunidad, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        HabitanteViewModel vm = new ViewModelProvider(requireActivity()).get(HabitanteViewModel.class);
        View home = view.findViewById(R.id.nav_home);
        View ayuda = view.findViewById(R.id.nav_ayuda);

        home.setOnClickListener(v -> vm.setPagina(0));
        ayuda.setOnClickListener(v -> vm.setPagina(1));

        vm.getPagina().observe(getViewLifecycleOwner(), p -> {
            home.setSelected(p == 0);
            ayuda.setSelected(p == 1);
        });

        LinearLayout unirse = view.findViewById(R.id.nav_agregar);
        unirse.setOnClickListener(v -> {
            Unirse fragmentUnirse = new Unirse();
            fragmentUnirse.show(getParentFragmentManager(), "FragmentoUnirse");
        });
    }

    private void marcar(View activo) {
        for (View v : items) v.setSelected(v == activo);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        items = null;
    }
}