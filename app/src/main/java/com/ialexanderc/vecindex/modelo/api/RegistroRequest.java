package com.ialexanderc.vecindex.modelo.api;

/**
 * Cuerpo de POST /api/habitante. El API espera "contrasena" sin tilde.
 */
public class RegistroRequest {

    private final String nombre;
    private final String correo;
    private final String contrasena;

    public RegistroRequest(String nombre, String correo, String contrasena) {
        this.nombre = nombre;
        this.correo = correo;
        this.contrasena = contrasena;
    }
}
