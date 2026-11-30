package com.ialexanderc.vecindex.fragmentos.api;

import com.google.gson.JsonObject;
import com.ialexanderc.vecindex.modelo.general.Comunidad;
import com.ialexanderc.vecindex.modelo.general.Encuesta;
import com.ialexanderc.vecindex.modelo.general.Evento;
import com.ialexanderc.vecindex.modelo.general.Peticion;
import com.ialexanderc.vecindex.modelo.general.Publicacion;
import com.ialexanderc.vecindex.modelo.general.TipoEvento;
import com.ialexanderc.vecindex.modelo.general.TipoProblema;
import com.ialexanderc.vecindex.modelo.habitante.Habitante;
import com.ialexanderc.vecindex.modelo.habitante.Membresia;
import com.ialexanderc.vecindex.modelo.habitante.Usuario;
import com.ialexanderc.vecindex.modelo.representante.Integrante;

import java.util.List;
import java.util.Map;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Part;
import retrofit2.http.PartMap;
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

    @GET("/api/comunidad/perfil")
    Call<Comunidad> miComunidad(@Header("Authorization") String token);

    @GET("/api/comunidad/{id}")
    Call<Comunidad> obtenerComunidad(@Header("Authorization") String token, @Path("id") int idComunidad);

    @GET("/api/publicacion/comunidad/{id}")
    Call<List<Publicacion>> publicacionesComunidad(@Header("Authorization") String token, @Path("id") int idComunidad);

    @GET("/api/encuesta/comunidad/{id}")
    Call<List<Encuesta>> encuestasComunidad(@Header("Authorization") String token, @Path("id") int idComunidad);

    @GET("/api/peticion/comunidad/{id}")
    Call<List<Peticion>> peticionesComunidad(@Header("Authorization") String token, @Path("id") int idComunidad);

    @GET("/api/peticion/tipos")
    Call<List<TipoProblema>> tiposProblema(@Header("Authorization") String token);

    @Multipart
    @POST("/api/peticion")
    Call<Peticion> crearPeticion(@Header("Authorization") String token, @PartMap Map<String, RequestBody> campos, @Part List<MultipartBody.Part> evidencias);

    @POST("/api/peticion/{id}/apoyo")
    Call<Peticion> apoyarPeticion(@Header("Authorization") String token, @Path("id") int idPeticion);

    @DELETE("/api/peticion/{id}/apoyo")
    Call<Peticion> quitarApoyoPeticion(@Header("Authorization") String token, @Path("id") int idPeticion);

    @DELETE("/api/peticion/{id}")
    Call<JsonObject> eliminarPeticion(@Header("Authorization") String token, @Path("id") int idPeticion);

    @GET("/api/mapa/comunidad/{id}")
    Call<JsonObject> mapaComunidad(@Header("Authorization") String token, @Path("id") int idComunidad);

    @GET("/api/peticion/{id}")
    Call<Peticion> obtenerPeticion(@Header("Authorization") String token, @Path("id") int idPeticion);

    @POST("/api/encuesta/{id}/voto")
    Call<Encuesta> votarEncuesta(@Header("Authorization") String token, @Path("id") int idEncuesta, @Body JsonObject cuerpo);

    @DELETE("/api/encuesta/{id}/voto")
    Call<Encuesta> quitarVotoEncuesta(@Header("Authorization") String token, @Path("id") int idEncuesta);

    @GET("/api/evento/comunidad/{id}")
    Call<List<Evento>> eventosComunidad(@Header("Authorization") String token, @Path("id") int idComunidad);

    @GET("/api/publicacion/mias")
    Call<List<Publicacion>> misPublicaciones(@Header("Authorization") String token);

    @GET("/api/encuesta/mias")
    Call<List<Encuesta>> misEncuestas(@Header("Authorization") String token);

    @GET("/api/peticion/mias")
    Call<List<Peticion>> misPeticiones(@Header("Authorization") String token);

    @GET("/api/integrante")
    Call<List<Integrante>> integrantes(@Header("Authorization") String token);

    @DELETE("/api/integrante/{id}")
    Call<JsonObject> eliminarIntegrante(@Header("Authorization") String token, @Path("id") int idIntegrante);

    @GET("/api/evento/mios")
    Call<List<Evento>> misEventos(@Header("Authorization") String token);

    @GET("/api/evento/tipos")
    Call<List<TipoEvento>> tiposEvento(@Header("Authorization") String token);

    @POST("/api/evento")
    Call<Evento> crearEvento(@Header("Authorization") String token, @Body JsonObject cuerpo);

    @GET("/api/integrante/solicitudes")
    Call<List<Integrante>> solicitudesIngreso(@Header("Authorization") String token);

    @PUT("/api/integrante/{id}/aceptar")
    Call<JsonObject> aceptarSolicitud(@Header("Authorization") String token, @Path("id") int idIntegrante);

    @PUT("/api/integrante/{id}/rechazar")
    Call<JsonObject> rechazarSolicitud(@Header("Authorization") String token, @Path("id") int idIntegrante);

    @Multipart
    @POST("/api/publicacion")
    Call<Publicacion> crearPublicacion(@Header("Authorization") String token, @PartMap Map<String, RequestBody> campos, @Part MultipartBody.Part imagen);

    @POST("/api/encuesta")
    Call<Encuesta> crearEncuesta(@Header("Authorization") String token, @Body JsonObject cuerpo);
}
