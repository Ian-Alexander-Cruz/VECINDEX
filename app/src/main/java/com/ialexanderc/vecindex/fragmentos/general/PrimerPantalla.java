package com.ialexanderc.vecindex.fragmentos.general;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.ialexanderc.vecindex.R;

public class PrimerPantalla extends Fragment {

    public PrimerPantalla() {

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_primer_pantalla, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        NavController nav = NavHostFragment.findNavController(this);
        view.findViewById(R.id.btn_registro).setOnClickListener(v -> nav.navigate(R.id.action_primer_a_registro));
        view.findViewById(R.id.btn_inicio_sesion).setOnClickListener(v -> nav.navigate(R.id.action_primer_a_login));
    }
}