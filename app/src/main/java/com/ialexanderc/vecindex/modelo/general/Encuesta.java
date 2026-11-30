package com.ialexanderc.vecindex.modelo.general;

import static com.ialexanderc.vecindex.modelo.utilidades.inicioHab.ItemsInicioHab.ENCUESTAS;

import android.content.Context;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.ialexanderc.vecindex.fragmentos.api.ApiVecindex;
import com.ialexanderc.vecindex.modelo.bd.EncuestaDAO;
import com.ialexanderc.vecindex.modelo.utilidades.inicioHab.ItemsInicioHab;

import java.util.List;

import retrofit2.Callback;

public class Encuesta implements ItemsInicioHab {
    private int id_encuesta;
    private int id_comunidad;
    private String titulo;
    private String fecha_creacion;
    private String fecha_cierre;
    private boolean abierta;
    private int total_votos;
    private Integer mi_voto;
    private List<OpcionEncuesta> opciones;

    public Encuesta() {
    }

    public Encuesta(int id_encuesta, int id_comunidad, String titulo, String fecha_creacion, String fecha_cierre, boolean abierta, int total_votos, Integer mi_voto, List<OpcionEncuesta> opciones) {
        this.id_encuesta = id_encuesta;
        this.id_comunidad = id_comunidad;
        this.titulo = titulo;
        this.fecha_creacion = fecha_creacion;
        this.fecha_cierre = fecha_cierre;
        this.abierta = abierta;
        this.total_votos = total_votos;
        this.mi_voto = mi_voto;
        this.opciones = opciones;
    }

    public static void listar(String token, int idComunidad, Callback<List<Encuesta>> callback){
        ApiVecindex.getApi().encuestasComunidad("Bearer " + token, idComunidad).enqueue(callback);
    }

    public static void listarMias(String token, Callback<List<Encuesta>> callback){
        ApiVecindex.getApi().misEncuestas("Bearer " + token).enqueue(callback);
    }

    public static void crear(String token, String titulo, List<String> opciones, String fechaCierre, Callback<Encuesta> callback){
        JsonObject cuerpo = new JsonObject();
        cuerpo.addProperty("titulo", titulo);
        JsonArray arreglo = new JsonArray();
        for(String opcion : opciones) arreglo.add(opcion);
        cuerpo.add("opciones", arreglo);
        if(fechaCierre != null) cuerpo.addProperty("fechaCierre", fechaCierre);
        ApiVecindex.getApi().crearEncuesta("Bearer " + token, cuerpo).enqueue(callback);
    }

    public static List<Encuesta> obtenerLocales(Context context, int idComunidad){
        EncuestaDAO encuestaDAO = new EncuestaDAO(context);
        List<Encuesta> encuestas = encuestaDAO.obtener(idComunidad);
        encuestaDAO.cerrar();
        return encuestas;
    }

    public static void reemplazarLocales(Context context, int idComunidad, List<Encuesta> encuestas){
        EncuestaDAO encuestaDAO = new EncuestaDAO(context);
        encuestaDAO.reemplazar(idComunidad, encuestas);
        encuestaDAO.cerrar();
    }

    public void votar(String token, int idOpcion, Callback<Encuesta> callback){
        JsonObject cuerpo = new JsonObject();
        cuerpo.addProperty("idOpcion", idOpcion);
        ApiVecindex.getApi().votarEncuesta("Bearer " + token, id_encuesta, cuerpo).enqueue(callback);
    }

    public void quitarVoto(String token, Callback<Encuesta> callback){
        ApiVecindex.getApi().quitarVotoEncuesta("Bearer " + token, id_encuesta).enqueue(callback);
    }

    public void guardarLocal(Context context){
        EncuestaDAO encuestaDAO = new EncuestaDAO(context);
        encuestaDAO.guardar(this);
        encuestaDAO.cerrar();
    }

    public int getId_encuesta() { return id_encuesta; }
    public int getId_comunidad() { return id_comunidad; }
    public String getTitulo() { return titulo; }
    public String getFecha_creacion() { return fecha_creacion; }
    public String getFecha_cierre() { return fecha_cierre; }
    public boolean isAbierta() { return abierta; }
    public int getTotal_votos() { return total_votos; }
    public Integer getMi_voto() { return mi_voto; }
    public List<OpcionEncuesta> getOpciones() { return opciones; }

    @Override
    public int getTipoItem() { return ENCUESTAS; }

    @Override
    public String getFecha() { return fecha_creacion; }
}
