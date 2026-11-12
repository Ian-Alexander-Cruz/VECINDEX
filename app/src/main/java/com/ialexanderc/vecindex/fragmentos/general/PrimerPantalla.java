package com.ialexanderc.vecindex.fragmentos.general;

import static com.ialexanderc.vecindex.modelo.utilidades.XMLUtilities.irAActivityDerecha;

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
import com.ialexanderc.vecindex.activities.HabitanteActivity;
import com.ialexanderc.vecindex.activities.RepresentanteActivity;
import com.ialexanderc.vecindex.modelo.general.Usuario;
import com.ialexanderc.vecindex.modelo.habitante.Habitante;
import com.ialexanderc.vecindex.modelo.utilidades.Sesion;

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

        // Si habia una sesion vigente guardada, se entra directo a la app.
        if (Sesion.restaurar()) {
            Usuario usuario = Sesion.getUsuario();
            Class<?> destino = usuario instanceof Habitante
                    ? HabitanteActivity.class
                    : RepresentanteActivity.class;
            irAActivityDerecha(requireActivity(), destino, true);
            return;
        }

        NavController nav = NavHostFragment.findNavController(this);
        view.findViewById(R.id.btn_registro).setOnClickListener(v -> nav.navigate(R.id.action_primer_a_registro));
        view.findViewById(R.id.btn_inicio_sesion).setOnClickListener(v -> nav.navigate(R.id.action_primer_a_login));
    }
}