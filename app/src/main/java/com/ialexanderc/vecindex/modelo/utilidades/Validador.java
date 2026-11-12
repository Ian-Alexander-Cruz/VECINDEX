package com.ialexanderc.vecindex.modelo.utilidades;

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
    private static final int CONTRA_MAX_BYTES = 72;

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

    public static boolean contraValida(String contra) {
        return contra != null
                && contra.getBytes(StandardCharsets.UTF_8).length <= CONTRA_MAX_BYTES
                && PATRON_CONTRA.matcher(contra.trim()).matches();
    }
}