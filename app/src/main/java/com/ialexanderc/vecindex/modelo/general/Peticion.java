package com.ialexanderc.vecindex.modelo.general;

import com.ialexanderc.vecindex.fragmentos.api.ApiVecindex;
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

    public Peticion() {
    }

    public static void listar(String token, int idComunidad, Callback<List<Peticion>> callback){
        ApiVecindex.getApi().peticionesComunidad("Bearer " + token, idComunidad).enqueue(callback);
    }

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

    @Override
    public int getTipoItem() { return PETICIONES; }

    @Override
    public String getFecha() { return fecha_creacion; }
}
