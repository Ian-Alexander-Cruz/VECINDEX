package com.ialexanderc.vecindex.fragmentos.api;

import com.ialexanderc.vecindex.modelo.habitante.Habitante;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface IApiVecindex {
    @GET("/")
    Call<Void> estado();

    @POST("/api/habitante")
    Call<Habitante> registro(@Body Habitante habitante);
}
