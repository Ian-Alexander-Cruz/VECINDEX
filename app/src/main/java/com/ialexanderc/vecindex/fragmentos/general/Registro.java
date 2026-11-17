package com.ialexanderc.vecindex.fragmentos.general;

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
import androidx.navigation.fragment.NavHostFragment;

import com.google.android.material.button.MaterialButton;
import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.modelo.utilidades.Validador;

// Pantalla de registro: solo interfaz y validación.
// La petición al API está en modelo/api/ApiVecindex.java.
public class Registro extends Fragment {
    private static final String ERROR_CORREO_REGISTRADO = "El correo ya está registrado";

    private RegistroViewModel modelo;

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

        modelo = new ViewModelProvider(this).get(RegistroViewModel.class);
        modelo.getResultado().observe(getViewLifecycleOwner(), this::renderizarResultado);
    }

    private void intentarRegistrar() {
        String nombre = etNombre.getText().toString().trim();
        String correo = etCorreo.getText().toString().trim();
        String contra = etContra.getText().toString();
        String contraRepetida = etContraRepetida.getText().toString();

        boolean nombreOk = Validador.nombreValido(nombre);
        boolean correoOk = Validador.correoValido(correo);
        String motivoContra = Validador.motivoContraInvalida(contra);
        boolean contraOk = motivoContra == null;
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
            mostrarError(etContra, txtErrContra, motivoContra);
        }

        if (contraRepetidaOk) {
            limpiarError(etContraRepetida, txtErrContraRepetida);
        } else {
            mostrarError(etContraRepetida, txtErrContraRepetida, "Las contraseñas no coinciden");
        }

        if (!nombreOk || !correoOk || !contraOk || !contraRepetidaOk) {
            return;
        }

        // El ViewModel conserva la peticion y su resultado aunque la vista se recree.
        modelo.registrar(nombre, correo, contra);
    }

    private void renderizarResultado(RegistroViewModel.Resultado resultado) {
        if (btnRegistro == null) {
            return;
        }

        switch (resultado.getTipo()) {
            case CARGANDO:
                mostrarCargando(true);
                break;
            case EXITO:
                mostrarCargando(false);
                modelo.consumirResultado();
                Toast.makeText(requireContext(), "Cuenta creada. Inicia sesión.", Toast.LENGTH_LONG).show();
                NavHostFragment.findNavController(Registro.this).navigate(R.id.action_registro_a_login);
                break;
            case ERROR:
                mostrarCargando(false);
                modelo.consumirResultado();
                mostrarErrorDelServidor(resultado.getMensaje());
                break;
            case INACTIVO:
            default:
                break;
        }
    }

    /**
     * El campo de correo se reserva para el 409 del correo; los fallos de red o del
     * servidor se avisan con un Toast para no culpar al correo.
     */
    private void mostrarErrorDelServidor(String mensaje) {
        if (ERROR_CORREO_REGISTRADO.equals(mensaje)) {
            mostrarError(etCorreo, txtErrCorreo, mensaje);
        } else {
            Toast.makeText(requireContext(), mensaje, Toast.LENGTH_LONG).show();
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
