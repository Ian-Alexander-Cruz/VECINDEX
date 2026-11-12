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
import com.ialexanderc.vecindex.modelo.general.AutenticacionLocal;
import com.ialexanderc.vecindex.modelo.general.ServicioAutenticacion;
import com.ialexanderc.vecindex.modelo.general.Usuario;
import com.ialexanderc.vecindex.modelo.utilidades.Sesion;
import com.ialexanderc.vecindex.modelo.utilidades.Validador;

public class Registro extends Fragment {
    private final ServicioAutenticacion servicio = new AutenticacionLocal();

    private EditText etNombre;
    private EditText etCorreo;
    private EditText etContra;
    private EditText etContraRepetida;
    private TextView txtErrNombre;
    private TextView txtErrCorreo;
    private TextView txtErrContra;
    private TextView txtErrContraRepetida;
    private MaterialButton btnRegistro;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_registro, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        etNombre = view.findViewById(R.id.et_nombre);
        etCorreo = view.findViewById(R.id.et_correo);
        etContra = view.findViewById(R.id.et_contra);
        etContraRepetida = view.findViewById(R.id.et_contra_r);
        txtErrNombre = view.findViewById(R.id.txt_err_nombre);
        txtErrCorreo = view.findViewById(R.id.txt_err_correo);
        txtErrContra = view.findViewById(R.id.txt_err_contra);
        txtErrContraRepetida = view.findViewById(R.id.txt_err_contra_r);
        btnRegistro = view.findViewById(R.id.btn_registro);

        btnRegistro.setOnClickListener(v -> intentarRegistrar());
    }

    private void intentarRegistrar() {
        //aki obtiene los valores y con el trim limpia los espacios al inicio y al final
        String nombre = etNombre.getText().toString().trim();
        String correo = etCorreo.getText().toString().trim();
        String contra = etContra.getText().toString();
        String contraRepetida = etContraRepetida.getText().toString();

        boolean nombreOk = Validador.nombreValido(nombre);
        boolean correoOk = Validador.correoValido(correo);
        boolean contraOk = Validador.contraValida(contra);
        boolean contraRepetidaOk = contra.equals(contraRepetida) && !contraRepetida.isEmpty();

        if (nombreOk) {
            limpiarError(etNombre, txtErrNombre);
        } else {
            mostrarError(etNombre, txtErrNombre, "Usa solo letras y espacios (máx. 30)");
        }

        if (correoOk) {
            limpiarError(etCorreo, txtErrCorreo);
        } else {
            mostrarError(etCorreo, txtErrCorreo, "Ingresa un correo válido");
        }

        if (contraOk) {
            limpiarError(etContra, txtErrContra);
        } else {
            mostrarError(etContra, txtErrContra,
                    "La contraseña debe tener una mayúscula, un número y un carácter especial");
        }

        if (contraRepetidaOk) {
            limpiarError(etContraRepetida, txtErrContraRepetida);
        } else {
            mostrarError(etContraRepetida, txtErrContraRepetida, "Las contraseñas no coinciden");
        }

        if (!nombreOk || !correoOk || !contraOk || !contraRepetidaOk) {
            return;
        }

        mostrarCargando(true);
        servicio.registrar(nombre, correo, contra, new ServicioAutenticacion.Callback() {
            @Override
            public void onExito(Usuario usuario) {
                // Si el usuario ya salio de esta pantalla, no se hace nada.
                if (btnRegistro == null) {
                    return;
                }
                Sesion.iniciar(usuario);
                irAActivityDerecha(requireActivity(), HabitanteActivity.class, true);
            }

            @Override
            public void onError(String mensaje) {
                if (btnRegistro == null) {
                    return;
                }
                mostrarCargando(false);
                mostrarError(etCorreo, txtErrCorreo, mensaje);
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
        btnRegistro.setEnabled(!cargando);
        btnRegistro.setText(cargando ? "Registrando..." : "Registrarse");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        etNombre = null;
        etCorreo = null;
        etContra = null;
        etContraRepetida = null;
        txtErrNombre = null;
        txtErrCorreo = null;
        txtErrContra = null;
        txtErrContraRepetida = null;
        btnRegistro = null;
    }
}
