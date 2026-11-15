package com.ialexanderc.vecindex.modelo.api;

import com.google.gson.annotations.SerializedName;

/**
 * Objeto "usuario" de la respuesta de POST /api/usuario/login.
 * Los ids de habitante, representante y administrador pueden venir nulos.
 */
public class UsuarioLogin {

    @SerializedName("id_usuario")
    private int idUsuario;

    @SerializedName("id_rol")
    private int idRol;

    private String correo;
    private String nombre;
    private String rol;

    @SerializedName("id_habitante")
    private Integer idHabitante;

    @SerializedName("id_representante")
    private Integer idRepresentante;

    @SerializedName("id_administrador")
    private Integer idAdministrador;

    @SerializedName("id_estado")
    private Integer idEstado;

    public int getIdUsuario() {
        return idUsuario;
    }

    public int getIdRol() {
        return idRol;
    }

    public String getCorreo() {
        return correo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getRol() {
        return rol;
    }

    public Integer getIdHabitante() {
        return idHabitante;
    }

    public Integer getIdRepresentante() {
        return idRepresentante;
    }

    public Integer getIdAdministrador() {
        return idAdministrador;
    }

    public Integer getIdEstado() {
        return idEstado;
    }
}
