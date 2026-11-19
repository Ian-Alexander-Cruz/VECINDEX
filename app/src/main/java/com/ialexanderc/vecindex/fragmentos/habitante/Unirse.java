package com.ialexanderc.vecindex.fragmentos.habitante;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.fragmentos.general.BuscarComunidad;

/**
 * INSTRUCCIONES (miércoles 18) — UNIRSE A UNA COMUNIDAD
 * ==================================================================
 * Diálogo que ve el habitante cuando todavía no tiene comunidad.
 * Tiene dos botones: "Unirse con código" y "Buscar comunidad".
 *
 * Lo que YA está resuelto en este archivo:
 *   - El diálogo se abre con fondo transparente (onStart).
 *   - "Cerrar" cierra el diálogo.
 *   - "Buscar comunidad" abre BuscarComunidad y cierra este diálogo.
 *
 * Lo que falta y hay que resolver con los PASOS de abajo:
 *   - El botón "Unirse con código" no tiene backend ni campo en la base
 *     de datos. NO se borra todavía (decisión pendiente del equipo).
 * ==================================================================
 */
public class Unirse extends DialogFragment {

    /*
     * PASO 1 — Botón "Unirse con código" (PENDIENTE, no implementar hoy).
     *
     * El equipo todavía no decide si este botón se queda o se elimina.
     * Mientras no exista un código de comunidad en la base de datos
     * (docs/db.md: la tabla mcomunidad no tiene columna de código),
     * este botón NO debe cambiar conComunidad a true: eso es lo que
     * hacía antes y era falso.
     *
     * TODO: cuando se decida, hay dos caminos:
     *   a) Se elimina btn_unirse_codigo de fragment_unirse.xml y se
     *      reacomoda btn_buscar_comunidad.
     *   b) El backend agrega un código a mcomunidad y aquí se pide el
     *      código con un AlertDialog + EditText y se canjea por una
     *      solicitud de ingreso.
     * Hasta entonces, deja el listener vacío o solo un mensaje.
     */
    private void configurarBotonCodigo(View vista) {
        // TODO: implementar cuando se decida el camino a) o b) del PASO 1.
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_unirse, container, false);
    }

    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            getDialog().getWindow().setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Cerrar: ya está resuelto.
        view.findViewById(R.id.btn_cerrar_dialog).setOnClickListener(v -> dismiss());

        // Botón de código: queda pendiente (ver PASO 1).
        configurarBotonCodigo(view);

        /*
         * PASO 2 — Botón "Buscar comunidad".
         *
         * Ya está resuelto: abre el diálogo BuscarComunidad y cierra este.
         * BuscarComunidad es quien consulta el API y muestra la lista.
         */
        view.findViewById(R.id.btn_buscar_comunidad).setOnClickListener(v -> {
            new BuscarComunidad().show(getParentFragmentManager(), "BuscarComunidad");
            dismiss();
        });

        /*
         * PASO 3 — Qué hacer cuando el habitante ya tiene comunidad.
         *
         * Este diálogo solo debería abrirse cuando conComunidad es false.
         * Cuando termines HabitanteActivity.cargarComunidad(), ese valor
         * sale del perfil real del servidor, así que aquí no hay que
         * hacer nada extra.
         *
         * TODO: si al abrir este diálogo el usuario YA tiene comunidad,
         * ciérralo con dismiss() para no mostrar un flujo inválido.
         */
    }
}
