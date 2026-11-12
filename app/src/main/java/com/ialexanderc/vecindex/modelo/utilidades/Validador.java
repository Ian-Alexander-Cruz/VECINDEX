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

    /**
     * Devuelve el motivo por el que la contrasena no es valida, o {@code null} si lo es.
     * Asi la pantalla puede mostrar el mensaje exacto y no uno generico.
     */
    public static String motivoContraInvalida(String contra) {
        if (contra == null || contra.trim().isEmpty()) {
            return "La contraseña es obligatoria";
        }
        // Se valida el valor tal cual se envia: un espacio de mas no debe pasar en silencio.
        if (!contra.equals(contra.trim())) {
            return "La contraseña no puede empezar ni terminar con espacios";
        }
        if (contra.getBytes(StandardCharsets.UTF_8).length > CONTRA_MAX_BYTES) {
            return "La contraseña no puede exceder " + CONTRA_MAX_BYTES + " caracteres";
        }
        if (!PATRON_CONTRA.matcher(contra).matches()) {
            return "La contraseña debe tener al menos 8 caracteres, una mayúscula, una minúscula, un número y un símbolo";
        }
        return null;
    }

    public static boolean contraValida(String contra) {
        return motivoContraInvalida(contra) == null;
    }
}