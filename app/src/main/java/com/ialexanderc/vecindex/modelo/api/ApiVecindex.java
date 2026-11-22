package com.ialexanderc.vecindex.modelo.api;

import android.content.Context;

import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;
import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.modelo.general.Configuracion;
import com.ialexanderc.vecindex.modelo.general.Usuario;
import com.ialexanderc.vecindex.modelo.habitante.Habitante;
import com.ialexanderc.vecindex.modelo.representante.Representante;
import com.ialexanderc.vecindex.modelo.utilidades.Constantes;
import com.ialexanderc.vecindex.modelo.utilidades.Sesion;
import com.ialexanderc.vecindex.modelo.utilidades.VecindexApp;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.DELETE;
import retrofit2.http.Query;

/**
 * GUÍA PARA LA IA / EQUIPO
 * ==================================================================
 * Esta es la ÚNICA clase de red de la app. Reemplaza a estas 8 clases:
 *   ApiVecindex (interfaz), ClienteApi, LoginRequest, UsuarioLogin,
 *   RespuestaLogin, RegistroRequest, RespuestaRegistro y ErrorRespuesta.
 *
 * Por qué una sola clase:
 *   - Todo lo que se manda y se recibe del API queda en el mismo archivo.
 *   - Las clases internas (DTO) se leen junto al endpoint que las usa.
 *   - El equipo solo abre un archivo para entender login y registro.
 *
 * Aquí NO va lógica de pantalla. La pantalla llama a iniciarSesion() o
 * registrar(); esta clase habla con el API y avisa por Callback.
 *
 * Contrato exacto (no cambiar los nombres de los campos): InIA/rutas.md
 *   POST /api/usuario/login  pide { correo, contrasena }
 *   POST /api/habitante      pide { nombre, correo, contrasena }
 *
 * Login y registro ya están implementados.
 * ==================================================================
 */
public final class ApiVecindex {

    /** Render puede tardar en despertar la instancia gratuita. */
    private static final long ESPERA_SEGUNDOS = 30;

    private static volatile Servicio servicio;

    private ApiVecindex() {
    }

    /**
     * Crea Retrofit una sola vez y lo reutiliza.
     * Esto es configuración, no lógica de negocio: ya está listo.
     */
    public static Servicio servicio() {
        if (servicio == null) {
            synchronized (ApiVecindex.class) {
                if (servicio == null) {
                    OkHttpClient cliente = new OkHttpClient.Builder()
                            .connectTimeout(ESPERA_SEGUNDOS, TimeUnit.SECONDS)
                            .readTimeout(ESPERA_SEGUNDOS, TimeUnit.SECONDS)
                            .addInterceptor(new Interceptor() {
                                @Override
                                public okhttp3.Response intercept(Interceptor.Chain cadena) throws IOException {
                                    okhttp3.Request peticion = cadena.request();
                                    String ruta = peticion.url().encodedPath();
                                    boolean rutaPublica = "/api/usuario/login/movil".equals(ruta)
                                            || "/api/habitante".equals(ruta);
                                    String token = Sesion.getToken();
                                    if (!rutaPublica && token != null && !token.isEmpty()) {
                                        peticion = peticion.newBuilder()
                                                .header("Authorization", "Bearer " + token)
                                                .build();
                                    }
                                    return cadena.proceed(peticion);
                                }
                            })
                            .build();

                    servicio = new Retrofit.Builder()
                            .baseUrl(Constantes.URL_BASE_API)
                            .client(cliente)
                            .addConverterFactory(GsonConverterFactory.create())
                            .build()
                            .create(Servicio.class);
                }
            }
        }
        return servicio;
    }

    /**
     * Endpoints del API. Cada método corresponde a una ruta de InIA/rutas.md.
     */
    public interface Servicio {

        /** POST /api/usuario/login/movil — habitante o representante (móvil). */
        @POST("usuario/login/movil")
        Call<RespuestaLogin> iniciarSesion(@Body LoginRequest cuerpo);

        /** POST /api/usuario/cerrarSesion — revoca la sesión actual (204). */
        @POST("usuario/cerrarSesion")
        Call<Void> cerrarSesion();

        /** POST /api/habitante — registro público de habitante. */
        @POST("habitante")
        Call<RespuestaRegistro> registrar(@Body RegistroRequest cuerpo);

        /** GET /api/usuario/perfil — datos del usuario dueño del token. */
        @GET("usuario/perfil")
        Call<RespuestaPerfil> obtenerPerfil();

