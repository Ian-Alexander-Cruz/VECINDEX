package com.ialexanderc.vecindex.modelo.utilidades;

import com.ialexanderc.vecindex.modelo.habitante.Habitante;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface ApiVecindex{
    @POST("/api/habitante")
    Call<Habitante> registrar(@Body Habitante habitante);
}
