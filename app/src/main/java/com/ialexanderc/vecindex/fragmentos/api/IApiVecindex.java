package com.ialexanderc.vecindex.fragmentos.api;

import com.google.gson.JsonObject;
import com.ialexanderc.vecindex.modelo.general.Comunidad;
import com.ialexanderc.vecindex.modelo.habitante.Habitante;
import com.ialexanderc.vecindex.modelo.habitante.Membresia;
import com.ialexanderc.vecindex.modelo.habitante.Usuario;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface IApiVecindex {
    @GET("/")
    Call<Void> estado();

    @POST("/api/habitante")
    Call<Habitante> registro(@Body Habitante habitante);

    @POST("/api/usuario/login/movil")
    Call<JsonObject> login(@Body Usuario usuario);

    @GET("/api/habitante/perfil")
    Call<JsonObject> perfilHabitante(@Header("Authorization") String token);

    @GET("/api/representante/perfil")
    Call<JsonObject> perfilRepresentante(@Header("Authorization") String token);

    @PUT("/api/usuario/perfil")
    Call<JsonObject> editarPerfil(@Header("Authorization") String token, @Body Usuario usuario);

    @DELETE("/api/habitante/perfil")
    Call<JsonObject> eliminarHabitante(@Header("Authorization") String token);

    @DELETE("/api/representante/perfil")
    Call<JsonObject> eliminarRepresentante(@Header("Authorization") String token);

    @DELETE("/api/integrante/comunidad/{id}")
    Call<JsonObject> salirDeComunidad(@Header("Authorization") String token, @Path("id") int idComunidad);

    @GET("/api/comunidad")
    Call<List<Comunidad>> listarComunidades(@Header("Authorization") String token);

    @POST("/api/integrante/comunidad/{id}")
    Call<Membresia> solicitarIngreso(@Header("Authorization") String token, @Path("id") int idComunidad);
}
