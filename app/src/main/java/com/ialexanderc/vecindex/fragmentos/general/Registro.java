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
import com.ialexanderc.vecindex.modelo.api.ApiVecindex;
import com.ialexanderc.vecindex.modelo.utilidades.Validador;

/**
 * Pantalla de registro de habitantes.
 *
 * Solo registra habitantes. El registro de representante necesita adjuntar la
 * constancia y su vigencia, y eso no está en esta fase.
 *
 * Aquí solo hay interfaz: leer los campos, revisar el formato, pintar errores y,
 * si el servidor acepta, mandar al usuario a iniciar sesión.
 *
 * Lo que NO está aquí:
 *   - La petición al servidor: modelo/api/ApiVecindex.java
 *   - El estado de esa petición: RegistroViewModel
 *   - Las reglas de nombre, correo y contraseña: modelo/utilidades/Validador.java
 */
public class Registro extends Fragment {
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

    // Convierte el XML en vistas de verdad y las muestra en pantalla.
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_registro, container, false);
    }

    // Se ejecuta cuando la pantalla ya existe y se le puede empezar a dar trabajo.
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // findViewById busca cada vista del XML por su id.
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

        // El ViewModel se le pide al propio fragmento: sobrevive al giro del
        // teléfono y se limpia solo cuando esta pantalla desaparece de verdad.
        modelo = new ViewModelProvider(this).get(RegistroViewModel.class);

        // "Observar" quiere decir: cada vez que el ViewModel publique un estado
        // nuevo, se ejecuta solo renderizarResultado. getViewLifecycleOwner hace
        // que deje de avisar en cuanto la vista desaparece.
        modelo.getResultado().observe(getViewLifecycleOwner(), this::renderizarResultado);
    }

    // Se ejecuta al tocar el botón. Revisa los cuatro campos antes de molestar al servidor.
    private void intentarRegistrar() {
        String nombre = etNombre.getText().toString().trim();
        String correo = etCorreo.getText().toString().trim();
        String contra = etContra.getText().toString();
        String contraRepetida = etContraRepetida.getText().toString();

        boolean nombreOk = Validador.nombreValido(nombre);
        boolean correoOk = Validador.correoValido(correo);

        // Devuelve el motivo exacto del problema, o null si la contraseña está bien.
        String motivoContra = Validador.motivoContraInvalida(requireContext(), contra);
        boolean contraOk = motivoContra == null;

        // Mismo estilo que arriba: guarda el motivo exacto, o null si está bien.
        // Se distingue entre "no escribió nada" y "escribió algo distinto".
        String motivoContraRepetida;
        if (contraRepetida.isEmpty()) {
            motivoContraRepetida = getString(R.string.error_contra_repetir);
        } else if (!contra.equals(contraRepetida)) {
            motivoContraRepetida = getString(R.string.error_contra_no_coincide);
        } else {
            motivoContraRepetida = null;
        }
        boolean contraRepetidaOk = motivoContraRepetida == null;

        // Se revisan los cuatro campos aunque el primero falle, para que el usuario
        // vea de una vez todo lo que tiene que corregir.
        if (nombreOk) {
            limpiarError(etNombre, txtErrNombre);
        } else {
            mostrarError(etNombre, txtErrNombre, getString(R.string.error_nombre));
        }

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

        if (contraRepetidaOk) {
            limpiarError(etContraRepetida, txtErrContraRepetida);
        } else {
            mostrarError(etContraRepetida, txtErrContraRepetida, motivoContraRepetida);
        }

        // Si algo está mal, no se envía nada: el usuario corrige y vuelve a intentar.
        if (!nombreOk || !correoOk || !contraOk || !contraRepetidaOk) {
            return;
        }

        // El ViewModel ignora este aviso si ya hay una petición en curso,
        // así que tocar el botón varias veces no crea varias cuentas.
        modelo.registrar(nombre, correo, contra);
    }

    // Dibuja en pantalla lo que el ViewModel acaba de publicar.
    private void renderizarResultado(RegistroViewModel.Resultado resultado) {
        if (btnRegistro == null) {
            return;
        }

        switch (resultado.getTipo()) {
            case CARGANDO:
                // Mientras se espera al servidor el botón queda bloqueado.
                mostrarCargando(true);
                break;

            case EXITO:
                mostrarCargando(false);
                // Marca el resultado como atendido para que no se navegue dos veces
                // si la pantalla se recrea.
                modelo.consumirResultado();
                // El registro no devuelve sesión: hay que iniciarla aparte.
                Toast.makeText(requireContext(), getString(R.string.aviso_cuenta_creada), Toast.LENGTH_LONG).show();
                NavHostFragment.findNavController(Registro.this).navigate(R.id.action_registro_a_login);
                break;

            case ERROR:
                mostrarCargando(false);
                modelo.consumirResultado();
                mostrarErrorDelServidor(resultado.getMensaje());
                break;

            // INACTIVO es el estado de reposo: no hay nada que dibujar.
            case INACTIVO:
            default:
                break;
        }
    }

    /**
     * Decide dónde mostrar un error que vino del servidor.
     *
     * Si el correo ya existe, el problema sí es de un campo concreto y se marca
     * ese campo. Cualquier otro error (sin internet, servidor caído) se avisa con
     * un Toast, para no culpar al correo de algo que no es su culpa.
     */
    private void mostrarErrorDelServidor(String mensaje) {
        if (ApiVecindex.esCorreoRegistrado(mensaje)) {
            mostrarError(etCorreo, txtErrCorreo, mensaje);
        } else {
            Toast.makeText(requireContext(), mensaje, Toast.LENGTH_LONG).show();
        }
    }

    // Marca un campo en rojo y escribe el motivo arriba de él.
    private void mostrarError(EditText campo, TextView texto, String mensaje) {
        campo.setBackgroundResource(R.drawable.circulo_error);
        texto.setText(mensaje);
        texto.setTextColor(ContextCompat.getColor(requireContext(), R.color.rosa));
        texto.setVisibility(View.VISIBLE);
    }

    // Regresa el campo a su aspecto normal y esconde el mensaje.
    private void limpiarError(EditText campo, TextView texto) {
        campo.setBackgroundResource(R.drawable.circulo);
        texto.setVisibility(View.INVISIBLE);
    }

    // Bloquea el botón y cambia su texto mientras se espera al servidor.
    private void mostrarCargando(boolean cargando) {
        btnRegistro.setEnabled(!cargando);
        btnRegistro.setText(cargando ? getString(R.string.estado_registrando) : getString(R.string.registrarse));
    }

    // La vista se destruye antes que el fragmento. Soltar las referencias evita
    // que queden apuntando a vistas que ya no existen.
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