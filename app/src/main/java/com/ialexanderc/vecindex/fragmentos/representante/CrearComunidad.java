package com.ialexanderc.vecindex.fragmentos.representante;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.viewmodels.RepresentanteViewModel;

/**
 * INSTRUCCIONES (miércoles 18) — CREAR COMUNIDAD
 * ==================================================================
 * Diálogo que ve el representante cuando todavía no tiene comunidad.
 * Es la ÚNICA clase nueva de hoy; todo lo demás se reutiliza.
 *
 * EL XML YA TRAE (fragment_crear_comunidad.xml):
 *   et_nombre_comunidad        -> nombre (máximo 50 caracteres)
 *   et_descripcion_comunidad   -> descripción
 *   et_ubicacion_comunidad     -> ubicación (texto libre)
 *   et_maximo_habitantes       -> aforo máximo (número, 1 a 200)
 *   btn_crear_comunidad        -> botón "Crear comunidad"
 *   btn_cerrar_dialog          -> botón "Cerrar"
 *
 * REGLAS (InIA/validaciones.md y docs/db.md):
 *   - Un representante tiene UNA sola comunidad. Si ya tiene, el API
 *     responde 409 y aquí se muestra el mensaje, sin cerrar el diálogo.
 *   - nombre: obligatorio, máximo 50 caracteres.
 *   - descripcion: obligatoria.
 *   - ubicacion: obligatoria.
 *   - maximo_habitantes: entero entre 1 y 200.
 *   - La foto NO va hoy: POST /api/comunidad es JSON.
 *
 * Lo que ya está resuelto:
 *   - Fondo transparente del diálogo (onStart).
 *   - Botón "Cerrar".
 *
 * Lo que falta: los PASOS 1 a 5.
 * ==================================================================
 */
public class CrearComunidad extends DialogFragment {

    public CrearComunidad() {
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
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_crear_comunidad, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Cerrar: ya resuelto.
        view.findViewById(R.id.btn_cerrar_dialog).setOnClickListener(v -> dismiss());

        view.findViewById(R.id.btn_crear_comunidad).setOnClickListener(v -> {
            /*
             * PASO 1 — Leer los cuatro campos.
             *
             * EditText nombre      = view.findViewById(R.id.et_nombre_comunidad);
             * EditText descripcion = view.findViewById(R.id.et_descripcion_comunidad);
             * EditText ubicacion   = view.findViewById(R.id.et_ubicacion_comunidad);
             * EditText maximo      = view.findViewById(R.id.et_maximo_habitantes);
             *
             * Usa .getText().toString().trim() en los tres textos y
             * Integer.parseInt(...) en el máximo (con try/catch).
             *
             * TODO: implementar la lectura de los campos.
             */

            /*
             * PASO 2 — Validar antes de llamar al API.
             *
             *   1. nombre no vacío y length() <= 50.
             *   2. descripcion no vacía.
             *   3. ubicacion no vacía.
             *   4. maximo entre 1 y 200.
             *
             * Si algo falla, muestra el error en el propio EditText con
             * setError(...) y NO llames al API. Puedes reutilizar
             * Validador si ya tiene un método para esto; si no, valida aquí.
             *
             * TODO: implementar las validaciones.
             */

            /*
             * PASO 3 — Llamar al API (método del compañero).
             *
             * El compañero va a agregar a ApiVecindex:
             *   Call<?> crearComunidad(String nombre, String descripcion,
             *                          String ubicacion, int maximo,
             *                          Callback cb)
             * Reutiliza el Callback que ya existe (onExito(Usuario),
             * onError(String)); en esta ruta onExito llega con null.
             *
             * Ejemplo (NO descomentar hasta que el método exista):
             *
             * ApiVecindex.crearComunidad(nombre, descripcion, ubicacion, maximo,
             *         new ApiVecindex.Callback() {
             *     @Override public void onExito(Usuario usuario) {
             *         // PASO 5
             *     }
             *     @Override public void onError(String mensaje) {
             *         // PASO 4
             *     }
             * });
             *
             * TODO: implementar cuando exista crearComunidad() en ApiVecindex.
             */

            /*
             * PASO 4 — Errores.
             *
             * El API responde:
             *   400 -> datos inválidos (muestra el mensaje del API)
             *   403 -> la cuenta no está NORMAL
             *   409 -> el representante ya tiene comunidad
             *   503 -> Render está despertando
             *
             * Muéstralos con Toast o con un TextView de error dentro del
             * diálogo. NO cierres el diálogo cuando hay error.
             *
             * TODO: implementar el manejo de errores.
             */

            /*
             * PASO 5 — Cuando el API confirme la creación.
             *
             * Aquí sí hay que avisar a la Activity para que cambie de
             * pantalla. NO se crea un método nuevo: se reutiliza el
             * ViewModel que ya existe.
             *
             * new ViewModelProvider(requireActivity())
             *         .get(RepresentanteViewModel.class)
             *         .setConComunidad(true);
             *
             * dismiss();
             *
             * RepresentanteActivity ya observa conComunidad y cambia las
             * páginas a InicioRep, Chat, Mapa y Eventos. No hay que
             * recargar nada a mano.
             *
             * TODO: implementar después del onExito del PASO 3.
             */
        });
    }
}
