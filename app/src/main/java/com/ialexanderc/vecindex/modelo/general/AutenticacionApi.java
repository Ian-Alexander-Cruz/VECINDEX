package com.ialexanderc.vecindex.modelo.general;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.ialexanderc.vecindex.modelo.api.ApiVecindex;
import com.ialexanderc.vecindex.modelo.api.ClienteApi;
import com.ialexanderc.vecindex.modelo.api.ErrorRespuesta;
import com.ialexanderc.vecindex.modelo.api.RegistroRequest;
import com.ialexanderc.vecindex.modelo.api.RespuestaRegistro;
import com.ialexanderc.vecindex.modelo.habitante.Habitante;
import com.ialexanderc.vecindex.modelo.utilidades.Constantes;

import java.io.IOException;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Response;

/**
 * Implementacion de {@link ServicioAutenticacion} contra el API desplegado en
 * {@link Constantes#URL_BASE_API}.
 * <p>
 * Por ahora solo {@link #registrar} esta conectado (POST /api/habitante). El inicio de
 * sesion sigue usando {@link AutenticacionLocal}.
 */
public class AutenticacionApi implements ServicioAutenticacion {

    private final ApiVecindex api = ClienteApi.servicio();

    @Override
    public void iniciarSesion(String correo, String contra, Callback callback) {
        // TODO: implementar POST /api/usuario/login con { correo, contrasena }.
        // TODO: la respuesta trae { token, usuario }, y el usuario trae "rol"; hay que
        //       mapearlo a Habitante o Representante y guardar el token en Sesion.
        // TODO: mapear 401 a "Credenciales incorrectas" y 403 al motivo de la cuenta bloqueada.
        callback.onError("La conexión con la API aún no está implementada");
    }

    @Override
    public Call<RespuestaRegistro> registrar(String nombre, String correo, String contra, Callback callback) {
        RegistroRequest cuerpo = new RegistroRequest(nombre, correo, contra);

        // Retrofit entrega onResponse/onFailure en el hilo principal.
        Call<RespuestaRegistro> llamada = api.registrar(cuerpo);
        llamada.enqueue(new retrofit2.Callback<RespuestaRegistro>() {
            @Override
            public void onResponse(Call<RespuestaRegistro> llamada, Response<RespuestaRegistro> respuesta) {
                RespuestaRegistro datos = respuesta.body();

                if (respuesta.isSuccessful()) {
                    // TODO: el API devuelve id_usuario e id_habitante; Usuario todavia no
                    //       tiene esos campos, asi que se descartan por ahora.
                    if (datos == null) {
                        // 201 sin cuerpo: la cuenta si se creo y el fragmento solo navega,
                        // asi que no se puede construir el Habitante.
                        callback.onExito(null);
                        return;
                    }
                    Habitante habitante = new Habitante(datos.getNombre(), datos.getCorreo(),
                            null, true, new Configuracion(), null);
                    callback.onExito(habitante);
                } else {
                    callback.onError(mensajeDeError(respuesta));
                }
            }

            @Override
            public void onFailure(Call<RespuestaRegistro> llamada, Throwable error) {
                // TODO: distinguir "sin conexion" de "tiempo de espera agotado" si se
                //       quiere un mensaje mas preciso para el usuario.
                callback.onError("No se pudo conectar con el servidor");
            }
        });

        return llamada;
    }

    private String mensajeDeError(Response<?> respuesta) {
        int codigo = respuesta.code();

        if (codigo == 409) {
            return "El correo ya está registrado";
        }

        if (codigo == 400) {
            String mensaje = leerError(respuesta);
            return mensaje != null ? mensaje : "Revisa los datos e intenta de nuevo";
        }

        // TODO: el 500 tambien ocurre cuando la instancia gratuita de Render esta dormida.
        return "Ocurrió un error, intenta de nuevo";
    }

    /** Lee el { "error": "..." } que manda el API en las respuestas 400. */
    private String leerError(Response<?> respuesta) {
        ResponseBody cuerpo = respuesta.errorBody();
        if (cuerpo == null) {
            return null;
        }
        try {
            ErrorRespuesta error = new Gson().fromJson(cuerpo.string(), ErrorRespuesta.class);
            return error != null ? error.getError() : null;
        } catch (JsonSyntaxException | IOException e) {
            // El proxy o la instancia dormida pueden responder HTML o texto plano en un 400.
            return null;
        } finally {
            cuerpo.close();
        }
    }
}
