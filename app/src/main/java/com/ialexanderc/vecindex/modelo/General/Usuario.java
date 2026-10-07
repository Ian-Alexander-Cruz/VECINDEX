package com.ialexanderc.vecindex.modelo.General;

public abstract class Usuario {
    String nombre;
    String correo;
    String contra;
    Configuracion config;

    Comunidad comunidad;

    public Usuario() {

    }

    public Usuario(String nombre, String correo, String contra, Configuracion config, Comunidad comunidad) {
        this.nombre = nombre;
        this.correo = correo;
        this.contra = contra;
        this.config = config;
        this.comunidad = comunidad;
    }


    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getContra() {
        return contra;
    }

    public void setContra(String contra) {
        this.contra = contra;
    }

    public Configuracion getConfig() {
        return config;
    }

    public void setConfig(Configuracion config) {
        this.config = config;
    }

    public Comunidad getComunidad() {
        return comunidad;
    }

    public void setComunidad(Comunidad comunidad) {
        this.comunidad = comunidad;
    }
}
