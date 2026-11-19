package com.ialexanderc.vecindex.modelo.utilidades;

import android.content.Context;

import com.ialexanderc.vecindex.R;

import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

public final class Validador {
    private static final Pattern PATRON_CORREO =
            Pattern.compile("^[a-zA-Z0-9._%+-]{1,60}@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");

    private static final Pattern PATRON_CONTRA =
            Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?]).{8,}$");

    private static final Pattern PATRON_NOMBRE =
            Pattern.compile("^(?=.{1,30}$)[A-Za-zÁÉÍÓÚáéíóúÜüÑñ]+( [A-Za-zÁÉÍÓÚáéíóúÜüÑñ]+)*$");

    private static final int NOMBRE_MAX = 30;

    /** Tope de bytes de la contraseña (límite de bcrypt en el API). */
    public static final int CONTRA_MAX_BYTES = 72;

    /** Valor que devuelve motivoContraInvalidaRes() cuando la contraseña sí sirve. */
    public static final int CONTRA_VALIDA = 0;

    private Validador() {

    }

    public static boolean nombreValido(String nombre) {
        if (nombre == null) {
            return false;
        }
        String valor = nombre.trim();
        return valor.length() <= NOMBRE_MAX
                && PATRON_NOMBRE.matcher(valor).matches();
    }

    public static boolean correoValido(String correo) {
        return correo != null && PATRON_CORREO.matcher(correo.trim()).matches();
    }

    /**
     * Motivo por el que la contraseña no es válida, como recurso de texto.
     * Devuelve {@link #CONTRA_VALIDA} si sí es válida.
     *
     * No usa Android a propósito: así se puede probar en la JVM.
     */
    public static int motivoContraInvalidaRes(String contra) {
        if (contra == null || contra.trim().isEmpty()) {
            return R.string.error_contra_obligatoria;
        }
        // Se valida el valor tal cual se envía: un espacio de más no debe pasar en silencio.
        if (!contra.equals(contra.trim())) {
            return R.string.error_contra_espacios;
        }
        if (contra.getBytes(StandardCharsets.UTF_8).length > CONTRA_MAX_BYTES) {
            return R.string.error_contra_larga;
        }
        if (!PATRON_CONTRA.matcher(contra).matches()) {
            return R.string.error_contra_regla;
        }
        return CONTRA_VALIDA;
    }

    /**
     * Igual que {@link #motivoContraInvalidaRes(String)}, pero ya traducido al
     * idioma que está viendo el usuario, o {@code null} si la contraseña sirve.
     */
    public static String motivoContraInvalida(Context contexto, String contra) {
        int motivo = motivoContraInvalidaRes(contra);
        if (motivo == CONTRA_VALIDA) {
            return null;
        }
        return contexto.getString(motivo, CONTRA_MAX_BYTES);
    }

    public static boolean contraValida(String contra) {
        return motivoContraInvalidaRes(contra) == CONTRA_VALIDA;
    }
}
