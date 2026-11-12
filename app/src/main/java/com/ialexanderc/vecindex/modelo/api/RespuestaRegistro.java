package com.ialexanderc.vecindex.modelo.api;

import com.google.gson.annotations.SerializedName;

/**
 * Respuesta 201 de POST /api/habitante. No incluye token.
 */
public class RespuestaRegistro {

    @SerializedName("id_usuario")
    private int idUsuario;

    @SerializedName("id_habitante")
    private int idHabitante;

    private String nombre;
    private String correo;

    public int getIdUsuario() {
        return idUsuario;
    }

    public int getIdHabitante() {
        return idHabitante;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCorreo() {
        return correo;
    }
}
