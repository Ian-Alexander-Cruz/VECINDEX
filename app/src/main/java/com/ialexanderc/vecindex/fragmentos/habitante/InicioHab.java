package com.ialexanderc.vecindex.fragmentos.habitante;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.modelo.utilidades.Peticiones.PeticionesVista;

public class InicioHab extends Fragment {

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_inicio_hab, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        view.findViewById(R.id.chip_peticiones).setOnClickListener(v -> mostrarLista());
    }

    private void mostrarLista() {
        PeticionesVista.mostrar(requireView(), PeticionesVista.ejemplos(),
                peticion -> Toast.makeText(requireContext(), peticion.getTitulo(), Toast.LENGTH_SHORT).show());
    }

}