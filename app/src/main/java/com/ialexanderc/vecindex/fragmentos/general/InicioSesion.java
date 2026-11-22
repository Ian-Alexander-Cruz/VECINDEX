package com.ialexanderc.vecindex.fragmentos.general;

import static com.ialexanderc.vecindex.modelo.utilidades.XMLUtilities.irAActivityDerecha;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.activities.HabitanteActivity;
import com.ialexanderc.vecindex.activities.RepresentanteActivity;
import com.ialexanderc.vecindex.modelo.general.Usuario;
import com.ialexanderc.vecindex.modelo.habitante.Habitante;
import com.ialexanderc.vecindex.modelo.representante.Representante;
import com.ialexanderc.vecindex.modelo.utilidades.Sesion;
import com.ialexanderc.vecindex.modelo.utilidades.Validador;


/**
 * Pantalla de inicio de sesión.
 *
 * Aquí solo hay interfaz: leer lo que escribió el usuario, revisar que el
 * formato sea correcto, pintar los errores y, si todo sale bien, mandarlo a su
 * pantalla principal.
 *
 * Lo que NO está aquí:
 *   - La petición al servidor: modelo/api/ApiVecindex.java
 *   - El estado de esa petición: InicioSesionViewModel
 *   - Las reglas de correo y contraseña: modelo/utilidades/Validador.java
 */
public class InicioSesion extends Fragment {
    private InicioSesionViewModel modelo;
    private EditText etCorreo;
    private EditText etContra;
    private TextView txtErrCorreo;
    private TextView txtErrContra;
    private MaterialButton btnIniciarSesion;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_inicio_sesion, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // findViewById busca cada vista del XML por su id.
        etCorreo = view.findViewById(R.id.et_email);
        etContra = view.findViewById(R.id.et_contraseña);
        txtErrCorreo = view.findViewById(R.id.txt_err_correo_is);
        txtErrContra = view.findViewById(R.id.txt_err_contra_is);
        btnIniciarSesion = view.findViewById(R.id.btn_iniciar_sesion);

        btnIniciarSesion.setOnClickListener(v -> intentarIniciarSesion());
        modelo = new ViewModelProvider(this).get(InicioSesionViewModel.class);
        modelo.getResultado().observe(getViewLifecycleOwner(), this::renderizarResultado);
    }

    private void intentarIniciarSesion() {
        String correo = etCorreo.getText().toString().trim();
        String contra = etContra.getText().toString();

        boolean correoOk = Validador.correoValido(correo);
        String motivoContra = Validador.motivoContraInvalida(requireContext(), contra);
        boolean contraOk = motivoContra == null;

        if (correoOk) {
            limpiarError(etCorreo, txtErrCorreo);
        } else {
            mostrarError(etCorreo, txtErrCorreo, getString(R.string.error_correo));
        }

        if (contraOk) {
            limpiarError(etContra, txtErrContra);
        } else {
            mostrarError(etContra, txtErrContra, motivoContra);
        }

        if (!correoOk || !contraOk) {
            return;
        }
        modelo.iniciarSesion(correo, contra);
    }

    private void renderizarResultado(InicioSesionViewModel.Resultado resultado) {
        if (btnIniciarSesion == null) {
            return;
        }

        switch (resultado.getTipo()) {
            case CARGANDO:
                mostrarCargando(true);
                break;

            case EXITO:
                mostrarCargando(false);
                modelo.consumirResultado();
                abrirPantallaPrincipal();
                break;

            case ERROR:
                mostrarCargando(false);
                modelo.consumirResultado();
                String mensaje = resultado.getMensaje() != null
                        ? resultado.getMensaje()
                        : getString(R.string.error_generico);
                Toast.makeText(requireContext(), mensaje, Toast.LENGTH_LONG).show();
                break;

            // INACTIVO es el estado de reposo: no hay nada que dibujar.
            case INACTIVO:
            default:
                break;
        }
    }


    private void abrirPantallaPrincipal() {

        Usuario usuario = Sesion.getUsuario();
        if (usuario instanceof Habitante) {
            irAActivityDerecha(requireActivity(), HabitanteActivity.class, true);
        } else if (usuario instanceof Representante) {
            irAActivityDerecha(requireActivity(), RepresentanteActivity.class, true);
        } else {
            Toast.makeText(requireContext(), getString(R.string.aviso_sesion_no_iniciada), Toast.LENGTH_LONG).show();
        }
    }

    private void mostrarError(EditText campo, TextView texto, String mensaje) {
        campo.setBackgroundResource(R.drawable.circulo_error);
        texto.setText(mensaje);
        texto.setTextColor(ContextCompat.getColor(requireContext(), R.color.rosa));
        texto.setVisibility(View.VISIBLE);
    }

    private void limpiarError(EditText campo, TextView texto) {
        campo.setBackgroundResource(R.drawable.circulo);
        texto.setVisibility(View.INVISIBLE);
    }


    private void mostrarCargando(boolean cargando) {
        btnIniciarSesion.setEnabled(!cargando);
        btnIniciarSesion.setText(cargando ? getString(R.string.estado_iniciando_sesion) : getString(R.string.iniciar_sesion));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        etCorreo = null;
        etContra = null;
        txtErrCorreo = null;
        txtErrContra = null;
        btnIniciarSesion = null;
    }
}