package com.ialexanderc.vecindex.modelo.api;

import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;
import com.ialexanderc.vecindex.modelo.general.Configuracion;
import com.ialexanderc.vecindex.modelo.general.Usuario;
import com.ialexanderc.vecindex.modelo.habitante.Habitante;
import com.ialexanderc.vecindex.modelo.representante.Representante;
import com.ialexanderc.vecindex.modelo.utilidades.Constantes;
import com.ialexanderc.vecindex.modelo.utilidades.Sesion;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.Body;
import retrofit2.http.POST;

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

        /** POST /api/usuario/login — habitante o representante. */
        @POST("usuario/login")
        Call<RespuestaLogin> iniciarSesion(@Body LoginRequest cuerpo);

        /** POST /api/habitante — registro público de habitante. */
        @POST("habitante")
        Call<RespuestaRegistro> registrar(@Body RegistroRequest cuerpo);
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

    /** Traduce el código HTTP del login a un mensaje fijo en español. */
    private static String mensajeDeErrorLogin(Response<RespuestaLogin> respuesta) {
        switch (respuesta.code()) {
            case 400:
                return mensajeDelApi(respuesta, "Revisa los datos e intenta de nuevo");
            case 401:
                return "Credenciales incorrectas";
            case 403:
                return mensajeDelApi(respuesta, "No tienes permiso para entrar");
            case 503:
                return "El servidor está iniciando, intenta de nuevo en unos segundos";
            default:
                return "Ocurrió un error, intenta de nuevo";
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
                    callback.onError("El servidor no devolvió una sesión válida");
                    return;
                }

                UsuarioLogin info = datos.getUsuario();
                String rol = info.getRol() == null ? "" : info.getRol().trim().toLowerCase();

                if ("administrador".equals(rol)) {
                    callback.onError("Esta cuenta es de administrador; usa la versión web");
                    return;
                }
                if (info.getIdEstado() == null) {
                    callback.onError("El servidor no devolvió una sesión válida");
                    return;
                }

                Usuario usuario;
                if ("habitante".equals(rol)) {
                    if (info.getIdHabitante() == null) {
                        callback.onError("El servidor no devolvió una sesión válida");
                        return;
                    }
                    Habitante habitante = new Habitante(info.getNombre(), info.getCorreo(),
                            null, true, new Configuracion(), null);
                    habitante.setIdUsuario(info.getIdUsuario());
                    habitante.setIdRol(info.getIdRol());
                    habitante.setIdEstado(info.getIdEstado());
                    habitante.setIdHabitante(info.getIdHabitante());
                    habitante.setRol(rol);
                    usuario = habitante;
                } else if ("representante".equals(rol)) {
                    if (info.getIdRepresentante() == null) {
                        callback.onError("El servidor no devolvió una sesión válida");
                        return;
                    }
                    Representante representante = new Representante(info.getNombre(), info.getCorreo(),
                            null, new Configuracion(), null);
                    representante.setIdUsuario(info.getIdUsuario());
                    representante.setIdRol(info.getIdRol());
                    representante.setIdEstado(info.getIdEstado());
                    representante.setIdRepresentante(info.getIdRepresentante());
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
            public void onFailure(Call<RespuestaLogin> llamada, Throwable error){
                callback.onError("No se pudo conectar con el servidor");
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
                    callback.onError("El correo ya está registrado");
                    return;
                }
                if (respuesta.code() == 400) {
                    callback.onError(mensajeDelApi(respuesta, "Revisa los datos e intenta de nuevo"));
                    return;
                }
                callback.onError("Ocurrió un error, intenta de nuevo");
            }

            @Override
            public void onFailure(Call<RespuestaRegistro> call, Throwable error) {
                callback.onError("No se pudo conectar con el servidor");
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

    /** Cuerpo de error del API: { "error": "mensaje" }. */
    public static class ErrorRespuesta {

        private String error;

        public String getError() {
            return error;
        }
    }
}
