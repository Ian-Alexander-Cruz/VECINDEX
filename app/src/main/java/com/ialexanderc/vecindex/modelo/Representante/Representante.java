package com.ialexanderc.vecindex.modelo.Representante;

import com.ialexanderc.vecindex.modelo.General.Comunidad;
import com.ialexanderc.vecindex.modelo.General.Configuracion;
import com.ialexanderc.vecindex.modelo.General.Usuario;

public class Representante extends Usuario {

    public Representante(String nombre, String correo, String contra, Configuracion config, Comunidad comunidad) {
        super(nombre, correo, contra, config, comunidad);
    }
}
