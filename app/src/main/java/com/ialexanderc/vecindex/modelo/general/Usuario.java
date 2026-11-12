package com.ialexanderc.vecindex.modelo.general;

import android.os.Parcel;
import android.os.Parcelable;

public abstract class Usuario implements Parcelable {
    String nombre;
    String correo;
    String contra;
    Configuracion config;

    Comunidad comunidad;

    int idUsuario;
    int idRol;
    int idEstado;
    String rol;

    public Usuario() {

    }

    public Usuario(String nombre, String correo, String contra, Configuracion config, Comunidad comunidad) {
        this.nombre = nombre;
        this.correo = correo;
        this.contra = contra;
        this.config = config;
        this.comunidad = comunidad;
    }

    protected Usuario(Parcel in) {
        nombre = in.readString();
        correo = in.readString();
        contra = in.readString();
        config = (Configuracion) in.readParcelable(Configuracion.class.getClassLoader());
        comunidad = (Comunidad) in.readParcelable(Comunidad.class.getClassLoader());
        idUsuario = in.readInt();
        idRol = in.readInt();
        idEstado = in.readInt();
        rol = in.readString();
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

    public Configuracion getConfig() {
        return config;
    }

    public void setConfig(Configuracion config) {
        this.config = config;
    }

    public Comunidad getComunidad() {
        return comunidad;
    }

    public void setComunidad(Comunidad comunidad) {
        this.comunidad = comunidad;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public int getIdRol() {
        return idRol;
    }

    public void setIdRol(int idRol) {
        this.idRol = idRol;
    }

    public int getIdEstado() {
        return idEstado;
    }

    public void setIdEstado(int idEstado) {
        this.idEstado = idEstado;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(nombre);
        dest.writeString(correo);
        dest.writeString(contra);
        dest.writeParcelable(config, flags);
        dest.writeParcelable(comunidad, flags);
        dest.writeInt(idUsuario);
        dest.writeInt(idRol);
        dest.writeInt(idEstado);
        dest.writeString(rol);
    }

    // TODO: Usuario es abstracta, por eso no tiene CREATOR propio. Para enviar un Usuario
    //       por Intent sin conocer su subtipo haria falta escribir una etiqueta de tipo
    //       (habitante/representante) y leerla aqui antes de construir la subclase.
}
