package com.ialexanderc.vecindex.modelo.habitante;

import com.ialexanderc.vecindex.modelo.general.Comunidad;
import com.ialexanderc.vecindex.modelo.general.Configuracion;
import com.ialexanderc.vecindex.modelo.general.Usuario;

import java.io.Serializable;

public class Habitante extends Usuario implements Serializable {
    boolean cuentaActiva;
    Configuracion config;

    public Habitante() {

    }

    public Habitante(String nombre, String correo, String contraseña, boolean cuentaActiva, Configuracion config, Comunidad comunidad) {
        super(nombre, correo, contraseña, config, comunidad);
        this.cuentaActiva = cuentaActiva;
    }


    public boolean isCuentaActiva() {
        return cuentaActiva;
    }

    public void setCuentaActiva(boolean cuentaActiva) {
        this.cuentaActiva = cuentaActiva;
    }

    public Configuracion getConfig() {
        return config;
    }

    public void setConfig(Configuracion config) {
        this.config = config;
    }
}
