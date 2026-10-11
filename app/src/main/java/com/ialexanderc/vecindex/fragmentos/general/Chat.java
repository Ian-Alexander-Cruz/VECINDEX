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

public class Chat extends Fragment {

    public Chat() {
        super(R.layout.fragment_chat);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ((TextView) view.findViewById(R.id.txt_chat_nombre)).setText("Chat de la comunidad");
        ((TextView) view.findViewById(R.id.txt_chat_estado)).setText("128 integrantes");

        view.findViewById(R.id.btn_chat_volver).setOnClickListener(v ->
                new ViewModelProvider(requireActivity()).get(HabitanteViewModel.class).setPagina(0));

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