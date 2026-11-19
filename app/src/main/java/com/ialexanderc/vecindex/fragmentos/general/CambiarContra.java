package com.ialexanderc.vecindex.fragmentos.general;

import android.content.Intent;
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
import com.ialexanderc.vecindex.activities.Acceso;
import com.ialexanderc.vecindex.modelo.api.ApiVecindex;
import com.ialexanderc.vecindex.modelo.general.Usuario;
import com.ialexanderc.vecindex.modelo.utilidades.Sesion;
import com.ialexanderc.vecindex.modelo.utilidades.Validador;

import retrofit2.Call;

/**
 * Diálogo para cambiar la contraseña.
 *
 * El campo "Contraseña actual" está oculto en el XML porque el API no la pide:
 * PUT /api/usuario/perfil solo necesita nombre, correo y la contraseña nueva.
 * El nombre y el correo no se le piden al usuario: ya están en Sesion desde que
 * inició sesión.
 *
 * Lo que NO está aquí:
 *   - La petición al servidor: modelo/api/ApiVecindex.java
 *   - Las reglas de la contraseña: modelo/utilidades/Validador.java
 */
public class CambiarContra extends DialogFragment {

    // Las vistas del XML. Se sueltan en onDestroyView.
    private EditText etContraNueva;
    private EditText etContraConfirmar;
    private MaterialButton btnGuardar;
    private Button btnCerrar;

    // La petición en curso, guardada para poder cancelarla si se cierra el diálogo.
    private Call<ApiVecindex.RespuestaPerfil> llamada;

    // Deja el diálogo con fondo transparente y del tamaño de su contenido.
    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            getDialog().getWindow().setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    // Convierte el XML en vistas de verdad.
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_cambiar_contra, container, false);
    }

    // Se ejecuta cuando el diálogo ya existe y se le puede dar trabajo.
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // No se busca et_contrasena_actual: está oculto y no se usa.
        etContraNueva = view.findViewById(R.id.et_contrasena_nueva);
        etContraConfirmar = view.findViewById(R.id.et_contrasena_confirmar);
        btnGuardar = view.findViewById(R.id.btn_guardar_contrasena);
        btnCerrar = view.findViewById(R.id.btn_cerrar_contrasena);

        btnCerrar.setOnClickListener(v -> dismiss());
        btnGuardar.setOnClickListener(v -> intentarCambiar());
    }

    // Se ejecuta al tocar "Guardar contraseña".
    private void intentarCambiar() {
        String nueva = etContraNueva.getText().toString();
        String confirmar = etContraConfirmar.getText().toString();

        // Devuelve el motivo exacto del problema, o null si la contraseña está bien.
        String motivoNueva = Validador.motivoContraInvalida(requireContext(), nueva);
        boolean nuevaOk = motivoNueva == null;

        // Igual que en el registro: se distingue entre "no escribió nada" y
        // "escribió algo distinto".
        String motivoConfirmar;
        if (confirmar.isEmpty()) {
            motivoConfirmar = getString(R.string.error_contra_repetir);
        } else if (!nueva.equals(confirmar)) {
            motivoConfirmar = getString(R.string.error_contra_no_coincide);
        } else {
            motivoConfirmar = null;
        }
        boolean confirmarOk = motivoConfirmar == null;

        // Los dos campos se marcan o se limpian de una vez.
        marcar(etContraNueva, nuevaOk);
        marcar(etContraConfirmar, confirmarOk);

        // Solo se avisa del primer problema, para no encimar dos Toast.
        if (!nuevaOk) {
            avisar(motivoNueva);
            return;
        }
        if (!confirmarOk) {
            avisar(motivoConfirmar);
            return;
        }

        // El API exige nombre y correo aunque solo cambie la contraseña, y los dos
        // ya están guardados desde que el usuario inició sesión.
        Usuario usuario = Sesion.getUsuario();
        if (usuario == null) {
            avisar(getString(R.string.error_sesion_vencida));
            volverAlLogin();
            return;
        }

        mostrarCargando(true);
        llamada = ApiVecindex.actualizarPerfil(usuario.getNombre(), usuario.getCorreo(), nueva,
                new ApiVecindex.Callback() {

                    @Override
                    public void onExito(Usuario actualizado) {
                        // Si el diálogo ya se cerró, no hay nada que actualizar.
                        if (btnGuardar == null) {
                            return;
                        }
                        mostrarCargando(false);
                        Toast.makeText(requireContext(), getString(R.string.aviso_contra_actualizada), Toast.LENGTH_LONG).show();
                        dismiss();
                    }

                    @Override
                    public void onError(String mensaje) {
                        if (btnGuardar == null) {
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

    // Pone el campo en rojo si está mal, o lo deja normal si está bien.
    private void marcar(EditText campo, boolean correcto) {
        campo.setBackgroundResource(correcto ? R.drawable.circulo : R.drawable.circulo_error);
    }

    // Muestra un mensaje corto que desaparece solo.
    private void avisar(String mensaje) {
        Toast.makeText(requireContext(),
                mensaje != null ? mensaje : getString(R.string.error_generico),
                Toast.LENGTH_LONG).show();
    }

    // Bloquea el diálogo mientras se espera al servidor.
    private void mostrarCargando(boolean cargando) {
        btnGuardar.setEnabled(!cargando);
        btnCerrar.setEnabled(!cargando);
        btnGuardar.setText(cargando ? getString(R.string.estado_guardando) : getString(R.string.guardar_contrasena));
        // Mientras carga no se puede cerrar tocando fuera ni con el botón de atrás,
        // para que la petición no quede a medias.
        setCancelable(!cargando);
    }

    // Cierra el diálogo y regresa a la pantalla de acceso.
    private void volverAlLogin() {
        dismiss();
        Intent intent = new Intent(requireActivity(), Acceso.class);
        // Cierra las pantallas que quedaron abiertas detrás: con la sesión vencida,
        // el botón de atrás no debe regresar a ellas.
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    // La vista se destruye antes que el fragmento.
    @Override
    public void onDestroyView() {
        super.onDestroyView();

        // Si se cierra con la petición en camino, se cancela para que la respuesta
        // no intente escribir en vistas que ya no existen.
        if (llamada != null) {
            llamada.cancel();
            llamada = null;
        }

        etContraNueva = null;
        etContraConfirmar = null;
        btnGuardar = null;
        btnCerrar = null;
    }
}