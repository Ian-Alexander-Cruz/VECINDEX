package com.ialexanderc.vecindex.modelo.representante;

import com.ialexanderc.vecindex.modelo.general.Comunidad;
import com.ialexanderc.vecindex.modelo.general.Configuracion;
import com.ialexanderc.vecindex.modelo.general.Usuario;

public class Representante extends Usuario {

    public Representante() {

    }

    public Representante(String nombre, String correo, String contra, Configuracion config, Comunidad comunidad) {
        super(nombre, correo, contra, config, comunidad);
    }
}