package com.ialexanderc.vecindex.fragmentos.habitante;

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


public class NavegacionInferiorHabitanteConComunidad extends Fragment {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_navegacion_inferior_habitante_con_comunidad, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        HabitanteViewModel vm = new ViewModelProvider(requireActivity()).get(HabitanteViewModel.class);

        int[] ids = {R.id.nav_home, R.id.nav_chat, R.id.nav_map, R.id.nav_evento};
        View[] items = new View[ids.length];
        for (int i = 0; i < ids.length; i++) {
            int posicion = i;
            items[i] = view.findViewById(ids[i]);
            items[i].setOnClickListener(v -> vm.setPagina(posicion));
        }


        vm.getPagina().observe(getViewLifecycleOwner(), p -> {
            for (int i = 0; i < items.length; i++) items[i].setSelected(i == p);
        });

        // el boton de mapa solo abre el mapa, sin modo de seleccion
        items[2].setOnClickListener(v -> {
            vm.setSeleccionarPunto(false);
            vm.setPagina(2);
        });

        LinearLayout crear = view.findViewById(R.id.nav_crear_peticion);

        // el boton de crear peticion abre el mapa en modo de seleccion
        crear.setOnClickListener(v -> {
            vm.setSeleccionarPunto(true);
            vm.setPagina(2);
        });
    }
}