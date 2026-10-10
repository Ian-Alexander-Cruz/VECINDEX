package com.ialexanderc.vecindex.fragmentos.habitante;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.ialexanderc.vecindex.R;

public class NavegacionInferiorHabitanteSinComunidad extends Fragment {



    public NavegacionInferiorHabitanteSinComunidad() {
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_navegacion_inferior_habitante_sin_comunidad, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        LinearLayout unirse = view.findViewById(R.id.nav_agregar);

        unirse.setOnClickListener(v -> {
            Unirse fragmentUnirse = new Unirse();
            fragmentUnirse.show(getParentFragmentManager(), "FragmentUnirse");
        });
    }
}