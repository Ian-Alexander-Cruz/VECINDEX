package com.ialexanderc.vecindex.modelo.api;

/**
 * Cuerpo de POST /api/usuario/login. El API espera "contrasena" sin tilde.
 */
public class LoginRequest {

    private final String correo;
    private final String contrasena;

    public LoginRequest(String correo, String contrasena) {
        this.correo = correo;
        this.contrasena = contrasena;
    }
}
