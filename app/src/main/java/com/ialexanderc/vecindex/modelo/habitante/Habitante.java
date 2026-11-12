package com.ialexanderc.vecindex.modelo.habitante;

import android.os.Parcel;
import android.os.Parcelable;

import com.ialexanderc.vecindex.modelo.general.Comunidad;
import com.ialexanderc.vecindex.modelo.general.Configuracion;
import com.ialexanderc.vecindex.modelo.general.Usuario;

public class Habitante extends Usuario implements Parcelable {
    boolean cuentaActiva;

    public Habitante() {

    }

    public Habitante(String nombre, String correo, String contraseña, boolean cuentaActiva, Configuracion config, Comunidad comunidad) {
        super(nombre, correo, contraseña, config, comunidad);
        this.cuentaActiva = cuentaActiva;
    }

    protected Habitante(Parcel in) {
        super(in);
        cuentaActiva = in.readByte() != 0;
    }

    public boolean isCuentaActiva() {
        return cuentaActiva;
    }

    public void setCuentaActiva(boolean cuentaActiva) {
        this.cuentaActiva = cuentaActiva;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeByte((byte) (cuentaActiva ? 1 : 0));
    }

    public static final Parcelable.Creator<Habitante> CREATOR = new Parcelable.Creator<Habitante>() {
        @Override
        public Habitante createFromParcel(Parcel in) {
            return new Habitante(in);
        }

        @Override
        public Habitante[] newArray(int size) {
            return new Habitante[size];
        }
    };
}
