package com.ialexanderc.vecindex.fragmentos.representante;

import static com.ialexanderc.vecindex.modelo.utilidades.XMLUtilities.irAActivityIzquierda;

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
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.activities.Acceso;
import com.ialexanderc.vecindex.modelo.api.ApiVecindex;
import com.ialexanderc.vecindex.modelo.utilidades.Sesion;
import com.ialexanderc.vecindex.viewmodels.RepresentanteViewModel;

import retrofit2.Call;

/**
 * Diálogo para crear una comunidad. Lo ve el representante mientras todavía
 * no tiene una.
 *
 * Reglas:
 *   - Un representante tiene UNA sola comunidad. Si ya tiene, el API responde
 *     409 y el mensaje se muestra sin cerrar el diálogo.
 *   - nombre: obligatorio, máximo 50 caracteres.
 *   - descripcion y ubicacion: obligatorias.
 *   - maximo_habitantes: entero entre 1 y 200.
 *   - La foto no va hoy: POST /api/comunidad es JSON.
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

    // La petición en curso, para cancelarla si se cierra el diálogo.
    private Call<?> llamada;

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
        boolean nombreOk = !nombre.isEmpty() && nombre.length() <= NOMBRE_MAX;
        boolean descripcionOk = !descripcion.isEmpty();
        boolean ubicacionOk = !ubicacion.isEmpty();
        boolean maximoOk = maximo >= HABITANTES_MIN && maximo <= HABITANTES_MAX;

        marcar(etNombre, nombreOk, getString(R.string.error_comunidad_nombre));
        marcar(etDescripcion, descripcionOk, getString(R.string.error_comunidad_descripcion));
        marcar(etUbicacion, ubicacionOk, getString(R.string.error_comunidad_ubicacion));
        marcar(etMaximo, maximoOk,
                getString(R.string.error_comunidad_maximo, HABITANTES_MIN, HABITANTES_MAX));

        if (!nombreOk || !descripcionOk || !ubicacionOk || !maximoOk) {
            // El primer campo con problema se lleva el cursor.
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

        // PASO 3 — Mandar la comunidad al servidor.
        mostrarCargando(true);
        llamada = ApiVecindex.crearComunidad(nombre, descripcion, ubicacion, maximo,
                new ApiVecindex.CallbackSimple() {

                    // Esta ruta devuelve solo un mensaje, no un usuario, por eso
                    // usa CallbackSimple en lugar del Callback de siempre.
                    @Override
                    public void onExito(String mensajeDelServidor) {
                        if (btnCrear == null) {
                            return;
                        }
                        // PASO 5 — Avisar a la Activity. Ella sola cambia las
                        // páginas y la barra inferior porque observa este valor.
                        new ViewModelProvider(requireActivity())
                                .get(RepresentanteViewModel.class)
                                .setConComunidad(true);

                        Toast.makeText(requireContext(), R.string.aviso_comunidad_creada,
                                Toast.LENGTH_LONG).show();
                        dismiss();
                    }

                    // PASO 4 — Errores. El diálogo NO se cierra: así el usuario
                    // puede corregir y reintentar sin volver a escribirlo todo.
                    @Override
                    public void onError(String mensaje) {
                        if (btnCrear == null) {
                            return;
                        }
                        mostrarCargando(false);
                        Toast.makeText(requireContext(), mensaje, Toast.LENGTH_LONG).show();

                        // ApiVecindex cierra la sesión cuando el servidor da 401.
                        if (!Sesion.haySesion()) {
                            dismiss();
                            irAActivityIzquierda(requireActivity(), Acceso.class, true);
                        }
                    }
                });
    }

    /**
     * Marca un campo como correcto o como erróneo.
     *
     * setError muestra el globito con el mensaje, porque este diálogo no tiene
     * TextView de error. El fondo rojo se cambia además para que se vea igual
     * que en el login, el registro y el perfil.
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

    /** Bloquea el diálogo mientras se espera al servidor. */
    private void mostrarCargando(boolean cargando) {
        btnCrear.setEnabled(!cargando);
        btnCerrar.setEnabled(!cargando);
        btnCrear.setText(cargando
                ? getString(R.string.estado_creando)
                : getString(R.string.crear_comunidad));
        // Mientras carga no se puede cerrar tocando fuera ni con el botón atrás.
        setCancelable(!cargando);
    }

    @Override
    public void onDestroyView() {
        if (llamada != null) {
            llamada.cancel();
            llamada = null;
        }
        etNombre = null;
        etDescripcion = null;
        etUbicacion = null;
        etMaximo = null;
        btnCrear = null;
        btnCerrar = null;
        super.onDestroyView();
    }
}