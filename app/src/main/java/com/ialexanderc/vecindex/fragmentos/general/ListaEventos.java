package com.ialexanderc.vecindex.fragmentos.general;

import android.media.metrics.Event;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.modelo.general.Evento;

import java.util.ArrayList;

public class ListaEventos extends Fragment {

    public ListaEventos() { super(R.layout.fragment_eventos); }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ArrayList<Eventos> eventos = new ArrayList<>();

    }
}