package com.ialexanderc.vecindex.modelo.general;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * Datos comunes a todos los roles.
 *
 * Los campos coinciden con el objeto "usuario" que devuelve el API:
 * id_usuario, id_rol, rol, nombre, correo, id_estado y fecha_registro.
 * La contraseña NO vive aquí: el API nunca la devuelve y solo viaja en el
 * cuerpo de las peticiones (LoginRequest / PerfilRequest).
 *
 * Es abstracta, así que no tiene CREATOR: para mandar un usuario por Intent
 * usa directamente Habitante o Representante, que sí lo tienen.
 */
public abstract class Usuario implements Parcelable {

    private int idUsuario;
    private int idRol;

    /** 1 NORMAL, 2 BANEADO, 3 PENDIENTE, 4 SUSPENDIDO, 5 ELIMINADO, 6 RECHAZADO. */
    private Integer idEstado;

    private String rol;
    private String nombre;
    private String correo;
    private String fechaRegistro;

    /** Configuración local de la app (no viene del API). */
    private Configuracion config;

    /** Comunidad activa: la del representante o la membresía NORMAL del habitante. */
    private Comunidad comunidad;

    public Usuario() {
    }

    public Usuario(String nombre, String correo, Configuracion config, Comunidad comunidad) {
        this.nombre = nombre;
        this.correo = correo;
        this.config = config;
        this.comunidad = comunidad;
    }

    protected Usuario(Parcel in) {
        idUsuario = in.readInt();
        idRol = in.readInt();
        idEstado = leerEntero(in);
        rol = in.readString();
        nombre = in.readString();
        correo = in.readString();
        fechaRegistro = in.readString();
        config = in.readParcelable(Configuracion.class.getClassLoader());
        comunidad = in.readParcelable(Comunidad.class.getClassLoader());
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

    public Integer getIdEstado() {
        return idEstado;
    }

    public void setIdEstado(Integer idEstado) {
        this.idEstado = idEstado;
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

    public String getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(String fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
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

    /** true solo cuando la cuenta está en estado 1 (NORMAL). */
    public boolean cuentaNormal() {
        return idEstado != null && idEstado == 1;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(idUsuario);
        dest.writeInt(idRol);
        escribirEntero(dest, idEstado);
        dest.writeString(rol);
        dest.writeString(nombre);
        dest.writeString(correo);
        dest.writeString(fechaRegistro);
        dest.writeParcelable(config, flags);
        dest.writeParcelable(comunidad, flags);
    }

    /** Los enteros que el API puede mandar en null se guardan como -1. */
    protected static void escribirEntero(Parcel dest, Integer valor) {
        dest.writeInt(valor == null ? -1 : valor);
    }

    protected static Integer leerEntero(Parcel in) {
        int valor = in.readInt();
        return valor < 0 ? null : valor;
    }
}