        /** PUT /api/usuario/perfil — edita nombre, correo y (opcional) contraseña. */
        @PUT("usuario/perfil")
        Call<RespuestaPerfil> actualizarPerfil(@Body PerfilRequest cuerpo);

        @DELETE("habitante/perfil")
        Call<Void> eliminarCuentaHabitante();

        @DELETE("representante/perfil")
        Call<Void> eliminarCuentaRepresentante();

        /** GET /api/habitante/perfil — perfil con sus membresías. */
        @GET("habitante/perfil")
        Call<RespuestaPerfilHabitante> obtenerPerfilHabitante();

        /** GET /api/representante/perfil — perfil con su comunidad (o null). */
        @GET("representante/perfil")
        Call<RespuestaPerfilRepresentante> obtenerPerfilRepresentante();

        /** GET /api/comunidad/buscar?nombre=texto — busca comunidades aprobadas. */
        @GET("comunidad/buscar")
        Call<List<ComunidadDto>> listarComunidades(@Query("nombre") String nombre);

        /** POST /api/comunidad — crea la comunidad del representante. */
        @POST("comunidad")
        Call<RespuestaMensaje> crearComunidad(@Body ComunidadRequest cuerpo);
    }

    /**
     * Avisa a la pantalla si salió bien o mal.
     * Retrofit ya entrega las respuestas en el hilo principal, así que aquí
     * se puede tocar la interfaz sin cambiar de hilo.
     */
    public interface Callback {

        void onExito(Usuario usuario);

        void onError(String mensaje);
    }

    /** Resultado de GET /api/habitante/perfil. */
    public interface CallbackPerfilHabitante {

        void onExito(RespuestaPerfilHabitante perfil);

        void onError(String mensaje);
    }

    /** Resultado de GET /api/representante/perfil. */
    public interface CallbackPerfilRepresentante {

        void onExito(RespuestaPerfilRepresentante perfil);

        void onError(String mensaje);
    }

    /** Resultado de GET /api/comunidad. */
    public interface CallbackComunidades {

        void onExito(List<ComunidadDto> comunidades);

        void onError(String mensaje);
    }

    /** Resultado de una acción que solo devuelve { "mensaje": "..." }. */
    public interface CallbackSimple {

        void onExito(String mensaje);

        void onError(String mensaje);
    }

    /** Traduce el código HTTP del login a un mensaje fijo en español. */
    private static String mensajeDeErrorLogin(Response<RespuestaLogin> respuesta) {
        switch (respuesta.code()) {
            case 400:
                return mensajeDelApi(respuesta, texto(R.string.error_revisa_datos));
            case 401:
                return texto(R.string.error_credenciales);
            case 403:
                return mensajeDelApi(respuesta, texto(R.string.error_sin_permiso_entrar));
            case 503:
                return texto(R.string.error_servidor_iniciando);
            default:
                return texto(R.string.error_generico);
        }
    }

    private static String mensajeDelApi(Response<?> respuesta, String porDefecto) {
        ResponseBody cuerpoError = respuesta.errorBody();
        if (cuerpoError == null) {
            return porDefecto;
        }
        try {
            ErrorRespuesta error = new Gson().fromJson(cuerpoError.string(), ErrorRespuesta.class);
            if (error != null && error.getError() != null && !error.getError().isEmpty()) {
                return error.getError();
            }
        } catch (Exception e) {
            // Si el cuerpo del error no es el JSON esperado, se usa el mensaje por defecto.
        }
        return porDefecto;
    }

    /**
     * Texto traducido de un recurso de strings.
     * ApiVecindex no tiene pantalla, así que usa el contexto de la aplicación.
     */
    private static String texto(int recurso) {
        Context contexto = VecindexApp.contexto();
        return contexto == null ? "" : contexto.getString(recurso);
    }

    /**
     * Indica si el mensaje es el de "correo ya registrado".
     * Las pantallas comparan con esto y no con un texto fijo, para que siga
     * funcionando en los dos idiomas.
     */
    public static boolean esCorreoRegistrado(String mensaje) {
        return mensaje != null && mensaje.equals(texto(R.string.error_correo_registrado));
    }

