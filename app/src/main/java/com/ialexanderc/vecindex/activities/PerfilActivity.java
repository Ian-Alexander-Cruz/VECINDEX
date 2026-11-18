package com.ialexanderc.vecindex.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.fragmentos.general.CambiarContra;

import retrofit2.Call;

/**
 * GUÍA PARA LA IA / EQUIPO
 * ==================================================================
 * Pantalla "Mi perfil". Se abre desde el menú lateral (Mi Perfil) del
 * habitante y del representante. Hasta hoy ese ítem del menú no hacía nada.
 *
 * Qué hace esta pantalla:
 *   1. Ver los datos del usuario  -> ApiVecindex.obtenerPerfil(...)
 *   2. Editar nombre y correo     -> ApiVecindex.actualizarPerfil(...)
 *   3. Cambiar la contraseña      -> abre el diálogo CambiarContra que YA existe
 *   4. Eliminar la cuenta         -> ApiVecindex.eliminarCuentaHabitante(...)
 *                                    ApiVecindex.eliminarCuentaRepresentante(...)
 *
 * Por qué es una Activity y no un Fragment:
 *   Es una pantalla completa que se abre desde el menú lateral, igual que
 *   ConfiguracionActivity. No hay que meterla en el ViewPager ni en la
 *   navegación de pestañas.
 *
 * Por qué NO tiene ViewModel:
 *   Solo hace dos cosas: una lectura y una escritura. Si giras el teléfono,
 *   basta con volver a pedir el perfil. Para no crear clases de más, la
 *   petición se guarda en el campo "llamada" y se cancela en onDestroy.
 *
 * Contrato (InIA/rutas.md):
 *   GET  /api/usuario/perfil  -> { id_usuario, id_rol, correo, nombre, fecha_registro, rol }
 *   PUT  /api/usuario/perfil  -> pide { nombre, correo, contrasena } (contrasena opcional)
 *   DELETE /api/habitante/perfil      -> { "mensaje": "Cuenta eliminada" }
 *   DELETE /api/representante/perfil  -> { "mensaje": "Cuenta eliminada" }
 *
 * LO QUE FALTA ESTÁ MARCADO CON "TODO (paso N)". Cuando lo implementes,
 * borra el comentario del paso. Los ayudantes de interfaz (avisar,
 * mostrarCargando, volverAlLogin, abrirCambiarContra) YA están hechos.
 * ==================================================================
 */
public class PerfilActivity extends AppCompatActivity {

    // Campos y textos del layout activity_perfil.xml.
    private EditText etNombre;
    private EditText etCorreo;
    private TextView txtErrorNombre;
    private TextView txtErrorCorreo;
    private TextView txtRol;

    // Botones.
    private MaterialButton btnGuardar;
    private MaterialButton btnCambiarContra;
    private MaterialButton btnEliminar;

