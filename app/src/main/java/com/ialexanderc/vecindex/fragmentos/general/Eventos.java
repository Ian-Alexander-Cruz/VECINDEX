package com.ialexanderc.vecindex.fragmentos.general;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.modelo.general.Evento;
import com.ialexanderc.vecindex.modelo.utilidades.eventos.EventosAdapter;
import com.ialexanderc.vecindex.viewmodels.RepresentanteViewModel;

import java.util.ArrayList;
import java.util.List;

public class Eventos extends Fragment {
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_eventos, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        RepresentanteViewModel vm = new ViewModelProvider(this).get(RepresentanteViewModel.class);

        RecyclerView recyclerEventos = view.findViewById(R.id.recycler_eventos);
        TextView txtVacio = view.findViewById(R.id.txt_eventos_vacio);

        ArrayList<Evento> eventos = new ArrayList<>();

        eventos.add(new Evento(1,1, "Junta Vecinal", "Se revisa el presupuesto del edificio", "05/03/2026 18:00"));
        eventos.add(new Evento(1,2, "Jornada de limpieza", "Nos vemos en el estacionamiento", "12/03/2026 09:00"));
        eventos.add(new Evento(1,1, "Entrega de donativos", "Entrega de los donativos para pagar a la delegacion", "20/03/2026 11:30"));
        eventos.add(new Evento(1,3, "Repintado de la unidad", "Pintura de fachadas, trae ropa que se pueda manchar", "28/03/2026 08:00"));

        vm.setEventos(eventos);

        vm.getEventos().observe(getActivity(), eventos1->{
            EventosAdapter adaptador = new EventosAdapter(eventos1, evento -> {
                Toast.makeText(view.getContext(), evento.getTitulo(), Toast.LENGTH_SHORT).show();
            });
            recyclerEventos.setAdapter(adaptador);
            if (eventos1.isEmpty()){
                recyclerEventos.setVisibility(view.GONE);
                txtVacio.setVisibility(view.VISIBLE);
            }
        });



    }

}