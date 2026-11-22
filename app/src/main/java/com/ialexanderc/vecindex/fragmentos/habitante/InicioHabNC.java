package com.ialexanderc.vecindex.fragmentos.habitante;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.ialexanderc.vecindex.R;

/**
 * INSTRUCCIONES (miércoles 18) — INICIO DEL HABITANTE SIN COMUNIDAD
 * ==================================================================
 * Pantalla que ve el habitante cuando todavía no pertenece a ninguna
 * comunidad. Antes solo mostraba un texto; ahora también tiene el botón
 * "Unirse a una comunidad".
 *
 * Ya resuelto:
 *   - El botón abre el diálogo Unirse (que a su vez abre BuscarComunidad).
 *
 * Lo que falta:
 *   - Nada más en esta pantalla. Cuando el habitante se una, la Activity
 *     cambiará conComunidad a true y esta pantalla desaparecerá sola.
 * ==================================================================
 */
public class InicioHabNC extends Fragment {

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_inicio_hab_n_c, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        /*
         * PASO 1 — Abrir el diálogo para unirse (YA RESUELTO).
         *
         * Se usa getParentFragmentManager() porque este fragmento vive
         * dentro del ViewPager2 de HabitanteActivity.
         */
        view.findViewById(R.id.btn_unirse_comunidad).setOnClickListener(v ->
                new Unirse().show(getParentFragmentManager(), "Unirse"));

        /*
         * PASO 2 — Qué pasa después de unirse.
         *
         * Todo el cambio de pantalla ya está en HabitanteActivity: cuando
         * HabitanteViewModel.setConComunidad(true) se ejecute, la Activity
         * cambia las páginas a InicioHab, Chat, Mapa y Eventos.
         *
         * TODO: ese setConComunidad(true) lo dispara el flujo de solicitud
         * de ingreso (mañana). Hoy solo se prueba abriendo el diálogo.
         */
    }
}
