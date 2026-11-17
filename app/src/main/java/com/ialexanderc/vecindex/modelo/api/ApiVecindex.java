package com.ialexanderc.vecindex.modelo.api;

import com.google.gson.annotations.SerializedName;
import com.ialexanderc.vecindex.modelo.general.Usuario;
import com.ialexanderc.vecindex.modelo.utilidades.Constantes;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Call;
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
 * LO QUE FALTA ESTÁ MARCADO CON "TODO (paso N)".
 * Cuando termines un TODO, borra su comentario.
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

    /**
     * Inicia sesión contra el API.
     *
     * @return la llamada en curso para que el ViewModel pueda cancelarla.
     */
    public static Call<RespuestaLogin> iniciarSesion(String correo, String contra, Callback callback) {
        // TODO (paso 1): crea el cuerpo de la petición:
        //   LoginRequest cuerpo = new LoginRequest(correo, contra);
        //
        // TODO (paso 2): pide la llamada al servicio:
        //   Call<RespuestaLogin> llamada = servicio().iniciarSesion(cuerpo);
        //
        // TODO (paso 3): ejecútala en segundo plano con llamada.enqueue(...).
        //   Ojo: Retrofit también tiene una clase Callback; dentro de este
        //   archivo usa el nombre completo: new retrofit2.Callback<RespuestaLogin>().
        //
        // TODO (paso 4) en onResponse:
        //   a) Si !respuesta.isSuccessful() o el body/usuario viene null:
        //        callback.onError(mensajeDeErrorLogin(respuesta));
        //        return;
        //      Mensajes sugeridos:
        //        400 -> el "error" que manda el API o "Revisa los datos e intenta de nuevo"
        //        401 -> "Credenciales incorrectas"
        //        403 -> el "error" que manda el API (cuenta bloqueada)
        //        503 -> "El servidor está iniciando, intenta de nuevo en unos segundos"
        //        otro -> "Ocurrió un error, intenta de nuevo"
        //   b) Si el token viene vacío:
        //        callback.onError("El servidor no devolvió una sesión válida");
        //        return;
        //   c) rol = usuario.rol.trim().toLowerCase()
        //   d) Si rol es "administrador":
        //        callback.onError("Esta cuenta es de administrador; usa la versión web");
        //        return;
        //   e) Si rol es "habitante":
        //        crea Habitante (nombre, correo, null, true, new Configuracion(), null)
        //        y copia setIdUsuario, setIdRol, setIdEstado, setIdHabitante, setRol.
        //   f) Si rol es "representante":
        //        crea Representante (nombre, correo, null, new Configuracion(), null)
        //        y copia setIdUsuario, setIdRol, setIdEstado, setIdRepresentante, setRol.
        //   g) Si es otro rol:
        //        callback.onError("No se pudo identificar el tipo de cuenta");
        //        return;
        //   h) Guarda la sesión: Sesion.iniciar(usuario, datos.getToken());
        //   i) callback.onExito(usuario);
        //
        // TODO (paso 5) en onFailure:
        //   callback.onError("No se pudo conectar con el servidor");
        //
        // TODO (paso 6): return llamada;
        //
        // Recuerda agregar estos imports cuando implementes:
        //   Habitante, Representante, Configuracion, Sesion, Response,
        //   ResponseBody, Gson.
        //
        // Mientras no lo implementes, la pantalla mostrará este aviso:
        callback.onError("Pendiente: implementar el inicio de sesión");
        return null;
    }

    /**
     * Registra un habitante nuevo. El registro NO devuelve token: después hay
     * que iniciar sesión.
     *
     * @return la llamada en curso para que el ViewModel pueda cancelarla.
     */
    public static Call<RespuestaRegistro> registrar(String nombre, String correo,
                                                    String contra, Callback callback) {
        // TODO (paso 1): RegistroRequest cuerpo = new RegistroRequest(nombre, correo, contra);
        // TODO (paso 2): Call<RespuestaRegistro> llamada = servicio().registrar(cuerpo);
        // TODO (paso 3): llamada.enqueue(...)
        // TODO (paso 4) en onResponse:
        //   - 201: callback.onExito(null);   (no hay usuario que guardar)
        //   - 409: callback.onError("El correo ya está registrado");
        //   - 400: callback.onError(el "error" del API o "Revisa los datos e intenta de nuevo");
        //   - otro: callback.onError("Ocurrió un error, intenta de nuevo");
        // TODO (paso 5) en onFailure:
        //   callback.onError("No se pudo conectar con el servidor");
        // TODO (paso 6): return llamada;
        //
        // Mientras no lo implementes, la pantalla mostrará este aviso:
        callback.onError("Pendiente: implementar el registro");
        return null;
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
