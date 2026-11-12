package com.ialexanderc.vecindex.modelo.representante;

import android.os.Parcel;
import android.os.Parcelable;

import com.ialexanderc.vecindex.modelo.general.Comunidad;
import com.ialexanderc.vecindex.modelo.general.Configuracion;
import com.ialexanderc.vecindex.modelo.general.Usuario;

public class Representante extends Usuario implements Parcelable {

    public Representante() {

    }

    public Representante(String nombre, String correo, String contra, Configuracion config, Comunidad comunidad) {
        super(nombre, correo, contra, config, comunidad);
    }

    protected Representante(Parcel in) {
        super(in);
    }

    public static final Parcelable.Creator<Representante> CREATOR = new Parcelable.Creator<Representante>() {
        @Override
        public Representante createFromParcel(Parcel in) {
            return new Representante(in);
        }

        @Override
        public Representante[] newArray(int size) {
            return new Representante[size];
        }
    };
}
