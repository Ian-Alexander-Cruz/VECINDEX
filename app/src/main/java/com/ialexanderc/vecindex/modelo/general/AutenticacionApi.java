package com.ialexanderc.vecindex.modelo.general;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.ialexanderc.vecindex.modelo.api.ApiVecindex;
import com.ialexanderc.vecindex.modelo.api.ClienteApi;
import com.ialexanderc.vecindex.modelo.api.ErrorRespuesta;
import com.ialexanderc.vecindex.modelo.api.LoginRequest;
import com.ialexanderc.vecindex.modelo.api.RegistroRequest;
import com.ialexanderc.vecindex.modelo.api.RespuestaLogin;
import com.ialexanderc.vecindex.modelo.api.RespuestaRegistro;
import com.ialexanderc.vecindex.modelo.api.UsuarioLogin;
import com.ialexanderc.vecindex.modelo.habitante.Habitante;
import com.ialexanderc.vecindex.modelo.representante.Representante;
import com.ialexanderc.vecindex.modelo.utilidades.Constantes;
import com.ialexanderc.vecindex.modelo.utilidades.Sesion;

import java.io.IOException;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Response;

/**
 * Implementacion de {@link ServicioAutenticacion} contra el API desplegado en
 * {@link Constantes#URL_BASE_API}.
 */
public class AutenticacionApi implements ServicioAutenticacion {

    private final ApiVecindex api = ClienteApi.servicio();

    @Override
    public Call<RespuestaLogin> iniciarSesion(String correo, String contra, Callback callback) {
        LoginRequest cuerpo = new LoginRequest(correo, contra);

        // Retrofit entrega onResponse/onFailure en el hilo principal.
        Call<RespuestaLogin> llamada = api.iniciarSesion(cuerpo);
        llamada.enqueue(new retrofit2.Callback<RespuestaLogin>() {
            @Override
            public void onResponse(Call<RespuestaLogin> llamada, Response<RespuestaLogin> respuesta) {
                RespuestaLogin datos = respuesta.body();

                if (!respuesta.isSuccessful() || datos == null || datos.getUsuario() == null) {
                    callback.onError(mensajeDeErrorLogin(respuesta));
                    return;
                }

                if (datos.getToken() == null || datos.getToken().isEmpty()) {
                    callback.onError("El servidor no devolvió una sesión válida");
                    return;
                }

                UsuarioLogin datosUsuario = datos.getUsuario();
                String rol = datosUsuario.getRol() == null
                        ? ""
                        : datosUsuario.getRol().trim().toLowerCase();

                Usuario usuario;
                if ("habitante".equals(rol)) {
                    if (datosUsuario.getIdHabitante() == null || datosUsuario.getIdHabitante() <= 0) {
                        callback.onError("El servidor no devolvió una sesión válida");
                        return;
                    }
                    Habitante habitante = new Habitante(datosUsuario.getNombre(),
                            datosUsuario.getCorreo(), null, true, new Configuracion(), null);
                    habitante.setIdUsuario(datosUsuario.getIdUsuario());
                    habitante.setIdRol(datosUsuario.getIdRol());
                    habitante.setIdEstado(datosUsuario.getIdEstado() == null ? 0 : datosUsuario.getIdEstado());
                    habitante.setIdHabitante(datosUsuario.getIdHabitante());
                    habitante.setRol(rol);
                    usuario = habitante;
                } else if ("representante".equals(rol)) {
                    if (datosUsuario.getIdRepresentante() == null || datosUsuario.getIdRepresentante() <= 0) {
                        callback.onError("El servidor no devolvió una sesión válida");
                        return;
                    }
                    Representante representante = new Representante(datosUsuario.getNombre(),
                            datosUsuario.getCorreo(), null, new Configuracion(), null);
                    representante.setIdUsuario(datosUsuario.getIdUsuario());
                    representante.setIdRol(datosUsuario.getIdRol());
                    representante.setIdEstado(datosUsuario.getIdEstado() == null ? 0 : datosUsuario.getIdEstado());
                    representante.setIdRepresentante(datosUsuario.getIdRepresentante());
                    representante.setRol(rol);
                    usuario = representante;
                } else {
                    callback.onError("No se pudo identificar el tipo de cuenta");
                    return;
                }

                Sesion.iniciar(usuario, datos.getToken());
                callback.onExito(usuario);
            }

            @Override
            public void onFailure(Call<RespuestaLogin> llamada, Throwable error) {
                callback.onError("No se pudo conectar con el servidor");
            }
        });

        return llamada;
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

    /** Mensajes de error del inicio de sesion. */
    private String mensajeDeErrorLogin(Response<?> respuesta) {
        int codigo = respuesta.code();

        if (codigo == 400) {
            String mensaje = leerError(respuesta);
            return mensaje != null ? mensaje : "Revisa los datos e intenta de nuevo";
        }

        if (codigo == 401) {
            return "Credenciales incorrectas";
        }

        if (codigo == 403) {
            String mensaje = leerError(respuesta);
            return mensaje != null ? mensaje : "No puedes iniciar sesión con esta cuenta";
        }

        if (codigo == 503) {
            return "El servidor está iniciando, intenta de nuevo en unos segundos";
        }

        return "Ocurrió un error, intenta de nuevo";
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

    /** Lee el { "error": "..." } que manda el API en las respuestas de error. */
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
