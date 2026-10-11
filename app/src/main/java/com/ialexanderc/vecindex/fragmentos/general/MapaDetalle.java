package com.ialexanderc.vecindex.fragmentos.general;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.viewmodels.MapaViewModel;

public class MapaDetalle extends Fragment {

    public MapaDetalle() { super(R.layout.fragment_mapa_detalle); }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        MapaViewModel vm = new ViewModelProvider(requireParentFragment()).get(MapaViewModel.class);

        vm.getSeleccionada().observe(getViewLifecycleOwner(), p -> {
            if (p == null) {
                view.setVisibility(View.GONE);
                return;
            }
            ((TextView) view.findViewById(R.id.txt_map_tipo)).setText(p.getTipo().toUpperCase());
            ((TextView) view.findViewById(R.id.txt_map_estatus)).setText(p.getEstatus());
            ((TextView) view.findViewById(R.id.txt_map_titulo)).setText(p.getTitulo());
            ((TextView) view.findViewById(R.id.txt_map_apoyos)).setText(p.getApoyos() + " apoyos");
            view.setVisibility(View.VISIBLE);
        });
    }
}