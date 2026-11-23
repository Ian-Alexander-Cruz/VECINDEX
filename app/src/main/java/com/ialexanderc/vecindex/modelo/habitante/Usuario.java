package com.ialexanderc.vecindex.modelo.habitante;

import android.os.Parcel;

import com.google.gson.JsonObject;
import com.google.gson.annotations.SerializedName;
import com.ialexanderc.vecindex.fragmentos.api.ApiVecindex;

import java.util.Date;

import retrofit2.Callback;

public class Usuario {
    private int id_usuario;
    private String rol;
    private String nombre;
    private String correo;
    @SerializedName("contrasena")
    private String contra;
    private Date fecha_registro;


    public Usuario() {
    }

    public Usuario(int id_usuario, String rol, String nombre, String correo, String contra, Date fecha_registro) {
        this.id_usuario = id_usuario;
        this.rol = rol;
        this.nombre = nombre;
        this.correo = correo;
        this.contra = contra;
        this.fecha_registro = fecha_registro;
    }

    public void iniciarSesion(Callback<JsonObject> callback){
        ApiVecindex.getApi().login(this).enqueue(callback);
    }

    protected Usuario(Parcel in) {
        id_usuario = in.readInt();
        rol = in.readString();
        nombre = in.readString();
        correo = in.readString();
        contra = in.readString();
        long f = in.readLong();
        fecha_registro = f == -1 ? null : new Date(f);
    }

    protected void escribirEn(Parcel dest) {
        dest.writeInt(id_usuario);
        dest.writeString(rol);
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

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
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
