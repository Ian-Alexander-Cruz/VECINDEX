package com.ialexanderc.vecindex.fragmentos.representante;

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
import com.ialexanderc.vecindex.fragmentos.habitante.CrearPeticionPregunta;
import com.ialexanderc.vecindex.viewmodels.RepresentanteViewModel;


public class NavegacionInferiorRepresentanteConComunidades extends Fragment {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_navegacion_inferior_representante_con_comunidades, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        RepresentanteViewModel vm = new ViewModelProvider(requireActivity()).get(RepresentanteViewModel.class);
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

        LinearLayout crear = view.findViewById(R.id.nav_agregar);

        crear.setOnClickListener(v ->{
            CrearPeticionPregunta cpp = new CrearPeticionPregunta();
            cpp.show(getParentFragmentManager(), "CrearPeticionPregunta");
        });
    }
}