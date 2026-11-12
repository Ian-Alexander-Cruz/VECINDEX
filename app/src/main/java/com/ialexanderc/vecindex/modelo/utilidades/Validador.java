package com.ialexanderc.vecindex.modelo.utilidades;

import java.util.regex.Pattern;

public final class Validador {
    private static final Pattern PATRON_CORREO =
            Pattern.compile("^[a-zA-Z0-9]{1,60}@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}$");

    private static final Pattern PATRON_CONTRA =
            Pattern.compile("^(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9\\s]).{6,}$");

    private static final Pattern PATRON_NOMBRE =
            Pattern.compile("^[A-Za-zÁÉÍÓÚÜÑáéíóúüñ]+(?: [A-Za-zÁÉÍÓÚÜÑáéíóúüñ]+)*$");

    private static final int NOMBRE_MAX = 30;

    private Validador() {

    }

    public static boolean nombreValido(String nombre) {
        return nombre != null
                && nombre.length() <= NOMBRE_MAX
                && PATRON_NOMBRE.matcher(nombre).matches();
    }

    public static boolean correoValido(String correo) {
        return correo != null && PATRON_CORREO.matcher(correo).matches();
    }

    public static boolean contraValida(String contra) {
        return contra != null && PATRON_CONTRA.matcher(contra).matches();
    }
}