package com.ialexanderc.vecindex.modelo.api;

/**
 * Respuesta 200 de POST /api/usuario/login.
 */
public class RespuestaLogin {

    private String token;
    private UsuarioLogin usuario;

    public String getToken() {
        return token;
    }

    public UsuarioLogin getUsuario() {
        return usuario;
    }
}
