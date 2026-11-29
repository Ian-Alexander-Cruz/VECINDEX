package com.ialexanderc.vecindex.modelo.general;

import android.content.Context;

import com.google.gson.JsonObject;
import com.ialexanderc.vecindex.fragmentos.api.ApiVecindex;
import com.ialexanderc.vecindex.modelo.bd.PeticionDAO;
import com.ialexanderc.vecindex.modelo.utilidades.inicioHab.ItemsInicioHab;

import java.util.List;

import retrofit2.Callback;

public class Peticion implements ItemsInicioHab {
    private int id_peticion;
    private int id_comunidad;
    private int id_estatus;
    private String titulo;
    private String descripcion;
    private String tipo_problema;
    private String estatus;
    private int total_apoyos;
    private boolean mi_apoyo;
    private boolean es_mia;
    private String fecha_creacion;
    private int id_habitante;
    private int id_tipo_problema;
    private String ubicacion;
    private String detalle_ubicacion;
    private Double latitud;
    private Double longitud;
    private String autor;
    private List<Evidencia> evidencias;

    public Peticion() {
    }

    public Peticion(int id_peticion, int id_comunidad, int id_habitante, int id_tipo_problema, int id_estatus,
                    String titulo, String descripcion, String tipo_problema, String estatus,
                    String ubicacion, String detalle_ubicacion, Double latitud, Double longitud, String autor,
                    int total_apoyos, boolean mi_apoyo, boolean es_mia, String fecha_creacion) {
        this.id_peticion = id_peticion;
        this.id_comunidad = id_comunidad;
        this.id_habitante = id_habitante;
        this.id_tipo_problema = id_tipo_problema;
        this.id_estatus = id_estatus;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.tipo_problema = tipo_problema;
        this.estatus = estatus;
        this.ubicacion = ubicacion;
        this.detalle_ubicacion = detalle_ubicacion;
        this.latitud = latitud;
        this.longitud = longitud;
        this.autor = autor;
        this.total_apoyos = total_apoyos;
        this.mi_apoyo = mi_apoyo;
        this.es_mia = es_mia;
        this.fecha_creacion = fecha_creacion;
    }

    public static void listar(String token, int idComunidad, Callback<List<Peticion>> callback){
        ApiVecindex.getApi().peticionesComunidad("Bearer " + token, idComunidad).enqueue(callback);
    }

    public static List<Peticion> obtenerLocales(Context context, int idComunidad){
        PeticionDAO peticionDAO = new PeticionDAO(context);
        List<Peticion> peticiones = peticionDAO.obtener(idComunidad);
        peticionDAO.cerrar();
        return peticiones;
    }

    public static void reemplazarLocales(Context context, int idComunidad, List<Peticion> peticiones) {
        PeticionDAO peticionDAO = new PeticionDAO(context);
        peticionDAO.reemplazar(idComunidad, peticiones);
        peticionDAO.cerrar();
    }

    public void apoyar(String token, Callback<Peticion> callback){
        ApiVecindex.getApi().apoyarPeticion("Bearer " + token, id_peticion).enqueue(callback);
    }

    public void quitarApoyo(String token, Callback<Peticion> callback){
        ApiVecindex.getApi().quitarApoyoPeticion("Bearer " + token, id_peticion).enqueue(callback);
    }

    public void eliminar(String token, Callback<JsonObject> callback){
        ApiVecindex.getApi().eliminarPeticion("Bearer " + token, id_peticion).enqueue(callback);
    }

    public void guardarLocal(Context context){
        PeticionDAO peticionDAO = new PeticionDAO(context);
        peticionDAO.guardar(this);
        peticionDAO.cerrar();
    }

    public void borrarLocal(Context context){
        PeticionDAO peticionDAO = new PeticionDAO(context);
        peticionDAO.borrar(id_peticion);
        peticionDAO.cerrar();
    }

    public boolean tieneUbicacion(){ return latitud != null && longitud != null; }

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
    public int getId_habitante() { return id_habitante; }
    public int getId_tipo_problema() { return id_tipo_problema; }
    public String getUbicacion() { return ubicacion; }
    public String getDetalle_ubicacion() { return detalle_ubicacion; }
    public Double getLatitud() { return latitud; }
    public Double getLongitud() { return longitud; }
    public String getAutor() { return autor; }
    public List<Evidencia> getEvidencias() { return evidencias; }

    @Override
    public int getTipoItem() { return PETICIONES; }

    @Override
    public String getFecha() { return fecha_creacion; }
}
