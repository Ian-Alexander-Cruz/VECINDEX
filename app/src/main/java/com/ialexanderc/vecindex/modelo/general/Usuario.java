package com.ialexanderc.vecindex.modelo.general;

import java.util.Date;

public abstract class Usuario {
    int id_usuario;
    int id_rol;
    String correo;
    String nombre;
    Date fecha_registro;
    String contrasena;

    public Usuario(int id_usuario, int id_rol, String correo, String nombre, Date fecha_registro, String contrasena) {
        this.id_usuario = id_usuario;
        this.id_rol = id_rol;
        this.correo = correo;
        this.nombre = nombre;
        this.fecha_registro = fecha_registro;
        this.contrasena = contrasena;
    }

    public Usuario(String correo, String nombre, String contrasena) {
        this.correo = correo;
        this.nombre = nombre;
        this.contrasena = contrasena;
    }
}