    /**
     * Inicia sesión contra el API.
     *
     * @return la llamada en curso para que el ViewModel pueda cancelarla.
     */
    public static Call<RespuestaLogin> iniciarSesion(String correo, String contra, Callback callback) {

        LoginRequest cuerpo = new LoginRequest(correo, contra);
        Call<RespuestaLogin> llamada = servicio().iniciarSesion(cuerpo);
        llamada.enqueue(new retrofit2.Callback<RespuestaLogin>(){
            @Override
            public void onResponse(Call<RespuestaLogin> llamada, Response<RespuestaLogin> respuesta){
                if(!respuesta.isSuccessful()){
                    callback.onError(mensajeDeErrorLogin(respuesta));
                    return;
                }

                RespuestaLogin datos = respuesta.body();
                if (datos == null || datos.getUsuario() == null
                        || datos.getToken() == null || datos.getToken().trim().isEmpty()) {
                    callback.onError(texto(R.string.error_sesion_invalida));
                    return;
                }

                UsuarioLogin info = datos.getUsuario();
                String rol = info.getRol() == null ? "" : info.getRol().trim().toLowerCase();

                if ("administrador".equals(rol)) {
                    callback.onError(texto(R.string.error_admin_web));
                    return;
                }
                if (info.getIdEstado() == null) {
                    callback.onError(texto(R.string.error_sesion_invalida));
                    return;
                }

                Usuario usuario;
                if ("habitante".equals(rol)) {
                    if (info.getIdHabitante() == null) {
                        callback.onError(texto(R.string.error_sesion_invalida));
                        return;
                    }
                    Habitante habitante = new Habitante(info.getNombre(), info.getCorreo(),
                            new Configuracion(), null);
                    habitante.setIdUsuario(info.getIdUsuario());
                    habitante.setIdRol(info.getIdRol());
                    habitante.setIdEstado(info.getIdEstado());
                    habitante.setIdHabitante(info.getIdHabitante());
                    habitante.setRol(rol);
                    usuario = habitante;
                } else if ("representante".equals(rol)) {
                    if (info.getIdRepresentante() == null) {
                        callback.onError(texto(R.string.error_sesion_invalida));
                        return;
                    }
                    Representante representante = new Representante(info.getNombre(), info.getCorreo(),
                            new Configuracion(), null);
                    representante.setIdUsuario(info.getIdUsuario());
                    representante.setIdRol(info.getIdRol());
                    representante.setIdEstado(info.getIdEstado());
                    representante.setIdRepresentante(info.getIdRepresentante());
                    representante.setRol(rol);
                    usuario = representante;
                } else {
                    callback.onError(texto(R.string.error_tipo_cuenta));
                    return;
                }

                Sesion.iniciar(usuario, datos.getToken());
                callback.onExito(usuario);
            }
            @Override
            public void onFailure(Call<RespuestaLogin> llamada, Throwable error){
                callback.onError(texto(R.string.error_sin_conexion));
            }

        });
        return llamada;
    }

