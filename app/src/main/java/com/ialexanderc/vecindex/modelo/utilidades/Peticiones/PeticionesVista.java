package com.ialexanderc.vecindex.modelo.utilidades.Peticiones;

import android.view.View;

import androidx.recyclerview.widget.RecyclerView;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.modelo.general.Peticion;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class PeticionesVista {
    private PeticionesVista() { }

    public static void mostrar(View vista, List<Peticion> peticiones, Consumer<Peticion> alPulsar) {
        RecyclerView recycler = vista.findViewById(R.id.recycler);
        recycler.setAdapter(new PeticionesAdapter(peticiones, alPulsar));
        
    }

    public static List<Peticion> ejemplos() {
        List<Peticion> peticiones = new ArrayList<>();
        peticiones.add(new Peticion(
                1, 1, 1, 1, 1,
                "Bache en la entrada",
                "El pavimento está muy dañado frente al número 12",
                "Av. Central 123",
                "Frente al portón principal",
                0, 0, "28/11/2026", new ArrayList<>()
        ));
        peticiones.add(new Peticion(
                2, 1, 2, 6, 2,
                "Falta de alumbrado",
                "La luminaria de la esquina no enciende",
                "Calle Sur 5",
                "Esquina con Av. Central",
                0, 0, "28/11/2026", new ArrayList<>()
        ));
        return peticiones;
    }

}

