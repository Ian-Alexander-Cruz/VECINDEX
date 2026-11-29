package com.ialexanderc.vecindex.modelo.general;

import com.ialexanderc.vecindex.fragmentos.api.ApiVecindex;
import com.ialexanderc.vecindex.modelo.habitante.Membresia;

import java.util.List;

import retrofit2.Callback;

public class Comunidad {
    private int id_comunidad;
    private String nombre;
    private String descripcion;
    private String codigo;

    public Comunidad() {
    }

    public static void listar(String token, Callback<List<Comunidad>> callback){
        ApiVecindex.getApi().listarComunidades("Bearer " + token).enqueue(callback);
    }

    public void solicitarIngreso(String token, Callback<Membresia> callback){
        ApiVecindex.getApi().solicitarIngreso("Bearer " + token, id_comunidad).enqueue(callback);
    }

    public int getId_comunidad() { return id_comunidad; }
    public void setId_comunidad(int id_comunidad) { this.id_comunidad = id_comunidad; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
}
