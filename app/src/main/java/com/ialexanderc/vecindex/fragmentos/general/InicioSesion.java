package com.ialexanderc.vecindex.fragmentos.general;

import static com.ialexanderc.vecindex.modelo.utilidades.XMLUtilities.irAActivityDerecha;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.activities.HabitanteActivity;
import com.ialexanderc.vecindex.activities.RepresentanteActivity;
import com.ialexanderc.vecindex.modelo.general.AutenticacionApi;
import com.ialexanderc.vecindex.modelo.general.AutenticacionLocal;
import com.ialexanderc.vecindex.modelo.general.ServicioAutenticacion;
import com.ialexanderc.vecindex.modelo.general.Usuario;
import com.ialexanderc.vecindex.modelo.habitante.Habitante;
import com.ialexanderc.vecindex.modelo.utilidades.Sesion;
import com.ialexanderc.vecindex.modelo.utilidades.Validador;


public class InicioSesion extends Fragment {
    private final ServicioAutenticacion servicio = new AutenticacionApi();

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
        etCorreo = view.findViewById(R.id.et_email);
        etContra = view.findViewById(R.id.et_contraseña);
        txtErrCorreo = view.findViewById(R.id.txt_err_correo_is);
        txtErrContra = view.findViewById(R.id.txt_err_contra_is);
        btnIniciarSesion = view.findViewById(R.id.btn_iniciar_sesion);

        btnIniciarSesion.setOnClickListener(v -> intentarIniciarSesion());
    }

    private void intentarIniciarSesion() {
        String correo = etCorreo.getText().toString().trim();
        String contra = etContra.getText().toString();

        boolean correoOk = Validador.correoValido(correo);
        boolean contraOk = Validador.contraValida(contra);

        if (correoOk) {
            limpiarError(etCorreo, txtErrCorreo);
        } else {
            mostrarError(etCorreo, txtErrCorreo, "Ingresa un correo válido");
        }

        if (contraOk) {
            limpiarError(etContra, txtErrContra);
        } else {
            mostrarError(etContra, txtErrContra, "Ingresa una contraseña válida");
        }

        if (!correoOk || !contraOk) {
            return;
        }

        mostrarCargando(true);
        servicio.iniciarSesion(correo, contra, new ServicioAutenticacion.Callback() {
            @Override
            public void onExito(Usuario usuario) {
                // Si el usuario ya salio de esta pantalla, no se hace nada.
                if (btnIniciarSesion == null) {
                    return;
                }
                Sesion.iniciar(usuario);
                if (usuario instanceof Habitante) {
                    irAActivityDerecha(requireActivity(), HabitanteActivity.class, true);
                } else {
                    irAActivityDerecha(requireActivity(), RepresentanteActivity.class, true);
                }
            }

            @Override
            public void onError(String mensaje) {
                if (btnIniciarSesion == null) {
                    return;
                }
                mostrarCargando(false);
                etCorreo.setBackgroundResource(R.drawable.circulo_error);
                mostrarError(etContra, txtErrContra, mensaje);
            }
        });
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
        btnIniciarSesion.setText(cargando ? "Iniciando sesión..." : "Iniciar sesión");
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