    /**
     * Cierra la sesión en el servidor y borra la copia local.
     *
     * El API responde 204 sin cuerpo. Si el token ya venció (401), la sesión
     * local también se borra: no tiene caso conservarla.
     *
     * @return la llamada en curso para que la pantalla pueda cancelarla.
     */
    public static Call<Void> cerrarSesion(CallbackSimple cb) {
        Call<Void> llamada = servicio().cerrarSesion();
        llamada.enqueue(new retrofit2.Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> respuesta) {
                if (respuesta.isSuccessful() || respuesta.code() == 401) {
                    Sesion.cerrar();
                    cb.onExito(null);
                    return;
                }
                if (respuesta.code() == 503) {
                    cb.onError(texto(R.string.error_servidor_iniciando));
                    return;
                }
                cb.onError(texto(R.string.error_generico));
            }

            @Override
            public void onFailure(Call<Void> call, Throwable error) {
                cb.onError(texto(R.string.error_sin_conexion));
            }
        });
        return llamada;
    }

    /**
     * Registra un habitante nuevo. El registro NO devuelve token: después hay
     * que iniciar sesión.
     *
     * @return la llamada en curso para que el ViewModel pueda cancelarla.
     */
    public static Call<RespuestaRegistro> registrar(String nombre, String correo,
                                                    String contra, Callback callback) {

        RegistroRequest cuerpo = new RegistroRequest(nombre, correo, contra);
        Call<RespuestaRegistro> llamada = servicio().registrar(cuerpo);
        llamada.enqueue(new retrofit2.Callback<RespuestaRegistro>() {
            @Override
            public void onResponse(Call<RespuestaRegistro> call, Response<RespuestaRegistro> respuesta) {
                if (respuesta.isSuccessful()) {          // Del 200 al 299
                    callback.onExito(null);              // no hay token entonces no hay sesion
                    return;
                }
                if (respuesta.code() == 409) {
                    callback.onError(texto(R.string.error_correo_registrado));
                    return;
                }
                if (respuesta.code() == 400) {
                    callback.onError(mensajeDelApi(respuesta, texto(R.string.error_revisa_datos)));
                    return;
                }
                callback.onError(texto(R.string.error_generico));
            }

            @Override
            public void onFailure(Call<RespuestaRegistro> call, Throwable error) {
                callback.onError(texto(R.string.error_sin_conexion));
            }
        });
        return llamada;
    }

    /** Traduce el código HTTP de las rutas de perfil a un mensaje fijo en español. */
    private static String mensajeDeErrorPerfil(Response<?> respuesta) {
        switch (respuesta.code()) {
            case 400:
                return mensajeDelApi(respuesta, texto(R.string.error_revisa_datos));
            case 403:
                return mensajeDelApi(respuesta, texto(R.string.error_sin_permiso_accion));
            case 404:
                return mensajeDelApi(respuesta, texto(R.string.error_usuario_no_existe));
            case 503:
                return texto(R.string.error_servidor_iniciando);
            default:
                return texto(R.string.error_generico);
        }
    }

    /** Traduce el código HTTP de las rutas de baja de cuenta a un mensaje fijo en español. */
    private static String mensajeDeErrorEliminarCuenta(Response<?> respuesta) {
        switch (respuesta.code()) {
            case 403:
                return mensajeDelApi(respuesta, texto(R.string.error_sin_permiso_baja));
            case 404:
                return mensajeDelApi(respuesta, texto(R.string.error_cuenta_no_existe));
            case 409:
                return mensajeDelApi(respuesta, texto(R.string.error_cuenta_con_datos));
            case 503:
                return texto(R.string.error_servidor_iniciando);
            default:
                return texto(R.string.error_generico);
        }
    }

    /** Traduce el código HTTP de las rutas de comunidad a un mensaje fijo en español. */
    private static String mensajeDeErrorComunidad(Response<?> respuesta) {
        switch (respuesta.code()) {
            case 400:
                return mensajeDelApi(respuesta, texto(R.string.error_revisa_datos));
            case 403:
                return mensajeDelApi(respuesta, texto(R.string.error_sin_permiso_accion));
            case 503:
                return texto(R.string.error_servidor_iniciando);
            default:
                return texto(R.string.error_generico);
        }
    }

    /**
     * Pide el perfil del usuario dueño del token.
     *
     * @return la llamada en curso para que el ViewModel pueda cancelarla.
     */
    public static Call<RespuestaPerfil> obtenerPerfil(Callback callback) {
        Call<RespuestaPerfil> llamada = servicio().obtenerPerfil();
        llamada.enqueue(new retrofit2.Callback<RespuestaPerfil>() {
            @Override
            public void onResponse(Call<RespuestaPerfil> call, Response<RespuestaPerfil> respuesta) {
                if (respuesta.code() == 401) {
                    Sesion.cerrar();
                    callback.onError(texto(R.string.error_sesion_vencida));
                    return;
                }
                if (!respuesta.isSuccessful()) {
                    callback.onError(mensajeDeErrorPerfil(respuesta));
                    return;
                }

                Usuario actual = Sesion.getUsuario();
                if (actual == null) {
                    Sesion.cerrar();
                    callback.onError(texto(R.string.error_sesion_vencida));
                    return;
                }

                RespuestaPerfil datos = respuesta.body();
                if (datos == null) {
                    callback.onError(texto(R.string.error_generico));
                    return;
                }

                actual.setNombre(datos.getNombre());
                actual.setCorreo(datos.getCorreo());
                actual.setRol(datos.getRol());
                Sesion.iniciar(actual, Sesion.getToken());
                callback.onExito(actual);
            }

            @Override
            public void onFailure(Call<RespuestaPerfil> call, Throwable error) {
                callback.onError(texto(R.string.error_sin_conexion));
            }
        });
        return llamada;
    }

    /**
     * Actualiza nombre, correo y (opcionalmente) la contraseña del usuario
     * dueño del token.
     *
     * @return la llamada en curso para que el ViewModel pueda cancelarla.
     */
    // TODO: el contrato del API no pide la contraseña actual al cambiarla; revisar si debe exigirse para que un token robado no pueda cambiarla sin conocerla.
    public static Call<RespuestaPerfil> actualizarPerfil(String nombre, String correo,
                                                         String contrasena, Callback callback) {
        PerfilRequest cuerpo = new PerfilRequest(nombre, correo, contrasena);
        Call<RespuestaPerfil> llamada = servicio().actualizarPerfil(cuerpo);
        llamada.enqueue(new retrofit2.Callback<RespuestaPerfil>() {
            @Override
            public void onResponse(Call<RespuestaPerfil> call, Response<RespuestaPerfil> respuesta) {
                if (respuesta.code() == 401) {
                    Sesion.cerrar();
                    callback.onError(texto(R.string.error_sesion_vencida));
                    return;
                }
                if (respuesta.code() == 409) {
                    callback.onError(texto(R.string.error_correo_registrado));
                    return;
                }
                if (!respuesta.isSuccessful()) {
                    callback.onError(mensajeDeErrorPerfil(respuesta));
                    return;
                }

                Usuario actual = Sesion.getUsuario();
                if (actual == null) {
                    Sesion.cerrar();
                    callback.onError(texto(R.string.error_sesion_vencida));
                    return;
                }

                RespuestaPerfil datos = respuesta.body();
                if (datos != null) {
                    if (datos.getNombre() != null) {
                        actual.setNombre(datos.getNombre());
                    }
                    if (datos.getCorreo() != null) {
                        actual.setCorreo(datos.getCorreo());
                    }
                    if (datos.getRol() != null) {
                        actual.setRol(datos.getRol());
                    }
                }

                Sesion.iniciar(actual, Sesion.getToken());
                callback.onExito(actual);
            }

            @Override
            public void onFailure(Call<RespuestaPerfil> call, Throwable error) {
                callback.onError(texto(R.string.error_sin_conexion));
            }
        });
        return llamada;
    }

    /**
     * El habitante dueño del token elimina su propia cuenta (baja lógica).
     *
     * @return la llamada en curso para que la pantalla pueda cancelarla.
     */
    public static Call<Void> eliminarCuentaHabitante(Callback callback) {
        return ejecutarBajaCuenta(servicio().eliminarCuentaHabitante(), callback);
    }

    /**
     * El representante dueño del token elimina su propia cuenta (baja lógica).
     *
     * @return la llamada en curso para que la pantalla pueda cancelarla.
     */
    public static Call<Void> eliminarCuentaRepresentante(Callback callback) {
        return ejecutarBajaCuenta(servicio().eliminarCuentaRepresentante(), callback);
    }

    /**
     * Envía cualquiera de las dos bajas de cuenta y traduce la respuesta.
     * 200 no cierra la sesión: la pantalla decide cerrarla y navegar.
     */
    private static Call<Void> ejecutarBajaCuenta(Call<Void> llamada, Callback callback) {
        llamada.enqueue(new retrofit2.Callback<Void>(){

            @Override
            public void onResponse(Call<Void> call, Response<Void> respuesta) {
                if(respuesta.code() == 401){
                    Sesion.cerrar();
                    callback.onError(texto(R.string.error_sesion_vencida));
                    return;
                }
                //como el isSuccessful solo entra en 200 a 299 cualquier otro error como 400, 403, 404,etc, entraran aqui
                if(!respuesta.isSuccessful()){
                    callback.onError(mensajeDeErrorEliminarCuenta(respuesta));
                    return;
                }
                callback.onExito(null);
            }

            @Override
            public void onFailure(Call<Void> call, Throwable error) {
                callback.onError(texto(R.string.error_sin_conexion));
            }
        });
        return llamada;
    }

    /**
     * Pide GET /api/habitante/perfil: datos del habitante y sus membresías.
     *
     * @return la llamada en curso para que la pantalla pueda cancelarla.
     */
    public static Call<RespuestaPerfilHabitante> obtenerPerfilHabitante(CallbackPerfilHabitante cb) {
        Call<RespuestaPerfilHabitante> llamada = servicio().obtenerPerfilHabitante();
        llamada.enqueue(new retrofit2.Callback<RespuestaPerfilHabitante>() {
            @Override
            public void onResponse(Call<RespuestaPerfilHabitante> call,
                                   Response<RespuestaPerfilHabitante> respuesta) {
                if (respuesta.code() == 401) {
                    Sesion.cerrar();
                    cb.onError(texto(R.string.error_sesion_vencida));
                    return;
                }
                if (!respuesta.isSuccessful()) {
                    cb.onError(mensajeDeErrorPerfil(respuesta));
                    return;
                }

                RespuestaPerfilHabitante perfil = respuesta.body();
                if (perfil == null) {
                    cb.onError(texto(R.string.error_generico));
                    return;
                }
                cb.onExito(perfil);
            }

            @Override
            public void onFailure(Call<RespuestaPerfilHabitante> call, Throwable error) {
                cb.onError(texto(R.string.error_sin_conexion));
            }
        });
        return llamada;
    }

    /**
     * Pide GET /api/representante/perfil: datos del representante y su comunidad.
     *
     * @return la llamada en curso para que la pantalla pueda cancelarla.
     */
    public static Call<RespuestaPerfilRepresentante> obtenerPerfilRepresentante(
            CallbackPerfilRepresentante cb) {
        Call<RespuestaPerfilRepresentante> llamada = servicio().obtenerPerfilRepresentante();
        llamada.enqueue(new retrofit2.Callback<RespuestaPerfilRepresentante>() {
            @Override
            public void onResponse(Call<RespuestaPerfilRepresentante> call,
                                   Response<RespuestaPerfilRepresentante> respuesta) {
                if (respuesta.code() == 401) {
                    Sesion.cerrar();
                    cb.onError(texto(R.string.error_sesion_vencida));
                    return;
                }
                if (!respuesta.isSuccessful()) {
                    cb.onError(mensajeDeErrorPerfil(respuesta));
                    return;
                }

                RespuestaPerfilRepresentante perfil = respuesta.body();
                if (perfil == null) {
                    cb.onError(texto(R.string.error_generico));
                    return;
                }
                cb.onExito(perfil);
            }

            @Override
            public void onFailure(Call<RespuestaPerfilRepresentante> call, Throwable error) {
                cb.onError(texto(R.string.error_sin_conexion));
            }
        });
        return llamada;
    }

    /**
     * Pide GET /api/comunidad/buscar. Si nombre es null o está vacío, el filtro no se envía
     * y el API devuelve todas las comunidades aprobadas.
     *
     * @return la llamada en curso para que la pantalla pueda cancelarla.
     */
    public static Call<List<ComunidadDto>> listarComunidades(String nombre, CallbackComunidades cb) {
        String filtro = (nombre == null || nombre.trim().isEmpty()) ? null : nombre.trim();
        Call<List<ComunidadDto>> llamada = servicio().listarComunidades(filtro);
        llamada.enqueue(new retrofit2.Callback<List<ComunidadDto>>() {
            @Override
            public void onResponse(Call<List<ComunidadDto>> call,
                                   Response<List<ComunidadDto>> respuesta) {
                if (respuesta.code() == 401) {
                    Sesion.cerrar();
                    cb.onError(texto(R.string.error_sesion_vencida));
                    return;
                }
                if (!respuesta.isSuccessful()) {
                    cb.onError(mensajeDeErrorComunidad(respuesta));
                    return;
                }

                List<ComunidadDto> comunidades = respuesta.body();
                // Una lista vacía es un resultado válido: la pantalla muestra "sin resultados".
                cb.onExito(comunidades != null ? comunidades : Collections.emptyList());
            }

            @Override
            public void onFailure(Call<List<ComunidadDto>> call, Throwable error) {
                cb.onError(texto(R.string.error_sin_conexion));
            }
        });
        return llamada;
    }

    /**
     * Pide POST /api/comunidad: crea la comunidad del representante autenticado.
     *
     * @return la llamada en curso para que la pantalla pueda cancelarla.
     */
    public static Call<RespuestaMensaje> crearComunidad(String nombre, String descripcion,
                                                        String ubicacion, int maximo,
                                                        CallbackSimple cb) {
        ComunidadRequest cuerpo = new ComunidadRequest(nombre, descripcion, ubicacion, maximo);
        Call<RespuestaMensaje> llamada = servicio().crearComunidad(cuerpo);
        llamada.enqueue(new retrofit2.Callback<RespuestaMensaje>() {
            @Override
            public void onResponse(Call<RespuestaMensaje> call, Response<RespuestaMensaje> respuesta) {
                if (respuesta.code() == 401) {
                    Sesion.cerrar();
                    cb.onError(texto(R.string.error_sesion_vencida));
                    return;
                }
                if (respuesta.code() == 409) {
                    cb.onError(mensajeDelApi(respuesta, texto(R.string.error_generico)));
                    return;
                }
                if (!respuesta.isSuccessful()) {
                    cb.onError(mensajeDeErrorComunidad(respuesta));
                    return;
                }

                RespuestaMensaje datos = respuesta.body();
                cb.onExito(datos != null ? datos.getMensaje() : null);
            }

            @Override
            public void onFailure(Call<RespuestaMensaje> call, Throwable error) {
                cb.onError(texto(R.string.error_sin_conexion));
            }
        });
        return llamada;
    }

    // ------------------------------------------------------------------
    // DTO: forma exacta del JSON. No cambiar los @SerializedName.
    // ------------------------------------------------------------------

    /** Cuerpo de POST /api/usuario/login. */
    public static class LoginRequest {

        private final String correo;
        private final String contrasena;

        public LoginRequest(String correo, String contrasena) {
            this.correo = correo;
            this.contrasena = contrasena;
        }
    }

    /** Objeto "usuario" de la respuesta del login. */
    public static class UsuarioLogin {

        @SerializedName("id_usuario")
        private int idUsuario;

        @SerializedName("id_rol")
        private int idRol;

        private String correo;
        private String nombre;
        private String rol;

        @SerializedName("id_habitante")
        private Integer idHabitante;

        @SerializedName("id_representante")
        private Integer idRepresentante;

        @SerializedName("id_administrador")
        private Integer idAdministrador;

        @SerializedName("id_estado")
        private Integer idEstado;

        public int getIdUsuario() {
            return idUsuario;
        }

        public int getIdRol() {
            return idRol;
        }

        public String getCorreo() {
            return correo;
        }

        public String getNombre() {
            return nombre;
        }

        public String getRol() {
            return rol;
        }

        public Integer getIdHabitante() {
            return idHabitante;
        }

        public Integer getIdRepresentante() {
            return idRepresentante;
        }

        public Integer getIdAdministrador() {
            return idAdministrador;
        }

        public Integer getIdEstado() {
            return idEstado;
        }
    }

    /** Respuesta 200 de POST /api/usuario/login. */
    public static class RespuestaLogin {

        private String token;
        private UsuarioLogin usuario;

        public String getToken() {
            return token;
        }

        public UsuarioLogin getUsuario() {
            return usuario;
        }
    }

    /** Cuerpo de POST /api/habitante. */
    public static class RegistroRequest {

        private final String nombre;
        private final String correo;
        private final String contrasena;

        public RegistroRequest(String nombre, String correo, String contrasena) {
            this.nombre = nombre;
            this.correo = correo;
            this.contrasena = contrasena;
        }
    }

    /** Respuesta 201 de POST /api/habitante. */
    public static class RespuestaRegistro {

        @SerializedName("id_usuario")
        private int idUsuario;

        @SerializedName("id_rol")
        private int idRol;

        @SerializedName("id_habitante")
        private int idHabitante;

        private String nombre;
        private String correo;

        @SerializedName("fecha_registro")
        private String fechaRegistro;

        public int getIdUsuario() {
            return idUsuario;
        }

        public int getIdRol() {
            return idRol;
        }

        public int getIdHabitante() {
            return idHabitante;
        }

        public String getNombre() {
            return nombre;
        }

        public String getCorreo() {
            return correo;
        }

        public String getFechaRegistro() {
            return fechaRegistro;
        }
    }

    /** Respuesta 200 de GET/PUT /api/usuario/perfil. */
    public static class RespuestaPerfil {

        @SerializedName("id_usuario")
        private int idUsuario;

        @SerializedName("id_rol")
        private int idRol;

        private String correo;
        private String nombre;

        @SerializedName("fecha_registro")
        private String fechaRegistro;

        private String rol;

        public int getIdUsuario() {
            return idUsuario;
        }

        public int getIdRol() {
            return idRol;
        }

        public String getCorreo() {
            return correo;
        }

        public String getNombre() {
            return nombre;
        }

        public String getFechaRegistro() {
            return fechaRegistro;
        }

        public String getRol() {
            return rol;
        }
    }

    /**
     * Cuerpo de PUT /api/usuario/perfil.
     * Si "contrasena" queda en null, Gson no la incluye en el JSON y el API
     * mantiene la contraseña actual.
     */
    public static class PerfilRequest {

        private final String nombre;
        private final String correo;

        @SerializedName("contrasena")
        private String contrasena;

        public PerfilRequest(String nombre, String correo, String contrasena) {
            this.nombre = nombre;
            this.correo = correo;
            this.contrasena = (contrasena == null || contrasena.trim().isEmpty())
                    ? null
                    : contrasena;
        }
    }

    /** Respuesta 200 de GET /api/habitante/perfil. */
    public static class RespuestaPerfilHabitante {

        @SerializedName("id_habitante")
        private int idHabitante;

        @SerializedName("id_usuario")
        private int idUsuario;

        private String nombre;
        private String correo;

        @SerializedName("fecha_registro")
        private String fechaRegistro;

        private List<Membresia> membresias;

        public int getIdHabitante() {
            return idHabitante;
        }

        public int getIdUsuario() {
            return idUsuario;
        }

        public String getNombre() {
            return nombre;
        }

        public String getCorreo() {
            return correo;
        }

        public String getFechaRegistro() {
            return fechaRegistro;
        }

        public List<Membresia> getMembresias() {
            return membresias;
        }
    }

    /**
     * Elemento de "membresias" del perfil del habitante.
     * Ojo: el JSON llama "comunidad" al NOMBRE de la comunidad, por eso el
     * campo Java se llama "nombre" y lleva @SerializedName("comunidad").
     */
    public static class Membresia {

        @SerializedName("id_integrante")
        private int idIntegrante;

        @SerializedName("id_comunidad")
        private int idComunidad;

        @SerializedName("comunidad")
        private String nombre;

        private boolean silenciado;
        private String estado;

        public int getIdIntegrante() {
            return idIntegrante;
        }

        public int getIdComunidad() {
            return idComunidad;
        }

        public String getNombre() {
            return nombre;
        }

        public boolean isSilenciado() {
            return silenciado;
        }

        public String getEstado() {
            return estado;
        }
    }

    /** Respuesta 200 de GET /api/representante/perfil. */
    public static class RespuestaPerfilRepresentante {

        @SerializedName("id_representante")
        private int idRepresentante;

        private String constancia;
        private String vigencia;

        @SerializedName("id_usuario")
        private int idUsuario;

        private String nombre;
        private String correo;

        @SerializedName("fecha_registro")
        private String fechaRegistro;

        /** null si el representante todavía no tiene comunidad. */
        private ComunidadDto comunidad;

        public int getIdRepresentante() {
            return idRepresentante;
        }

        public String getConstancia() {
            return constancia;
        }

        public String getVigencia() {
            return vigencia;
        }

        public int getIdUsuario() {
            return idUsuario;
        }

        public String getNombre() {
            return nombre;
        }

        public String getCorreo() {
            return correo;
        }

        public String getFechaRegistro() {
            return fechaRegistro;
        }

        public ComunidadDto getComunidad() {
            return comunidad;
        }
    }

    /**
     * Comunidad tal como la devuelven GET /api/comunidad y el perfil del
     * representante. Algunos campos solo vienen en una de las dos rutas:
     * "integrantes" solo en el listado; "foto" y las fechas solo en el perfil.
     * Por eso integrantes es Integer: ausente = null, no un 0 engañoso.
     */
    public static class ComunidadDto {

        @SerializedName("id_comunidad")
        private int idComunidad;

        private String nombre;
        private String descripcion;
        private String ubicacion;
        private String foto;
        private String estado;

        @SerializedName("maximo_habitantes")
        private int maximoHabitantes;

        @SerializedName("fecha_solicitud")
        private String fechaSolicitud;

        @SerializedName("fecha_revision")
        private String fechaRevision;

        private Integer integrantes;

        public int getIdComunidad() {
            return idComunidad;
        }

        public String getNombre() {
            return nombre;
        }

        public String getDescripcion() {
            return descripcion;
        }

        public String getUbicacion() {
            return ubicacion;
        }

        public String getFoto() {
            return foto;
        }

        public String getEstado() {
            return estado;
        }

        public int getMaximoHabitantes() {
            return maximoHabitantes;
        }

        public String getFechaSolicitud() {
            return fechaSolicitud;
        }

        public String getFechaRevision() {
            return fechaRevision;
        }

        public Integer getIntegrantes() {
            return integrantes;
        }
    }

    /** Cuerpo de POST /api/comunidad. */
    public static class ComunidadRequest {

        private final String nombre;
        private final String descripcion;
        private final String ubicacion;

        @SerializedName("maximo_habitantes")
        private final int maximoHabitantes;

        public ComunidadRequest(String nombre, String descripcion, String ubicacion,
                                int maximoHabitantes) {
            this.nombre = nombre;
            this.descripcion = descripcion;
            this.ubicacion = ubicacion;
            this.maximoHabitantes = maximoHabitantes;
        }
    }

    /** Respuesta con un solo mensaje: { "mensaje": "..." }. */
    public static class RespuestaMensaje {

        private String mensaje;

        public String getMensaje() {
            return mensaje;
        }
    }

    /** Cuerpo de error del API: { "error": "mensaje" }. */
    public static class ErrorRespuesta {

        private String error;

        public String getError() {
            return error;
        }
    }
}
