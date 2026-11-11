package com.ialexanderc.vecindex.modelo.utilidades;

import com.ialexanderc.vecindex.modelo.general.Usuario;

public final class Sesion {

    private static Usuario usuarioActual;

    private Sesion() {

    }

    public static void iniciar(Usuario usuario) {
        usuarioActual = usuario;
    }

    public static Usuario getUsuario() {
        return usuarioActual;
    }

    public static boolean hayUsuario() {
        return usuarioActual != null;
    }

    public static void cerrar() {
        usuarioActual = null;
    }
}