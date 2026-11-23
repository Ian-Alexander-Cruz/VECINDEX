package com.ialexanderc.vecindex.modelo.habitante;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;


import java.util.Date;

public class Representante extends Usuario implements Parcelable {
    private int id_representante;
    private int id_estado;

    public Representante() {
        super();
    }

    public Representante(int id_usuario, String rol, String nombre, String correo, String contra, Date fecha_registro, int id_representante, int id_estado) {
        super(id_usuario, rol, nombre, correo, contra, fecha_registro);
        this.id_representante = id_representante;
        this.id_estado = id_estado;
    }

    protected Representante(Parcel in) {
        super(in);
        id_representante = in.readInt();
        id_estado = in.readInt();
    }

    public static final Creator<Representante> CREATOR = new Creator<Representante>() {
        @Override
        public Representante createFromParcel(Parcel in) {
            return new Representante(in);
        }

        @Override
        public Representante[] newArray(int size) {
            return new Representante[size];
        }
    };



    public int getId_representante() {
        return id_representante;
    }

    public void setId_representante(int id_representante) {
        this.id_representante = id_representante;
    }

    public int getId_estado() {
        return id_estado;
    }

    public void setId_estado(int id_estado) {
        this.id_estado = id_estado;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        escribirEn(dest);
        dest.writeInt(id_representante);
        dest.writeInt(id_estado);
    }
}
