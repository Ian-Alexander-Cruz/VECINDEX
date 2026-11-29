package com.ialexanderc.vecindex.modelo.general;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import com.ialexanderc.vecindex.fragmentos.api.ApiVecindex;
import com.ialexanderc.vecindex.modelo.habitante.Membresia;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.List;

import retrofit2.Callback;

public class Comunidad {
    private int id_comunidad;
    private String nombre;
    private String descripcion;
    private String codigo;
    private String foto;
    private transient Bitmap imagen;

    public Comunidad() {
    }

    public static void listar(String token, Callback<List<Comunidad>> callback){
        ApiVecindex.getApi().listarComunidades("Bearer " + token).enqueue(callback);
    }

    public void solicitarIngreso(String token, Callback<Membresia> callback){
        ApiVecindex.getApi().solicitarIngreso("Bearer " + token, id_comunidad).enqueue(callback);
    }

    public Bitmap descargarFoto(){
        if(imagen != null || foto == null) return imagen;
        BitmapFactory.Options opciones = new BitmapFactory.Options();
        opciones.inSampleSize = 4;
        try(InputStream entrada = new URL(foto).openStream()){
            imagen = BitmapFactory.decodeStream(entrada, null, opciones);
        }catch (IOException e){
            imagen = null;
        }
        return imagen;
    }

    public int getId_comunidad() { return id_comunidad; }
    public void setId_comunidad(int id_comunidad) { this.id_comunidad = id_comunidad; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getFoto() {
        return foto;
    }

    public void setFoto(String foto) {
        this.foto = foto;
    }

    public Bitmap getImagen() {
        return imagen;
    }

    public void setImagen(Bitmap imagen) {
        this.imagen = imagen;
    }
}
