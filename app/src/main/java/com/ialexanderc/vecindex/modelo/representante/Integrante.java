package com.ialexanderc.vecindex.modelo.representante;

import android.content.Context;

import com.google.gson.JsonObject;
import com.ialexanderc.vecindex.fragmentos.api.ApiVecindex;
import com.ialexanderc.vecindex.modelo.bd.IntegranteComunidadDAO;

import java.util.List;

import retrofit2.Callback;

public class Integrante {
    private int id_integrante;
    private int id_comunidad;
    private int id_habitante;
    private int id_estado;
    private boolean silenciado;
    private String fecha_solicitud;
    private String fecha_ingreso;
    private String estado;
    private String nombre;
    private String correo;

    public Integrante() {
    }

    public Integrante(int id_integrante, int id_comunidad, int id_habitante, int id_estado, boolean silenciado,
                      String fecha_solicitud, String fecha_ingreso, String estado, String nombre, String correo) {
        this.id_integrante = id_integrante;
        this.id_comunidad = id_comunidad;
        this.id_habitante = id_habitante;
        this.id_estado = id_estado;
        this.silenciado = silenciado;
        this.fecha_solicitud = fecha_solicitud;
        this.fecha_ingreso = fecha_ingreso;
        this.estado = estado;
        this.nombre = nombre;
        this.correo = correo;
    }

    public static void listar(String token, Callback<List<Integrante>> callback){
        ApiVecindex.getApi().integrantes("Bearer " + token).enqueue(callback);
    }

    public void eliminar(String token, Callback<JsonObject> callback){
        ApiVecindex.getApi().eliminarIntegrante("Bearer " + token, id_integrante).enqueue(callback);
    }

    public static void listarSolicitudes(String token, Callback<List<Integrante>> callback){
        ApiVecindex.getApi().solicitudesIngreso("Bearer " + token).enqueue(callback);
    }

    public void aceptar(String token, Callback<JsonObject> callback){
        ApiVecindex.getApi().aceptarSolicitud("Bearer " + token, id_integrante).enqueue(callback);
    }

    public void rechazar(String token, Callback<JsonObject> callback){
        ApiVecindex.getApi().rechazarSolicitud("Bearer " + token, id_integrante).enqueue(callback);
    }

    public static List<Integrante> obtenerLocales(Context context){
        IntegranteComunidadDAO dao = new IntegranteComunidadDAO(context);
        List<Integrante> integrantes = dao.obtener();
        dao.cerrar();
        return integrantes;
    }

    public static void reemplazarLocales(Context context, List<Integrante> integrantes){
        IntegranteComunidadDAO dao = new IntegranteComunidadDAO(context);
        dao.reemplazar(integrantes);
        dao.cerrar();
    }

    public void borrarLocal(Context context){
        IntegranteComunidadDAO dao = new IntegranteComunidadDAO(context);
        dao.borrar(id_integrante);
        dao.cerrar();
    }

    public int getId_integrante() { return id_integrante; }
    public int getId_comunidad() { return id_comunidad; }
    public int getId_habitante() { return id_habitante; }
    public int getId_estado() { return id_estado; }
    public boolean isSilenciado() { return silenciado; }
    public String getFecha_solicitud() { return fecha_solicitud; }
    public String getFecha_ingreso() { return fecha_ingreso; }
    public String getEstado() { return estado; }
    public String getNombre() { return nombre; }
    public String getCorreo() { return correo; }
}
