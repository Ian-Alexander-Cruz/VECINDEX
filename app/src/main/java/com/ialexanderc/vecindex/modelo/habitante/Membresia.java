package com.ialexanderc.vecindex.modelo.habitante;

import android.content.Context;

import com.google.gson.JsonObject;
import com.ialexanderc.vecindex.fragmentos.api.ApiVecindex;
import com.ialexanderc.vecindex.modelo.bd.IntegranteDAO;
import com.ialexanderc.vecindex.modelo.utilidades.membresias.ItemInicio;

import java.util.List;

import retrofit2.Callback;

public class Membresia implements ItemInicio {
    private int id_integrante;
    private int id_estado;
    private int id_comunidad;
    private boolean silenciado;
    private String fecha_solicitud;
    private String estado;
    private String comunidad;

    public Membresia() {
    }

    public Membresia(int id_integrante, int id_estado, int id_comunidad, boolean silenciado, String fecha_solicitud, String estado, String comunidad) {
        this.id_integrante = id_integrante;
        this.id_estado = id_estado;
        this.id_comunidad = id_comunidad;
        this.silenciado = silenciado;
        this.fecha_solicitud = fecha_solicitud;
        this.estado = estado;
        this.comunidad = comunidad;
    }

    public static List<Membresia> obtenerLocales(Context context){
        IntegranteDAO integranteDAO = new IntegranteDAO(context);
        List<Membresia> membresias = integranteDAO.obtenerMembresias();
        integranteDAO.cerrar();
        return membresias;
    }

    public static List<Membresia> obtenerSolicitudesLocales(Context context){
        IntegranteDAO integranteDAO = new IntegranteDAO(context);
        List<Membresia> solicitudes = integranteDAO.obtenerSolicitudes();
        integranteDAO.cerrar();
        return solicitudes;
    }

    public void guardarLocal(Context context){
        IntegranteDAO integranteDAO = new IntegranteDAO(context);
        integranteDAO.guardar(this);
        integranteDAO.cerrar();
    }

    public String getFechaCorta() {
        if (fecha_solicitud == null || fecha_solicitud.length() < 10) return "";
        String[] partes = fecha_solicitud.substring(0, 10).split("-");
        return partes[2] + "/" + partes[1] + "/" + partes[0];
    }

    public void borrarSolicitud(String token, Callback<JsonObject> callback){
        ApiVecindex.getApi().salirDeComunidad("Bearer " + token, id_comunidad).enqueue(callback);
    }

    public void borrarLocal(Context context){
        IntegranteDAO integranteDAO = new IntegranteDAO(context);
        integranteDAO.borrar(id_integrante);
        integranteDAO.cerrar();
    }

    public boolean esPendiente(){
        return id_estado == 3;
    }

    public int getId_integrante() {
        return id_integrante;
    }

    public void setId_integrante(int id_integrante) {
        this.id_integrante = id_integrante;
    }

    public int getId_estado() {
        return id_estado;
    }

    public void setId_estado(int id_estado) {
        this.id_estado = id_estado;
    }

    public int getId_comunidad() {
        return id_comunidad;
    }

    public void setId_comunidad(int id_comunidad) {
        this.id_comunidad = id_comunidad;
    }

    public boolean isSilenciado() {
        return silenciado;
    }

    public void setSilenciado(boolean silenciado) {
        this.silenciado = silenciado;
    }

    public String getFecha_solicitud() {
        return fecha_solicitud;
    }

    public void setFecha_solicitud(String fecha_solicitud) {
        this.fecha_solicitud = fecha_solicitud;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getComunidad() {
        return comunidad;
    }

    public void setComunidad(String comunidad) {
        this.comunidad = comunidad;
    }

    @Override
    public int gettipoItem() {
        return id_estado == 1 ? TIPO_COMUNIDAD : TIPO_SOLICITUD;
    }
}
