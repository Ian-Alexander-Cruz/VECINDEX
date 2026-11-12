package com.ialexanderc.vecindex.modelo.api;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

/**
 * Rutas del API de VECINDEX (ver inIA/rutas.md).
 */
public interface ApiVecindex {

    /** POST /api/habitante — registro publico de habitante. */
    @POST("habitante")
    Call<RespuestaRegistro> registrar(@Body RegistroRequest cuerpo);

    /** POST /api/usuario/login — inicio de sesion de habitante o representante. */
    @POST("usuario/login")
    Call<RespuestaLogin> iniciarSesion(@Body LoginRequest cuerpo);
}
