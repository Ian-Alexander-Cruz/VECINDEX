package com.ialexanderc.vecindex.modelo.general;

import android.content.Context;
import android.graphics.Bitmap;

import com.ialexanderc.vecindex.fragmentos.api.ApiVecindex;
import com.ialexanderc.vecindex.modelo.bd.PublicacionDAO;
import com.ialexanderc.vecindex.modelo.utilidades.inicioHab.ItemsInicioHab;

import java.util.List;

import retrofit2.Callback;

public class Publicacion implements ItemsInicioHab {
    private int id_publicacion;
    private int id_comunidad;
    private String titulo;
    private String descripcion;
    private String imagen;
    private String fecha_publicacion;
    private transient Bitmap bitmap;

    public Publicacion() {
    }

    public Publicacion(int id_publicacion, int id_comunidad, String titulo, String descripcion, String imagen, String fecha_publicacion) {
        this.id_publicacion = id_publicacion;
        this.id_comunidad = id_comunidad;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.imagen = imagen;
        this.fecha_publicacion = fecha_publicacion;
    }

    public static void listar(String token, int idComunidad, Callback<List<Publicacion>> callback){
        ApiVecindex.getApi().publicacionesComunidad("Bearer " + token, idComunidad).enqueue(callback);
    }

    public static void listarMias(String token, Callback<List<Publicacion>> callback){
        ApiVecindex.getApi().misPublicaciones("Bearer " + token).enqueue(callback);
    }

    public Bitmap descargarImagen(){
        if(bitmap == null) bitmap = ApiVecindex.descargarImagen(imagen, 2);
        return bitmap;
    }

    public static List<Publicacion> obtenerLocales(Context context, int idComunidad ){
        PublicacionDAO publicacionDAO = new PublicacionDAO(context);
        List<Publicacion> publicaciones = publicacionDAO.obtener(idComunidad);
        publicacionDAO.cerrar();
        return publicaciones;
    }

    public static void reemplazarLocales(Context context, int idComunidad, List<Publicacion> publicaciones){
        PublicacionDAO publicacionDAO = new PublicacionDAO(context);
        publicacionDAO.reemplazar(idComunidad, publicaciones);
        publicacionDAO.cerrar();
    }

    public Bitmap getBitmap(){return bitmap;}

    public int getId_publicacion() { return id_publicacion; }
    public int getId_comunidad() { return id_comunidad; }
    public String getTitulo() { return titulo; }
    public String getDescripcion() { return descripcion; }
    public String getImagen() { return imagen; }
    public String getFecha_publicacion() { return fecha_publicacion; }

    @Override
    public int getTipoItem() { return PUBLICACIONES; }

    @Override
    public String getFecha() { return fecha_publicacion; }
}
