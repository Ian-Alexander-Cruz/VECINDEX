package com.ialexanderc.vecindex.fragmentos.general;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.modelo.general.Peticion;
import com.ialexanderc.vecindex.viewmodels.MapaViewModel;

public class MapaCabecera extends Fragment {

    public MapaCabecera() { super(R.layout.fragment_mapa_cabecera); }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        MapaViewModel vm = new ViewModelProvider(requireParentFragment()).get(MapaViewModel.class);
        TextView conteo = view.findViewById(R.id.txt_map_conteo);

        view.findViewById(R.id.btn_map_centrar).setOnClickListener(v -> vm.pedirCentrar());

        vm.getPeticiones().observe(getViewLifecycleOwner(), lista -> {
            int total = 0;
            for (Peticion p : lista) if (p.tieneUbicacion()) total++;
            conteo.setText(total + (total == 1 ? " petición" : " peticiones"));
        });

        vm.getCompatible().observe(getViewLifecycleOwner(), ok ->
                view.setVisibility(ok ? View.VISIBLE : View.GONE));
    }
}