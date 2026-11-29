package com.ialexanderc.vecindex.modelo.general;

import android.graphics.Bitmap;

import com.ialexanderc.vecindex.fragmentos.api.ApiVecindex;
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

    // Se usa al crear una publicacion desde el formulario (todavia no tiene id_publicacion)
    public Publicacion(int idComunidad, String titulo, String descripcion, String imagen, String fechaCreacion) {
        this.id_comunidad = idComunidad;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.imagen = imagen;
        this.fecha_publicacion = fechaCreacion;
    }

    public static void listar(String token, int idComunidad, Callback<List<Publicacion>> callback){
        ApiVecindex.getApi().publicacionesComunidad("Bearer " + token, idComunidad).enqueue(callback);
    }

    public Bitmap descargarImagen(){
        if(bitmap == null) bitmap = ApiVecindex.descargarImagen(imagen, 2);
        return bitmap;
    }

    public Bitmap getBitmap(){return bitmap;}

    public int getId_publicacion() { return id_publicacion; }
    public int getId_comunidad() { return id_comunidad; }
    public String getTitulo() { return titulo; }
    public String getDescripcion() { return descripcion; }
    public String getImagen() { return imagen; }
    public String getFecha_publicacion() { return fecha_publicacion; }

    public void setIdPublicacion(int idPublicacion) { this.id_publicacion = idPublicacion; }
    public void setIdComunidad(int idComunidad) { this.id_comunidad = idComunidad; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public void setImagen(String imagen) { this.imagen = imagen; }
    public String getFechaCreacion() { return fecha_publicacion; }
    public void setFechaCreacion(String fechaCreacion) { this.fecha_publicacion = fechaCreacion; }

    @Override
    public int getTipoItem() { return PUBLICACIONES; }

    @Override
    public String getFecha() { return fecha_publicacion; }
}
