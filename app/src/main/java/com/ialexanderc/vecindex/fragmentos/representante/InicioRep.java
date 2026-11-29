package com.ialexanderc.vecindex.fragmentos.representante;

import android.os.Bundle;
import android.view.View;
import android.widget.AbsListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.modelo.general.Peticion;
import com.ialexanderc.vecindex.modelo.utilidades.Peticiones.PeticionesAdapter;

import java.util.ArrayList;

public class InicioRep extends Fragment {

    public InicioRep() { super(R.layout.fragment_inicio_rep); }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        view.findViewById(R.id.btn_solicitudes).setOnClickListener(v -> mostrarSolicitudes());

        view.findViewById(R.id.chip_peticiones).setOnClickListener(v -> mostrarLista());
    }

    private void mostrarSolicitudes() {
        BottomSheetDialog hoja = new BottomSheetDialog(requireContext());
        hoja.setContentView(R.layout.fragment_solicitudes_entrada);
        hoja.show();
    }
    private void mostrarLista(){
        RecyclerView recyclerView = requireView().findViewById(R.id.recycler);

        ArrayList<Peticion> peticiones = new ArrayList<>();
        peticiones.add(new Peticion(1, 1, 1, 1, 1, "Bache en la entrada", "El pavimento está muy dañado frente al número 12", "Av. Central 123", "Frente al portón principal", 0, 0, "28/11/2026", new ArrayList<>()));
        peticiones.add(new Peticion(2, 1, 2, 6, 2, "Falta de alumbrado", "La luminaria de la esquina no enciende", "Calle Sur 5", "Esquina con Av. Central", 0, 0, "28/11/2026", new ArrayList<>()));
        PeticionesAdapter adaptador = new PeticionesAdapter(peticiones, peticion -> Toast.makeText(requireContext(), peticion.getTitulo(), Toast.LENGTH_SHORT).show());
        recyclerView.setAdapter(adaptador);
    }
}