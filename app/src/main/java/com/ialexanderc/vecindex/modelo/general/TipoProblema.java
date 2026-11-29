package com.ialexanderc.vecindex.modelo.general;

import com.ialexanderc.vecindex.fragmentos.api.ApiVecindex;

import java.util.List;

import retrofit2.Callback;

public class TipoProblema {
    private int id_tipo_problema;
    private String nombre;

    public TipoProblema() {
    }

    public static void listar(String token, Callback<List<TipoProblema>> callback){
        ApiVecindex.getApi().tiposProblema("Bearer " + token).enqueue(callback);
    }

    public int getId_tipo_problema() { return id_tipo_problema; }
    public String getNombre() { return nombre; }

    @Override
    public String toString() { return nombre; }
}
