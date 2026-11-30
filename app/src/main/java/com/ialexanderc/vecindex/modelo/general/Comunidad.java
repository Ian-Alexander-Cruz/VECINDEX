package com.ialexanderc.vecindex.modelo.general;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import com.google.gson.JsonObject;
import com.ialexanderc.vecindex.fragmentos.api.ApiVecindex;
import com.ialexanderc.vecindex.modelo.bd.ComunidadDAO;
import com.ialexanderc.vecindex.modelo.habitante.Membresia;
import com.ialexanderc.vecindex.modelo.utilidades.inicioHab.ItemsInicioHab;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.List;

import retrofit2.Callback;

public class Comunidad implements ItemsInicioHab {
    private int id_comunidad;
    private String nombre;
    private String descripcion;
    private String codigo;
    private String foto;
    private transient Bitmap imagen;
    private int maximo_habitantes;
    private int id_estado;
    private String estado;

    public static void obtener(String token, int idComunidad, Callback<Comunidad> callback){
        ApiVecindex.getApi().obtenerComunidad("Bearer " + token, idComunidad).enqueue(callback);
    }

    public Comunidad() {
    }

    public Comunidad(int id_comunidad, String nombre, String descripcion, String codigo, String foto, Bitmap imagen, int maximo_habitantes) {
        this.id_comunidad = id_comunidad;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.codigo = codigo;
        this.foto = foto;
        this.imagen = imagen;
        this.maximo_habitantes = maximo_habitantes;
    }

    public static void listar(String token, Callback<List<Comunidad>> callback){
        ApiVecindex.getApi().listarComunidades("Bearer " + token).enqueue(callback);
    }

    public static void obtenerMapa(String token, int idComunidad, Callback<JsonObject> callback){
        ApiVecindex.getApi().mapaComunidad("Bearer " + token, idComunidad).enqueue(callback);
    }

    public static Comunidad obtenerLocal(Context context, int idComunidad){
        ComunidadDAO comunidadDAO = new ComunidadDAO(context);
        Comunidad comunidad = comunidadDAO.obtener(idComunidad);
        comunidadDAO.cerrar();
        return comunidad;
    }

    public void guardarLocal(Context context){
        ComunidadDAO comunidadDAO = new ComunidadDAO(context);
        comunidadDAO.reemplazar(this);
        comunidadDAO.cerrar();
    }

    public int getMaximo_habitantes() { return maximo_habitantes; }
    public int getId_estado() { return id_estado; }
    public String getEstado() { return estado; }

    @Override
    public int getTipoItem() { return COMUNIDAD; }

    @Override
    public String getFecha() { return null; }

    public void solicitarIngreso(String token, Callback<Membresia> callback){
        ApiVecindex.getApi().solicitarIngreso("Bearer " + token, id_comunidad).enqueue(callback);
    }

    public Bitmap descargarFoto(){
        if(imagen == null) imagen = ApiVecindex.descargarImagen(foto, 4);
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
