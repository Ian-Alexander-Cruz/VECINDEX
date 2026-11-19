package com.ialexanderc.vecindex.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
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
import com.ialexanderc.vecindex.modelo.api.ApiVecindex;
import com.ialexanderc.vecindex.modelo.general.Usuario;
import com.ialexanderc.vecindex.modelo.utilidades.Sesion;
import com.ialexanderc.vecindex.modelo.utilidades.Validador;
import com.ialexanderc.vecindex.modelo.habitante.Habitante;
import com.ialexanderc.vecindex.modelo.representante.Representante;

import retrofit2.Call;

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
        // Sin usuario en memoria no hay token que mandar: la sesión ya no sirve.
        if (Sesion.getUsuario() == null) {
            volverAlLogin();
            return;
        }

        mostrarCargando(true);
        // Al abrir la pantalla no se está guardando nada, se está leyendo.
        btnGuardar.setText(getString(R.string.estado_cargando));

        llamada = ApiVecindex.obtenerPerfil(new ApiVecindex.Callback() {

            @Override
            public void onExito(Usuario usuario) {
                if (!pantallaViva()) {
                    return;
                }
                mostrarCargando(false);

                etNombre.setText(usuario.getNombre());
                etCorreo.setText(usuario.getCorreo());
                txtRol.setText(getString(R.string.rol_formato, usuario.getRol() != null ? usuario.getRol() : "—"));

                // Son datos recién traídos del servidor: nada que marcar como error.
                marcar(etNombre, txtErrorNombre, true, null);
                marcar(etCorreo, txtErrorCorreo, true, null);
            }

            @Override
            public void onError(String mensaje) {
                if (!pantallaViva()) {
                    return;
                }
                mostrarCargando(false);
                avisar(mensaje);

                // ApiVecindex cierra la sesión cuando el servidor responde 401.
                // Si ya no hay sesión, el token venció y hay que volver a entrar.
                if (!Sesion.haySesion()) {
                    volverAlLogin();
                }
            }
        });
    }

    // ------------------------------------------------------------------
    // 2. GUARDAR NOMBRE Y CORREO
    // ------------------------------------------------------------------

    /**
     * Valida y manda PUT /api/usuario/perfil con nombre y correo.
     * La contraseña se manda como null: así el servidor no la cambia.
     */
    private void guardarCambios() {
        String nombre = etNombre.getText().toString().trim();
        String correo = etCorreo.getText().toString().trim();

        boolean nombreOk = Validador.nombreValido(nombre);
        boolean correoOk = Validador.correoValido(correo);

        // Los dos campos se marcan o se limpian de una vez, para que el usuario
        // vea todo lo que tiene que corregir.
        marcar(etNombre, txtErrorNombre, nombreOk, getString(R.string.error_nombre));
        marcar(etCorreo, txtErrorCorreo, correoOk, getString(R.string.error_correo));

        // Pero solo se avisa del primer problema, para no encimar dos Toast.
        if (!nombreOk) {
            avisar(getString(R.string.error_nombre));
            return;
        }
        if (!correoOk) {
            avisar(getString(R.string.error_correo));
            return;
        }

        Usuario usuario = Sesion.getUsuario();
        if (usuario == null) {
            volverAlLogin();
            return;
        }

        // Si no cambió nada, no tiene sentido molestar al servidor.
        if (nombre.equals(usuario.getNombre()) && correo.equals(usuario.getCorreo())) {
            avisar(getString(R.string.aviso_sin_cambios));
            return;
        }

        mostrarCargando(true);
        // Se manda null en la contraseña: el servidor deja la que ya tenía.
        llamada = ApiVecindex.actualizarPerfil(nombre, correo, null, new ApiVecindex.Callback() {

            @Override
            public void onExito(Usuario actualizado) {
                if (!pantallaViva()) {
                    return;
                }
                mostrarCargando(false);

                // Se repintan con lo que devolvió el servidor, no con lo que se escribió:
                // así se ve exactamente lo que quedó guardado.
                etNombre.setText(actualizado.getNombre());
                etCorreo.setText(actualizado.getCorreo());
                avisar(getString(R.string.aviso_datos_actualizados));
            }

            @Override
            public void onError(String mensaje) {
                if (!pantallaViva()) {
                    return;
                }
                mostrarCargando(false);
                avisar(mensaje);

                // Este error sí es culpa de un campo concreto, así que también se marca.
                if (ApiVecindex.esCorreoRegistrado(mensaje)) {
                    marcar(etCorreo, txtErrorCorreo, false, mensaje);
                }

                if (!Sesion.haySesion()) {
                    volverAlLogin();
                }
            }
        });
    }

    // ------------------------------------------------------------------
    // 3. ELIMINAR LA CUENTA
    // ------------------------------------------------------------------

    /**
     * Pide confirmación y, si el usuario acepta, elimina la cuenta en el API.
     */
    private void confirmarEliminar() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(getString(R.string.eliminar_cuenta))
                .setMessage(getString(R.string.eliminar_cuenta_mensaje))
                .setNegativeButton(getString(R.string.cancelar), null)
                .setPositiveButton(getString(R.string.eliminar), (dialogo, opcion) -> eliminarCuenta())
                .show();
    }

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

    private void eliminarCuenta() {
        Usuario usuario = Sesion.getUsuario();
        if (usuario == null) {
            volverAlLogin();
            return;
        }
        mostrarCargando(true);
        btnGuardar.setText(getString(R.string.estado_eliminando));
        ApiVecindex.Callback callback = new ApiVecindex.Callback() {
            @Override
            public void onExito(Usuario sinUsuario) {
                Sesion.cerrar();
                if (!pantallaViva()) {
                    return;
                }
                volverAlLogin();
            }

            @Override
            public void onError(String mensaje) {
                if (!pantallaViva()) {
                    return;
                }
                mostrarCargando(false);
                avisar(mensaje);
                if (!Sesion.haySesion()) {
                    volverAlLogin();
                }
            }
        };
        if (usuario instanceof Habitante){
            llamada = ApiVecindex.eliminarCuentaHabitante(callback);
        } else if (usuario instanceof Representante) {
            llamada = ApiVecindex.eliminarCuentaRepresentante(callback);
        }else{
            mostrarCargando(false);
            avisar(getString(R.string.error_tipo_cuenta));
        }
    }

    // ------------------------------------------------------------------
    // AYUDANTES DE INTERFAZ
    // ------------------------------------------------------------------

    /** Abre el diálogo de cambio de contraseña que ya existe. */
    private void abrirCambiarContra() {
        CambiarContra dialogo = new CambiarContra();
        dialogo.show(getSupportFragmentManager(), "cambiar_contra");
    }

    /**
     * Pone un campo en rojo con su mensaje, o lo deja normal y esconde el mensaje.
     *
     * @param correcto true deja el campo como siempre; false lo marca como error.
     * @param mensaje  qué decir cuando hay error; se ignora si correcto es true.
     */
    private void marcar(EditText campo, TextView texto, boolean correcto, String mensaje) {
        if (correcto) {
            campo.setBackgroundResource(R.drawable.circulo);
            texto.setVisibility(View.INVISIBLE);
        } else {
            campo.setBackgroundResource(R.drawable.circulo_error);
            texto.setText(mensaje);
            texto.setVisibility(View.VISIBLE);
        }
    }

    /**
     * Dice si la pantalla sigue en pie.
     *
     * Hace falta porque al cancelar una petición Retrofit avisa igualmente de que
     * falló, y al girar el teléfono esta Activity deja de existir sin que
     * isFinishing() lo note. Sin esta comprobación saldría un aviso de error que
     * no es real.
     */
    private boolean pantallaViva() {
        return !isFinishing() && !isDestroyed();
    }

    /** Bloquea los botones mientras hay una petición en curso. */
    private void mostrarCargando(boolean cargando) {
        btnGuardar.setEnabled(!cargando);
        btnCambiarContra.setEnabled(!cargando);
        btnEliminar.setEnabled(!cargando);
        btnGuardar.setText(cargando ? getString(R.string.estado_guardando) : getString(R.string.guardar_cambios));
    }

    /** Muestra un mensaje corto en pantalla. */
    private void avisar(String mensaje) {
        Toast.makeText(this,
                mensaje != null ? mensaje : getString(R.string.error_generico),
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