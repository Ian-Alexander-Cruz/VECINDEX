package com.ialexanderc.vecindex.activities;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.fragmentos.habitante.NavegacionInferiorHabitanteConComunidad;
import com.ialexanderc.vecindex.fragmentos.habitante.NavegacionInferiorHabitanteSinComunidad;
import com.ialexanderc.vecindex.viewmodels.HabitanteViewModel;

public class HabitanteActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_habitante);

        HabitanteViewModel vm = new ViewModelProvider(this).get(HabitanteViewModel.class);
        vm.getConComunidad().observe(this, con -> {
            Class<? extends Fragment> destino = con
                    ? NavegacionInferiorHabitanteConComunidad.class
                    : NavegacionInferiorHabitanteSinComunidad.class;

            Fragment actual = getSupportFragmentManager().findFragmentById(R.id.navegacion_inferior);
            if (actual != null && actual.getClass() == destino) return;

            getSupportFragmentManager().beginTransaction()
                    .setReorderingAllowed(true)
                    .replace(R.id.navegacion_inferior, destino, null)
                    .commit();
        });
    }
}