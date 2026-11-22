package com.ialexanderc.vecindex.modelo.habitante;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;

import java.util.Date;

public class Usuario {
    private int id_usuario;
    private int id_rol;
    private String nombre;
    private String correo;
    @SerializedName("contrasena")
    private String contra;
    private Date fecha_registro;


    public Usuario() {
    }

    public Usuario(int id_usuario, int id_rol, String nombre, String correo, String contra, Date fecha_registro) {
        this.id_usuario = id_usuario;
        this.id_rol = id_rol;
        this.nombre = nombre;
        this.correo = correo;
        this.contra = contra;
        this.fecha_registro = fecha_registro;
    }

    protected Usuario(Parcel in) {
        id_usuario = in.readInt();
        id_rol = in.readInt();
        nombre = in.readString();
        correo = in.readString();
        contra = in.readString();
        long f = in.readLong();
        fecha_registro = f == -1 ? null : new Date(f);
    }

    protected void escribirEn(Parcel dest) {
        dest.writeInt(id_usuario);
        dest.writeInt(id_rol);
        dest.writeString(nombre);
        dest.writeString(correo);
        dest.writeString(contra);
        dest.writeLong(fecha_registro == null ? -1 : fecha_registro.getTime());
    }

    public int getId_usuario() {
        return id_usuario;
    }

    public void setId_usuario(int id_usuario) {
        this.id_usuario = id_usuario;
    }

    public int getId_rol() {
        return id_rol;
    }

    public void setId_rol(int id_rol) {
        this.id_rol = id_rol;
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

    public Date getFecha_registro() {
        return fecha_registro;
    }

    public void setFecha_registro(Date fecha_registro) {
        this.fecha_registro = fecha_registro;
    }
}
