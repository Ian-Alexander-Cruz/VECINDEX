package com.ialexanderc.vecindex.modelo.general;

import com.ialexanderc.vecindex.fragmentos.api.ApiVecindex;

import java.util.List;

import retrofit2.Callback;

public class TipoEvento {
    private int id_tipo_evento;
    private String nombre;

    public TipoEvento() {
    }

    public static void listar(String token, Callback<List<TipoEvento>> callback){
        ApiVecindex.getApi().tiposEvento("Bearer " + token).enqueue(callback);
    }

    public int getId_tipo_evento() { return id_tipo_evento; }
    public String getNombre() { return nombre; }
}
