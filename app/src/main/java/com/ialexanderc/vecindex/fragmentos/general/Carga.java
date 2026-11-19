package com.ialexanderc.vecindex.fragmentos.general;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.ialexanderc.vecindex.R;

import java.util.Random;

public class Carga extends Fragment {
    //SIMULACION DE CARGA DE DATOS, SOLO PARA LA ENTREGA DE FRONT
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Random random = new Random();
    private ProgressBar barra;
    private TextView texto;
    private int progreso = 0;

    private final Runnable paso = new Runnable() {
        @Override public void run() {
            progreso = Math.min(100, progreso + 5 + random.nextInt(15));
            barra.setProgress(progreso);
            texto.setText(getString(R.string.cargando_datos_progreso, progreso));
            if (progreso < 100) {
                handler.postDelayed(this, 150 + random.nextInt(250));
            } else {
                handler.postDelayed(() -> NavHostFragment.findNavController(Carga.this)
                        .navigate(R.id.action_carga_a_primer), 300);
            }
        }
    };

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_carga, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        barra = view.findViewById(R.id.pb_estado_carga);
        texto = view.findViewById(R.id.txt_cargando_info);

    }

    @Override
    public void onResume() {
        super.onResume();
        handler.post(paso);
    }

    @Override
    public void onPause() {
        super.onPause();
        handler.removeCallbacksAndMessages(null);
    }

}