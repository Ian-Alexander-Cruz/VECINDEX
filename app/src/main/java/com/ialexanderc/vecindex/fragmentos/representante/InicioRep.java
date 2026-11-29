package com.ialexanderc.vecindex.fragmentos.representante;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.modelo.utilidades.Peticiones.PeticionesVista;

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
    private void mostrarLista() {
        PeticionesVista.mostrar(requireView(), PeticionesVista.ejemplos(),
                peticion -> Toast.makeText(requireContext(), peticion.getTitulo(), Toast.LENGTH_SHORT).show());
    }
}