    /**
     * La petición en curso, para cancelarla si se cierra la pantalla.
     * Se usa Call<?> porque hay tres respuestas distintas:
     * perfil, actualización y borrado.
     */
    private Call<?> llamada;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Mismo patrón que ConfiguracionActivity: dibujar detrás de las barras.
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_perfil);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etNombre = findViewById(R.id.et_perfil_nombre);
        etCorreo = findViewById(R.id.et_perfil_correo);
        txtErrorNombre = findViewById(R.id.txt_err_nombre);
        txtErrorCorreo = findViewById(R.id.txt_err_correo);
        txtRol = findViewById(R.id.txt_perfil_rol);

        btnGuardar = findViewById(R.id.btn_guardar_perfil);
        btnCambiarContra = findViewById(R.id.btn_cambiar_contra);
        btnEliminar = findViewById(R.id.btn_eliminar_cuenta);

        btnGuardar.setOnClickListener(v -> guardarCambios());
        btnCambiarContra.setOnClickListener(v -> abrirCambiarContra());
        btnEliminar.setOnClickListener(v -> confirmarEliminar());

        // Al abrir la pantalla se piden los datos al servidor.
        cargarPerfil();
    }

    // ------------------------------------------------------------------
    // 1. LEER EL PERFIL
    // ------------------------------------------------------------------

    /**
     * Pide GET /api/usuario/perfil y pinta nombre, correo y rol.
     */
    private void cargarPerfil() {
        // TODO (paso 1): si Sesion.getUsuario() es null, la sesión ya no sirve:
        //   llama a volverAlLogin() y termina con return.
        //
        // TODO (paso 2): mostrarCargando(true).
        //
        // TODO (paso 3): pide la llamada y guárdala en "llamada":
        //   llamada = ApiVecindex.obtenerPerfil(new ApiVecindex.Callback() { ... });
        //
        // TODO (paso 4) en onExito(Usuario usuario):
        //   - Si isFinishing() es true, no toques vistas: return.
        //   - mostrarCargando(false).
        //   - etNombre.setText(usuario.getNombre());
        //   - etCorreo.setText(usuario.getCorreo());
        //   - txtRol.setText("Rol: " + usuario.getRol());
        //   - Limpia los dos errores con marcar(...) o poniéndolos invisible.
        //
        // TODO (paso 5) en onError(String mensaje):
        //   - Si isFinishing() es true, return.
        //   - mostrarCargando(false) y avisar(mensaje).
        //   - Si !Sesion.haySesion(), es que el 401 cerró la sesión: volverAlLogin().
        //
        // Mientras no lo implementes, la pantalla se queda con los campos vacíos:
        // es lo esperado en este esqueleto.
    }

    // ------------------------------------------------------------------
    // 2. GUARDAR NOMBRE Y CORREO
    // ------------------------------------------------------------------

    /**
     * Valida y manda PUT /api/usuario/perfil con nombre y correo.
     * La contraseña se manda como null: así el servidor no la cambia.
     */
    private void guardarCambios() {
        // TODO (paso 1): lee los campos y quítales los espacios:
        //   String nombre = etNombre.getText().toString().trim();
        //   String correo = etCorreo.getText().toString().trim();
        //
        // TODO (paso 2): valida con las funciones que ya existen en Validador:
        //   boolean nombreOk = Validador.nombreValido(nombre);
        //   boolean correoOk = Validador.correoValido(correo);
        //   Marca cada campo: si está mal, fondo circulo_error y su texto visible;
        //   si está bien, fondo circulo y su texto invisible.
        //
        // TODO (paso 3): si !nombreOk, avisa el motivo y return.
        //   Si !correoOk, avisa el motivo y return.
        //   (Un solo mensaje a la vez, como en Registro.)
        //
        // TODO (paso 4): si el nombre y el correo son iguales a los que ya hay en
        //   Sesion.getUsuario(), avisa "No hay cambios que guardar" y return.
        //
        // TODO (paso 5): mostrarCargando(true) y llama a:
        //   llamada = ApiVecindex.actualizarPerfil(nombre, correo, null,
        //           new ApiVecindex.Callback() { ... });
        //
        // TODO (paso 6) en onExito(Usuario usuario):
        //   - Si isFinishing(), return. mostrarCargando(false).
        //   - Actualiza los campos con lo que devolvió el servidor.
        //   - avisar("Datos actualizados").
        //
        // TODO (paso 7) en onError(String mensaje):
        //   - Si isFinishing(), return. mostrarCargando(false).
        //   - avisar(mensaje).
        //   - Si el mensaje es "El correo ya está registrado", muéstralo también
        //     en txtErrorCorreo (el servidor responde 409 cuando el correo ya existe).
        //   - Si !Sesion.haySesion(), volverAlLogin().
    }

    // ------------------------------------------------------------------
    // 3. ELIMINAR LA CUENTA
    // ------------------------------------------------------------------

    /**
     * Pide confirmación y, si el usuario acepta, elimina la cuenta en el API.
     */
    private void confirmarEliminar() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Eliminar cuenta")
                .setMessage("Tu cuenta quedará dada de baja y no podrás volver a iniciar "
                        + "sesión con ella. Esta acción no se puede deshacer.")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Eliminar", (dialogo, opcion) -> eliminarCuenta())
                .show();
    }

    private void eliminarCuenta() {
        // TODO (paso 1): mostrarCargando(true).
        //
        // TODO (paso 2): elige el endpoint según el tipo de usuario:
        //   Usuario usuario = Sesion.getUsuario();
        //   if (usuario == null) { volverAlLogin(); return; }
        //   if (usuario instanceof Habitante) {
        //       llamada = ApiVecindex.eliminarCuentaHabitante(callback);
        //   } else {
        //       llamada = ApiVecindex.eliminarCuentaRepresentante(callback);
        //   }
        //
        // TODO (paso 3) en onExito(Usuario usuario):
        //   - Sesion.cerrar();       (borra la fila de la base local)
        //   - volverAlLogin();       (va a Acceso y limpia las pantallas de atrás)
        //
        // TODO (paso 4) en onError(String mensaje):
        //   - mostrarCargando(false) y avisar(mensaje).
        //   - El API responde 409 con "No se puede eliminar la cuenta porque tiene
        //     información asociada": ese mensaje ya llega traducido, solo muéstralo.
        //   - Si !Sesion.haySesion(), volverAlLogin().
    }

    // ------------------------------------------------------------------
    // AYUDANTES DE INTERFAZ (ya funcionan, no hay que cambiarlos)
    // ------------------------------------------------------------------

    /** Abre el diálogo de cambio de contraseña que ya existe. */
    private void abrirCambiarContra() {
        CambiarContra dialogo = new CambiarContra();
        dialogo.show(getSupportFragmentManager(), "cambiar_contra");
    }

    /** Bloquea los botones mientras hay una petición en curso. */
    private void mostrarCargando(boolean cargando) {
        btnGuardar.setEnabled(!cargando);
        btnCambiarContra.setEnabled(!cargando);
        btnEliminar.setEnabled(!cargando);
        btnGuardar.setText(cargando ? "Guardando..." : "Guardar cambios");
    }

    /** Muestra un mensaje corto en pantalla. */
    private void avisar(String mensaje) {
        Toast.makeText(this,
                mensaje != null ? mensaje : "Ocurrió un error, intenta de nuevo",
                Toast.LENGTH_LONG).show();
    }

    /**
     * Regresa a la pantalla de acceso cerrando todo lo que quedó detrás.
     * Se usa cuando la sesión venció o cuando la cuenta se eliminó.
     */
    private void volverAlLogin() {
        Intent intent = new Intent(this, Acceso.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    // ------------------------------------------------------------------
    // CICLO DE VIDA
    // ------------------------------------------------------------------

    @Override
    protected void onDestroy() {
        super.onDestroy();

        // Si se cierra la pantalla con una petición en camino, se cancela
        // para que la respuesta no intente escribir en vistas que ya no existen.
        if (llamada != null) {
            llamada.cancel();
            llamada = null;
        }
    }
}
