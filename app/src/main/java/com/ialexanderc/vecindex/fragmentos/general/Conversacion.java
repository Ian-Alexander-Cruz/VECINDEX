package com.ialexanderc.vecindex.fragmentos.general;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.modelo.general.MensajeEnviado;
import com.ialexanderc.vecindex.modelo.general.MensajeRecibido;
import com.ialexanderc.vecindex.modelo.general.SeparadorFecha;
import com.ialexanderc.vecindex.modelo.utilidades.ItemsAdapter;
import com.ialexanderc.vecindex.viewmodels.HabitanteViewModel;

import java.util.Arrays;

public class Conversacion extends Fragment {

    public Conversacion() { super(R.layout.fragment_chat); }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Bundle datos = getArguments();
        boolean general = datos == null;
        ((TextView) view.findViewById(R.id.txt_chat_nombre)).setText(
                general ? "Chat de la comunidad" : datos.getString("titulo"));
        ((TextView) view.findViewById(R.id.txt_chat_estado)).setText(
                general ? "128 integrantes" : datos.getString("detalle"));

        view.findViewById(R.id.btn_chat_volver).setOnClickListener(v -> {
            if (general) {
                new ViewModelProvider(requireActivity()).get(HabitanteViewModel.class).setPagina(0);
            } else {
                requireActivity().getOnBackPressedDispatcher().onBackPressed();
            }
        });

        //simulacion de datos
        ((RecyclerView) view.findViewById(R.id.recycler_chat)).setAdapter(new ItemsAdapter(Arrays.asList(
                new SeparadorFecha("Hoy"),
                new MensajeRecibido("Marta López", "Buenas tardes, ¿alguien sabe a qué hora llega el camión del agua?", "12:30"),
                new MensajeRecibido("Carlos Ruiz", "Dijeron que después de las 2", "12:32"),
                new MensajeEnviado("Gracias, yo aviso en mi cuadra", "12:33"),
                new MensajeRecibido("Representante", "Recuerden la junta de este sábado a las 10:00 en el parque", "12:40"),
                new MensajeEnviado("Ahí estaré", "12:41"),
                new MensajeRecibido("Juanito", "Pero no tarden eh", "12:42")
        )));
    }
}