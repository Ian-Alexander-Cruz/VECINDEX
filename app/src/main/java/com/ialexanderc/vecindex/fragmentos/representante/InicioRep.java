package com.ialexanderc.vecindex.fragmentos.representante;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.chip.ChipGroup;
import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.modelo.general.Publicacion;
import com.ialexanderc.vecindex.modelo.utilidades.inicioHab.InicioAdapter;
import com.ialexanderc.vecindex.modelo.utilidades.inicioHab.ItemsInicioHab;
import com.ialexanderc.vecindex.viewmodels.RepresentanteViewModel;

import java.util.ArrayList;

public class InicioRep extends Fragment {

    public InicioRep() { super(R.layout.fragment_inicio_rep); }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        view.findViewById(R.id.btn_solicitudes).setOnClickListener(v -> mostrarSolicitudes());

        RepresentanteViewModel vm = new ViewModelProvider(requireActivity()).get(RepresentanteViewModel.class);

        ChipGroup chips = view.findViewById(R.id.chips);
        RecyclerView recycler = view.findViewById(R.id.recycler);

        if (vm.getItems().getValue() == null) {
            ArrayList<ItemsInicioHab> items = new ArrayList<>();

            items.add(new Publicacion(1, "Se arreglo el alumbrado", "Ya quedaron las lamparas de la entrada norte", null, "05/03/2026"));
            items.add(new Publicacion(1, "Poda de arboles", "Se podaron los arboles del area comun", null, "12/03/2026"));
            items.add(new Publicacion(1, "Cambio del porton", "El porton principal ya cierra bien", null, "20/03/2026"));
            items.add(new Publicacion(1, "Fumigacion", "Se fumigaron los pasillos y la azotea", null, "28/03/2026"));

            vm.setItems(items);
        }

        vm.getItems().observe(getViewLifecycleOwner(), lista -> mostrar(recycler, lista, chips.getCheckedChipId()));
        chips.setOnCheckedStateChangeListener((grupo, ids) -> mostrar(recycler, vm.getItems().getValue(), chips.getCheckedChipId()));
    }

    private void mostrar(RecyclerView recycler, ArrayList<ItemsInicioHab> lista, int chip) {
        if (lista == null) return;

        ArrayList<ItemsInicioHab> filtrados = new ArrayList<>();
        lista.forEach(item -> {
            if (chip == R.id.chip_todo) filtrados.add(item);
            else if (chip == R.id.chip_publicaciones && item.getTipoItem() == ItemsInicioHab.PUBLICACIONES) filtrados.add(item);
            else if (chip == R.id.chip_encuestas && item.getTipoItem() == ItemsInicioHab.ENCUESTAS) filtrados.add(item);
            else if (chip == R.id.chip_peticiones && item.getTipoItem() == ItemsInicioHab.PETICIONES) filtrados.add(item);
        });

        recycler.setAdapter(new InicioAdapter(filtrados, item -> {
            Toast.makeText(recycler.getContext(), item.getTitulo(), Toast.LENGTH_SHORT).show();
        }));
    }

    private void mostrarSolicitudes() {
        BottomSheetDialog hoja = new BottomSheetDialog(requireContext());
        hoja.setContentView(R.layout.fragment_solicitudes_entrada);
        hoja.show();
    }
}