package com.ialexanderc.vecindex.modelo.habitante;

import android.view.View;

import com.ialexanderc.vecindex.fragmentos.api.IApiVecindex;

import java.util.Date;

import retrofit2.Callback;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class Habitante extends Usuario{
    private int id_habitante;
    private int id_estado;

    public Habitante() {
        super();
    }

    public Habitante(int id_usuario, int id_rol, String nombre, String correo, String contra, Date fecha_registro, int id_habitante, int id_estado) {
        super(id_usuario, id_rol, nombre, correo, contra, fecha_registro);
        this.id_habitante = id_habitante;
        this.id_estado = id_estado;
    }

    public void registrar(Callback<Habitante> callback){
        Retrofit rf = new Retrofit.Builder()
                .baseUrl("https://vecindex-web.onrender.com")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        IApiVecindex api = rf.create(IApiVecindex.class);
        api.registro(this).enqueue(callback);

    }

    public int getId_habitante() {
        return id_habitante;
    }

    public void setId_habitante(int id_habitante) {
        this.id_habitante = id_habitante;
    }

    public int getId_estado() {
        return id_estado;
    }

    public void setId_estado(int id_estado) {
        this.id_estado = id_estado;
    }
}
