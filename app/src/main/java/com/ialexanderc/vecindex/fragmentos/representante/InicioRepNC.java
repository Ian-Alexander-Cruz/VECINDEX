package com.ialexanderc.vecindex.fragmentos.representante;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.ialexanderc.vecindex.R;

/**
 * INSTRUCCIONES (miércoles 18) — INICIO DEL REPRESENTANTE SIN COMUNIDAD
 * ==================================================================
 * Pantalla que ve el representante cuando todavía no tiene comunidad.
 * Antes solo mostraba un texto; ahora tiene el botón "Crear comunidad".
 *
 * Ya resuelto:
 *   - El botón abre el diálogo CrearComunidad.
 *
 * Lo que falta:
 *   - La lógica de guardar (está en CrearComunidad, PASO 5).
 * ==================================================================
 */
public class InicioRepNC extends Fragment {

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_inicio_rep_n_c, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        /*
         * PASO 1 — Abrir el formulario de alta (YA RESUELTO).
         *
         * Se usa getParentFragmentManager() porque este fragmento vive
         * dentro del ViewPager2 de RepresentanteActivity.
         */
        view.findViewById(R.id.btn_crear_comunidad).setOnClickListener(v ->
                new CrearComunidad().show(getParentFragmentManager(), "CrearComunidad"));

        /*
         * PASO 2 — Qué pasa después de crear la comunidad.
         *
         * Todo el cambio de pantalla ya está en RepresentanteActivity:
         * cuando RepresentanteViewModel.setConComunidad(true) se ejecute,
         * la Activity cambia las páginas a InicioRep, Chat, Mapa y Eventos.
         *
         * TODO: CrearComunidad debe llamar a ese setConComunidad(true)
         * cuando el API confirme la creación (ver CrearComunidad PASO 5).
         */
    }
}
