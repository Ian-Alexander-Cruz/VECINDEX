package com.ialexanderc.vecindex.modelo.general;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import com.ialexanderc.vecindex.fragmentos.api.ApiVecindex;
import com.ialexanderc.vecindex.modelo.utilidades.inicioHab.ItemsInicioHab;

import java.util.List;

import retrofit2.Callback;

public class Peticion implements ItemsInicioHab, Parcelable {

    private int idPeticion;
    private int idComunidad;
    private int idHabitante;
    private int idTipoProblema;
    private int idEstatus;
    private String titulo;
    private String descripcion;
    private String tipoProblema;
    private String estatus;
    private int totalApoyos;
    private boolean miApoyo;
    private boolean esMia;
    private String ubicacion;
    private String detalleUbicacion;
    private double latitud;
    private double longitud;
    private String fechaCreacion;
    private List<String> evidencia;

    public Peticion() {
    }

    public Peticion(String titulo, String descripcion, String ubicacion, String detalleUbicacion) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.ubicacion = ubicacion;
        this.detalleUbicacion = detalleUbicacion;
    }

    public Peticion(int idPeticion, int idComunidad, int idHabitante, int idTipoProblema, int idEstatus, String titulo, String descripcion, String ubicacion, String detalleUbicacion, double latitud, double longitud, String fechaCreacion, List<String> evidencia) {
        this.idPeticion = idPeticion;
        this.idComunidad = idComunidad;
        this.idHabitante = idHabitante;
        this.idTipoProblema = idTipoProblema;
        this.idEstatus = idEstatus;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.ubicacion = ubicacion;
        this.detalleUbicacion = detalleUbicacion;
        this.latitud = latitud;
        this.longitud = longitud;
        this.fechaCreacion = fechaCreacion;
        this.evidencia = evidencia;
    }

    protected Peticion(Parcel in) {
        idPeticion = in.readInt();
        idComunidad = in.readInt();
        idHabitante = in.readInt();
        idTipoProblema = in.readInt();
        idEstatus = in.readInt();
        titulo = in.readString();
        descripcion = in.readString();
        tipoProblema = in.readString();
        estatus = in.readString();
        totalApoyos = in.readInt();
        miApoyo = in.readInt() == 1;
        esMia = in.readInt() == 1;
        ubicacion = in.readString();
        detalleUbicacion = in.readString();
        latitud = in.readDouble();
        longitud = in.readDouble();
        fechaCreacion = in.readString();
        evidencia = in.createStringArrayList();
    }

    public static void listar(String token, int idComunidad, Callback<List<Peticion>> callback) {
        ApiVecindex.getApi().peticionesComunidad("Bearer " + token, idComunidad).enqueue(callback);
    }

    public static final Creator<Peticion> CREATOR = new Creator<Peticion>() {
        @Override
        public Peticion createFromParcel(Parcel in) {
            return new Peticion(in);
        }

        @Override
        public Peticion[] newArray(int size) {
            return new Peticion[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeInt(idPeticion);
        dest.writeInt(idComunidad);
        dest.writeInt(idHabitante);
        dest.writeInt(idTipoProblema);
        dest.writeInt(idEstatus);
        dest.writeString(titulo);
        dest.writeString(descripcion);
        dest.writeString(tipoProblema);
        dest.writeString(estatus);
        dest.writeInt(totalApoyos);
        dest.writeInt(miApoyo ? 1 : 0);
        dest.writeInt(esMia ? 1 : 0);
        dest.writeString(ubicacion);
        dest.writeString(detalleUbicacion);
        dest.writeDouble(latitud);
        dest.writeDouble(longitud);
        dest.writeString(fechaCreacion);
        dest.writeStringList(evidencia);
    }

    public int getIdPeticion() {
        return idPeticion;
    }

    public void setIdPeticion(int idPeticion) {
        this.idPeticion = idPeticion;
    }

    public int getIdComunidad() {
        return idComunidad;
    }

    public void setIdComunidad(int idComunidad) {
        this.idComunidad = idComunidad;
    }

    public int getIdHabitante() {
        return idHabitante;
    }

    public void setIdHabitante(int idHabitante) {
        this.idHabitante = idHabitante;
    }

    public int getIdTipoProblema() {
        return idTipoProblema;
    }

    public void setIdTipoProblema(int idTipoProblema) {
        this.idTipoProblema = idTipoProblema;
    }

    public int getIdEstatus() {
        return idEstatus;
    }

    public void setIdEstatus(int idEstatus) {
        this.idEstatus = idEstatus;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public String getDetalleUbicacion() {
        return detalleUbicacion;
    }

    public void setDetalleUbicacion(String detalleUbicacion) {
        this.detalleUbicacion = detalleUbicacion;
    }

    public double getLatitud() {
        return latitud;
    }

    public void setLatitud(double latitud) {
        this.latitud = latitud;
    }

    public double getLongitud() {
        return longitud;
    }

    public void setLongitud(double longitud) {
        this.longitud = longitud;
    }

    public String getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(String fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public List<String> getEvidencia() {
        return evidencia;
    }

    public void setEvidencia(List<String> evidencia) {
        this.evidencia = evidencia;
    }

    // Getters que usa el adapter de la API (mismos datos, nombre en snake_case)
    public int getId_peticion() { return idPeticion; }
    public int getId_comunidad() { return idComunidad; }
    public int getId_estatus() { return idEstatus; }
    public String getTipo_problema() { return tipoProblema; }
    public String getEstatus() { return estatus; }
    public int getTotal_apoyos() { return totalApoyos; }
    public boolean isMi_apoyo() { return miApoyo; }
    public boolean isEs_mia() { return esMia; }
    public String getFecha_creacion() { return fechaCreacion; }

    @Override
    public int getTipoItem() {
        return PETICIONES;
    }

    @Override
    public String getFecha() {
        return fechaCreacion;
    }
}
