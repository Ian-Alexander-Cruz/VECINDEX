package com.ialexanderc.vecindex.fragmentos.api;

import com.ialexanderc.vecindex.modelo.habitante.Habitante;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface IApiVecindex {
    @GET("/")
    public Call<Void> estado();

    @POST("/api/habitante")
    public Call<Habitante> registro(@Body Habitante habitante);
}
