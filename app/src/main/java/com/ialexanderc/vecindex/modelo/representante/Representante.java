package com.ialexanderc.vecindex.modelo.representante;

import android.os.Parcel;
import android.os.Parcelable;

import com.ialexanderc.vecindex.modelo.general.Comunidad;
import com.ialexanderc.vecindex.modelo.general.Configuracion;
import com.ialexanderc.vecindex.modelo.general.Usuario;

/**
 * Representante: usuario con id_representante, su constancia y su comunidad.
 *
 * "constancia" es una URL firmada que vence en 1 hora; si caduca hay que
 * volver a pedir GET /api/representante/perfil.
 */
public class Representante extends Usuario {

    private Integer idRepresentante;
    private String constancia;
    private String vigencia;

    public Representante() {
    }

    public Representante(String nombre, String correo, Configuracion config, Comunidad comunidad) {
        super(nombre, correo, config, comunidad);
    }

    protected Representante(Parcel in) {
        super(in);
        idRepresentante = leerEntero(in);
        constancia = in.readString();
        vigencia = in.readString();
    }

    public Integer getIdRepresentante() {
        return idRepresentante;
    }

    public void setIdRepresentante(Integer idRepresentante) {
        this.idRepresentante = idRepresentante;
    }

    public String getConstancia() {
        return constancia;
    }

    public void setConstancia(String constancia) {
        this.constancia = constancia;
    }

    public String getVigencia() {
        return vigencia;
    }

    public void setVigencia(String vigencia) {
        this.vigencia = vigencia;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        escribirEntero(dest, idRepresentante);
        dest.writeString(constancia);
        dest.writeString(vigencia);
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
