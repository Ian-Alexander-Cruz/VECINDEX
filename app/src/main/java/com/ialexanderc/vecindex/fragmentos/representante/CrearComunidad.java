package com.ialexanderc.vecindex.fragmentos.representante;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.google.android.material.button.MaterialButton;
import com.ialexanderc.vecindex.R;

/**
 * Diálogo para crear una comunidad. Lo ve el representante mientras todavía
 * no tiene una.
 *
 * Reglas (InIA/validaciones.md y docs/db.md):
 *   - Un representante tiene UNA sola comunidad. Si ya tiene, el API responde
 *     409 y el mensaje se muestra sin cerrar el diálogo.
 *   - nombre: obligatorio, máximo 50 caracteres.
 *   - descripcion y ubicacion: obligatorias.
 *   - maximo_habitantes: entero entre 1 y 200.
 *   - La foto no va hoy: POST /api/comunidad es JSON.
 *
 * PENDIENTE: los PASOS 3, 4 y 5 (llamar al API, mostrar sus errores y avisar
 * a la Activity), que esperan a que exista crearComunidad() en ApiVecindex.
 */
public class CrearComunidad extends DialogFragment {

    // Límites que pide el API. Se escriben una vez y se usan en la validación
    // y en el mensaje de error.
    private static final int NOMBRE_MAX = 50;
    private static final int HABITANTES_MIN = 1;
    private static final int HABITANTES_MAX = 200;

    // Las vistas del XML. Se sueltan en onDestroyView.
    private EditText etNombre;
    private EditText etDescripcion;
    private EditText etUbicacion;
    private EditText etMaximo;
    private MaterialButton btnCrear;
    private Button btnCerrar;

    public CrearComunidad() {
    }

    // Deja el diálogo con fondo transparente y del tamaño de su contenido.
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

        // Se buscan una sola vez y se guardan: más adelante hacen falta también
        // dentro de la respuesta del servidor.
        etNombre = view.findViewById(R.id.et_nombre_comunidad);
        etDescripcion = view.findViewById(R.id.et_descripcion_comunidad);
        etUbicacion = view.findViewById(R.id.et_ubicacion_comunidad);
        etMaximo = view.findViewById(R.id.et_maximo_habitantes);
        btnCrear = view.findViewById(R.id.btn_crear_comunidad);
        btnCerrar = view.findViewById(R.id.btn_cerrar_dialog);

        btnCerrar.setOnClickListener(v -> dismiss());
        btnCrear.setOnClickListener(v -> intentarCrear());
    }

    /** Se ejecuta al tocar "Crear comunidad". */
    private void intentarCrear() {
        // PASO 1 — Leer los cuatro campos.
        String nombre = etNombre.getText().toString().trim();
        String descripcion = etDescripcion.getText().toString().trim();
        String ubicacion = etUbicacion.getText().toString().trim();
        String maximoTexto = etMaximo.getText().toString().trim();

        // El campo solo deja escribir dígitos, pero puede venir vacío y entonces
        // parseInt revienta. Por eso el try: si falla, se guarda un valor
        // imposible y la validación de abajo lo rechaza como cualquier otro error.
        int maximo;
        try {
            maximo = Integer.parseInt(maximoTexto);
        } catch (NumberFormatException e) {
            maximo = -1;
        }

        // PASO 2 — Validar antes de molestar al servidor.
        // El XML ya limita el nombre a 50 caracteres, pero se comprueba igual:
        // la regla vive aquí, no en el diseño de la pantalla.
        boolean nombreOk = !nombre.isEmpty() && nombre.length() <= NOMBRE_MAX;
        boolean descripcionOk = !descripcion.isEmpty();
        boolean ubicacionOk = !ubicacion.isEmpty();
        boolean maximoOk = maximo >= HABITANTES_MIN && maximo <= HABITANTES_MAX;

        // Los cuatro se marcan de una vez, para que el usuario vea todo lo que
        // tiene que corregir en lugar de ir descubriéndolo de uno en uno.
        marcar(etNombre, nombreOk, getString(R.string.error_comunidad_nombre));
        marcar(etDescripcion, descripcionOk, getString(R.string.error_comunidad_descripcion));
        marcar(etUbicacion, ubicacionOk, getString(R.string.error_comunidad_ubicacion));
        marcar(etMaximo, maximoOk,
                getString(R.string.error_comunidad_maximo, HABITANTES_MIN, HABITANTES_MAX));

        if (!nombreOk || !descripcionOk || !ubicacionOk || !maximoOk) {
            // El primer campo con problema se lleva el cursor, así el usuario no
            // tiene que buscar dónde está el error en un diálogo con scroll.
            if (!nombreOk) {
                etNombre.requestFocus();
            } else if (!descripcionOk) {
                etDescripcion.requestFocus();
            } else if (!ubicacionOk) {
                etUbicacion.requestFocus();
            } else {
                etMaximo.requestFocus();
            }
            return;
        }

        // PASO 3, 4 y 5 — pendientes hasta que exista ApiVecindex.crearComunidad().
        // Este aviso es temporal y se borra al conectar el servidor; sirve para
        // comprobar que la validación deja pasar los datos correctos.
        Toast.makeText(requireContext(), "Pendiente: conectar con el servidor",
                Toast.LENGTH_SHORT).show();
    }

    /**
     * Marca un campo como correcto o como erróneo.
     *
     * setError muestra el globito con el mensaje, que es lo que piden las
     * instrucciones porque este diálogo no tiene TextView de error. El fondo
     * rojo se cambia además para que se vea igual que en el login, el registro
     * y el perfil.
     */
    private void marcar(EditText campo, boolean correcto, String mensaje) {
        if (correcto) {
            campo.setError(null);
            campo.setBackgroundResource(R.drawable.circulo);
        } else {
            campo.setError(mensaje);
            campo.setBackgroundResource(R.drawable.circulo_error);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        etNombre = null;
        etDescripcion = null;
        etUbicacion = null;
        etMaximo = null;
        btnCrear = null;
        btnCerrar = null;
    }
}