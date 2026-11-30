package com.ialexanderc.vecindex.modelo.general;

import android.content.Context;

import com.google.gson.JsonObject;
import com.ialexanderc.vecindex.fragmentos.api.ApiVecindex;
import com.ialexanderc.vecindex.modelo.bd.EventoDAO;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

import retrofit2.Callback;

public class Evento {

    private int id_evento;
    private int id_comunidad;
    private int id_tipo_evento;
    private String titulo;
    private String descripcion;
    private String fecha_evento;
    private String fecha_creacion;
    private String tipo_evento;


    public Evento() {
    }

    public Evento(int idComunidad, int idTipoEvento, String titulo, String descripcion, String fechaEvento) {
        this.id_comunidad = idComunidad;
        this.id_tipo_evento = idTipoEvento;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.fecha_evento = fechaEvento;
    }

    public Evento(int id_evento, int id_comunidad, int id_tipo_evento, String titulo, String descripcion,
                  String fecha_evento, String fecha_creacion, String tipo_evento) {
        this.id_evento = id_evento;
        this.id_comunidad = id_comunidad;
        this.id_tipo_evento = id_tipo_evento;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.fecha_evento = fecha_evento;
        this.fecha_creacion = fecha_creacion;
        this.tipo_evento = tipo_evento;
    }

    public static void listar(String token, int idComunidad, Callback<List<Evento>> callback){
        ApiVecindex.getApi().eventosComunidad("Bearer " + token, idComunidad).enqueue(callback);
    }

    public static void listarMios(String token, Callback<List<Evento>> callback){
        ApiVecindex.getApi().misEventos("Bearer " + token).enqueue(callback);
    }

    public static void crear(String token, int idTipoEvento, String titulo, String descripcion, String fechaEvento, Callback<Evento> callback){
        JsonObject cuerpo = new JsonObject();
        cuerpo.addProperty("idTipoEvento", idTipoEvento);
        cuerpo.addProperty("titulo", titulo);
        cuerpo.addProperty("descripcion", descripcion);
        cuerpo.addProperty("fechaEvento", fechaEvento);
        ApiVecindex.getApi().crearEvento("Bearer " + token, cuerpo).enqueue(callback);
    }

    public static List<Evento> obtenerLocales(Context context, int idComunidad){
        EventoDAO eventoDAO = new EventoDAO(context);
        List<Evento> eventos = eventoDAO.obtener(idComunidad);
        eventoDAO.cerrar();
        return eventos;
    }

    public static void reemplazarLocales(Context context, int idComunidad, List<Evento> eventos){
        EventoDAO eventoDAO = new EventoDAO(context);
        eventoDAO.reemplazar(idComunidad, eventos);
        eventoDAO.cerrar();
    }

    public String getFechaTexto(){
        if(fecha_evento == null) return "";
        try {
            return OffsetDateTime.parse(fecha_evento)
                    .atZoneSameInstant(ZoneId.systemDefault())
                    .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        } catch (DateTimeParseException e) {
            return fecha_evento;
        }
    }

    public int getIdEvento() { return id_evento; }
    public void setIdEvento(int idEvento) { this.id_evento = idEvento; }

    public int getIdComunidad() { return id_comunidad; }
    public void setIdComunidad(int idComunidad) { this.id_comunidad = idComunidad; }

    public int getIdTipoEvento() { return id_tipo_evento; }
    public void setIdTipoEvento(int idTipoEvento) { this.id_tipo_evento = idTipoEvento; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getFechaEvento() { return fecha_evento; }
    public void setFechaEvento(String fechaEvento) { this.fecha_evento = fechaEvento; }

    public String getFechaCreacion() { return fecha_creacion; }
    public void setFechaCreacion(String fechaCreacion) { this.fecha_creacion = fechaCreacion; }

    public String getTipoEvento() { return tipo_evento; }
}