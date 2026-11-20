package com.ialexanderc.vecindex.modelo.representante;

import com.ialexanderc.vecindex.modelo.general.Comunidad;
import com.ialexanderc.vecindex.modelo.general.Configuracion;
import com.ialexanderc.vecindex.modelo.general.Usuario;

import java.util.Date;

public class Representante extends Usuario {

    public Representante(int id_usuario, int id_rol, String correo, String nombre, Date fecha_registro, String contrasena) {
        super(id_usuario, id_rol, correo, nombre, fecha_registro, contrasena);
    }
}
