package com.ialexanderc.vecindex.modelo.representante;

import com.google.gson.JsonObject;
import com.ialexanderc.vecindex.fragmentos.api.ApiVecindex;

import java.util.List;

import retrofit2.Callback;

public class Integrante {
    private int id_integrante;
    private int id_habitante;
    private boolean silenciado;
    private String fecha_ingreso;
    private String nombre;
    private String correo;

    public Integrante() {
    }

    public static void listar(String token, Callback<List<Integrante>> callback){
        ApiVecindex.getApi().integrantes("Bearer " + token).enqueue(callback);
    }

    public void eliminar(String token, Callback<JsonObject> callback){
        ApiVecindex.getApi().eliminarIntegrante("Bearer " + token, id_integrante).enqueue(callback);
    }

    public int getId_integrante() { return id_integrante; }
    public int getId_habitante() { return id_habitante; }
    public boolean isSilenciado() { return silenciado; }
    public String getFecha_ingreso() { return fecha_ingreso; }
    public String getNombre() { return nombre; }
    public String getCorreo() { return correo; }
}
