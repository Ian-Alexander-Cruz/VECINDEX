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

    // TODO: agregar @POST("usuario/login") cuando se conecte el inicio de sesion.
}
