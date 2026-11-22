package com.ialexanderc.vecindex.modelo.utilidades;

public class Validador {

    static final String NOMBRE_REGEX = "^(?=.{1,30}$)[A-Za-zÁÉÍÓÚáéíóúÜüÑñ]+( [A-Za-zÁÉÍÓÚáéíóúÜüÑñ]+)*$";
    static final String CORREO_REGEX = "^[a-zA-Z0-9._%+-]{1,60}@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
    static final String CONTRA_REGEX = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?]).{8,}$";

    public static boolean validarNombre(String nombre){
        return nombre.matches(NOMBRE_REGEX);
    }
    public static boolean validarCorreo(String correo){
        return correo.matches(CORREO_REGEX);
    }
    public static boolean validarContra(String contra){
        return contra.matches(CONTRA_REGEX);
    }
}
