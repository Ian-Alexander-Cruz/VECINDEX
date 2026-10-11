package com.ialexanderc.vecindex.fragmentos.habitante;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.modelo.general.Comunidad;
import com.ialexanderc.vecindex.modelo.general.Encuesta;
import com.ialexanderc.vecindex.modelo.general.Peticion;
import com.ialexanderc.vecindex.modelo.general.Publicacion;
import com.ialexanderc.vecindex.modelo.utilidades.ItemsAdapter;


import java.util.Arrays;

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

        //simulacion de datos solo para visualizar


        ((RecyclerView) view.findViewById(R.id.recycler)).setAdapter(new ItemsAdapter(Arrays.asList(
                new Comunidad("Col. Los Pinos", "Vecinos organizados por una colonia más segura", "128 integrantes"),
                new Publicacion("Corte de agua el sábado", "Habrá mantenimiento de 9:00 a 14:00 en toda la colonia.", "09 oct 2026"),
                new Encuesta("¿Dónde instalamos las nuevas luminarias?", "Cierra el 15 oct"),
                new Peticion("Bache grande en Av. Reforma", "Bacheo", "En revisión", 14),
                new Publicacion("Jornada de limpieza", "Este domingo en el parque. Lleven guantes.", "07 oct 2026"),
                new Peticion("Falla en el alumbrado de la calle 3", "Alumbrado", "Pendiente", 9))));
        android.util.Log.e("PRUEBA", "InicioHab se ha ejecutado");

    }
}