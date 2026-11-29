package com.ialexanderc.vecindex.modelo.general;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import com.ialexanderc.vecindex.fragmentos.api.ApiVecindex;
import com.ialexanderc.vecindex.modelo.utilidades.inicioHab.ItemsInicioHab;

import java.util.List;

import retrofit2.Callback;

public class Peticion implements ItemsInicioHab, Parcelable {
    private int id_peticion;
    private int id_comunidad;
    private int id_habitante;
    private int id_tipo_problema;
    private int id_estatus;
    private String titulo;
    private String descripcion;
    private String tipo_problema;
    private String estatus;
    private int total_apoyos;
    private boolean mi_apoyo;
    private boolean es_mia;
    private String ubicacion;
    private String detalle_ubicacion;
    private double latitud;
    private double longitud;
    private String fecha_creacion;
    private List<String> evidencia;

    public Peticion() {
    }

    public Peticion(String titulo, String descripcion, String ubicacion, String detalleUbicacion) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.ubicacion = ubicacion;
        this.detalle_ubicacion = detalleUbicacion;
    }

    public Peticion(int id_peticion, int id_comunidad, int id_habitante, int id_tipo_problema, int id_estatus, String titulo, String descripcion, String ubicacion, String detalle_ubicacion, double latitud, double longitud, String fecha_creacion, List<String> evidencia) {
        this.id_peticion = id_peticion;
        this.id_comunidad = id_comunidad;
        this.id_habitante = id_habitante;
        this.id_tipo_problema = id_tipo_problema;
        this.id_estatus = id_estatus;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.ubicacion = ubicacion;
        this.detalle_ubicacion = detalle_ubicacion;
        this.latitud = latitud;
        this.longitud = longitud;
        this.fecha_creacion = fecha_creacion;
        this.evidencia = evidencia;
    }

    public Peticion(int id_peticion, int id_comunidad, int id_estatus, String titulo, String descripcion, String tipo_problema, String estatus, int total_apoyos, boolean mi_apoyo, boolean es_mia, String fecha_creacion) {
        this.id_peticion = id_peticion;
        this.id_comunidad = id_comunidad;
        this.id_estatus = id_estatus;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.tipo_problema = tipo_problema;
        this.estatus = estatus;
        this.total_apoyos = total_apoyos;
        this.mi_apoyo = mi_apoyo;
        this.es_mia = es_mia;
        this.fecha_creacion = fecha_creacion;
    }

    protected Peticion(Parcel in) {
        id_peticion = in.readInt();
        id_comunidad = in.readInt();
        id_habitante = in.readInt();
        id_tipo_problema = in.readInt();
        id_estatus = in.readInt();
        titulo = in.readString();
        descripcion = in.readString();
        tipo_problema = in.readString();
        estatus = in.readString();
        total_apoyos = in.readInt();
        mi_apoyo = in.readInt() == 1;
        es_mia = in.readInt() == 1;
        ubicacion = in.readString();
        detalle_ubicacion = in.readString();
        latitud = in.readDouble();
        longitud = in.readDouble();
        fecha_creacion = in.readString();
        evidencia = in.createStringArrayList();
    }

    public static void listar(String token, int idComunidad, Callback<List<Peticion>> callback){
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
        dest.writeInt(id_peticion);
        dest.writeInt(id_comunidad);
        dest.writeInt(id_habitante);
        dest.writeInt(id_tipo_problema);
        dest.writeInt(id_estatus);
        dest.writeString(titulo);
        dest.writeString(descripcion);
        dest.writeString(tipo_problema);
        dest.writeString(estatus);
        dest.writeInt(total_apoyos);
        dest.writeInt(mi_apoyo ? 1 : 0);
        dest.writeInt(es_mia ? 1 : 0);
        dest.writeString(ubicacion);
        dest.writeString(detalle_ubicacion);
        dest.writeDouble(latitud);
        dest.writeDouble(longitud);
        dest.writeString(fecha_creacion);
        dest.writeStringList(evidencia);
    }

    public int getId_peticion() { return id_peticion; }
    public int getId_comunidad() { return id_comunidad; }
    public int getId_estatus() { return id_estatus; }
    public String getTitulo() { return titulo; }
    public String getDescripcion() { return descripcion; }
    public String getTipo_problema() { return tipo_problema; }
    public String getEstatus() { return estatus; }
    public int getTotal_apoyos() { return total_apoyos; }
    public boolean isMi_apoyo() { return mi_apoyo; }
    public boolean isEs_mia() { return es_mia; }
    public String getFecha_creacion() { return fecha_creacion; }

    public int getIdHabitante() { return id_habitante; }
    public void setIdHabitante(int idHabitante) { this.id_habitante = idHabitante; }

    public int getIdTipoProblema() { return id_tipo_problema; }
    public void setIdTipoProblema(int idTipoProblema) { this.id_tipo_problema = idTipoProblema; }

    public String getUbicacion() { return ubicacion; }
    public void setUbicacion(String ubicacion) { this.ubicacion = ubicacion; }

    public String getDetalleUbicacion() { return detalle_ubicacion; }
    public void setDetalleUbicacion(String detalleUbicacion) { this.detalle_ubicacion = detalleUbicacion; }

    public double getLatitud() { return latitud; }
    public void setLatitud(double latitud) { this.latitud = latitud; }

    public double getLongitud() { return longitud; }
    public void setLongitud(double longitud) { this.longitud = longitud; }

    public List<String> getEvidencia() { return evidencia; }
    public void setEvidencia(List<String> evidencia) { this.evidencia = evidencia; }

    public void setIdPeticion(int idPeticion) { this.id_peticion = idPeticion; }
    public void setIdComunidad(int idComunidad) { this.id_comunidad = idComunidad; }
    public void setIdEstatus(int idEstatus) { this.id_estatus = idEstatus; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public void setFechaCreacion(String fechaCreacion) { this.fecha_creacion = fechaCreacion; }

    @Override
    public int getTipoItem() { return PETICIONES; }

    @Override
    public String getFecha() { return fecha_creacion; }
}
