package com.ialexanderc.vecindex.modelo.utilidades;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;

import com.ialexanderc.vecindex.modelo.general.Configuracion;
import com.ialexanderc.vecindex.modelo.general.Usuario;
import com.ialexanderc.vecindex.modelo.habitante.Habitante;
import com.ialexanderc.vecindex.modelo.representante.Representante;

import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;

public final class Sesion {

    private static final String PREFS = "sesion";

    private static final String K_TOKEN = "token";
    private static final String K_EXPIRA = "expira";
    private static final String K_ROL = "rol";
    private static final String K_ID_USUARIO = "id_usuario";
    private static final String K_ID_ROL = "id_rol";
    private static final String K_ID_ESTADO = "id_estado";
    private static final String K_ID_HABITANTE = "id_habitante";
    private static final String K_ID_REPRESENTANTE = "id_representante";
    private static final String K_NOMBRE = "nombre";
    private static final String K_CORREO = "correo";

    /**
     * Respaldo cuando el token no se puede leer: el token del API dura 1 hora y se
     * restaura hasta los 55 minutos para no recuperar una sesion que esta por vencer.
     */
    private static final long VIGENCIA_TOKEN_MS = 55L * 60L * 1000L;

    private static Usuario usuarioActual;
    private static String tokenActual;

    private Sesion() {

    }

    public static void iniciar(Usuario usuario, String token) {
        usuarioActual = usuario;
        tokenActual = token;
        guardar(usuario, token);
    }

    public static Usuario getUsuario() {
        return usuarioActual;
    }

    public static String getToken() {
        return tokenActual;
    }

    public static boolean hayUsuario() {
        return usuarioActual != null;
    }

    public static boolean haySesion() {
        return usuarioActual != null && tokenActual != null;
    }

    public static void cerrar() {
        usuarioActual = null;
        tokenActual = null;
        SharedPreferences preferencias = preferencias();
        if (preferencias != null) {
            preferencias.edit().clear().apply();
        }
    }

    /**
     * Recupera la sesion guardada en SharedPreferences.
     *
     * @return true si habia una sesion vigente y se restauro.
     */
    public static boolean restaurar() {
        if (haySesion()) {
            return true;
        }

        SharedPreferences preferencias = preferencias();
        if (preferencias == null) {
            return false;
        }

        String token = preferencias.getString(K_TOKEN, null);
        String rol = preferencias.getString(K_ROL, null);
        long expira = preferencias.getLong(K_EXPIRA, 0L);

        if (token == null || rol == null || expira < System.currentTimeMillis()) {
            preferencias.edit().clear().apply();
            return false;
        }

        String nombre = preferencias.getString(K_NOMBRE, null);
        String correo = preferencias.getString(K_CORREO, null);
        int idUsuario = preferencias.getInt(K_ID_USUARIO, 0);
        int idRol = preferencias.getInt(K_ID_ROL, 0);
        int idEstado = preferencias.getInt(K_ID_ESTADO, 0);

        Usuario usuario;
        if ("habitante".equals(rol)) {
            Habitante habitante = new Habitante(nombre, correo, null, true, new Configuracion(), null);
            habitante.setIdUsuario(idUsuario);
            habitante.setIdRol(idRol);
            habitante.setIdEstado(idEstado);
            habitante.setIdHabitante(preferencias.getInt(K_ID_HABITANTE, 0));
            habitante.setRol(rol);
            usuario = habitante;
        } else if ("representante".equals(rol)) {
            Representante representante = new Representante(nombre, correo, null, new Configuracion(), null);
            representante.setIdUsuario(idUsuario);
            representante.setIdRol(idRol);
            representante.setIdEstado(idEstado);
            representante.setIdRepresentante(preferencias.getInt(K_ID_REPRESENTANTE, 0));
            representante.setRol(rol);
            usuario = representante;
        } else {
            preferencias.edit().clear().apply();
            return false;
        }

        usuarioActual = usuario;
        tokenActual = token;
        return true;
    }

    private static void guardar(Usuario usuario, String token) {
        SharedPreferences preferencias = preferencias();
        if (preferencias == null) {
            return;
        }

        SharedPreferences.Editor editor = preferencias.edit();
        editor.putString(K_TOKEN, token);
        editor.putLong(K_EXPIRA, vencimiento(token));
        editor.putString(K_ROL, usuario.getRol());
        editor.putString(K_NOMBRE, usuario.getNombre());
        editor.putString(K_CORREO, usuario.getCorreo());
        editor.putInt(K_ID_USUARIO, usuario.getIdUsuario());
        editor.putInt(K_ID_ROL, usuario.getIdRol());
        editor.putInt(K_ID_ESTADO, usuario.getIdEstado());

        if (usuario instanceof Habitante) {
            editor.putInt(K_ID_HABITANTE, ((Habitante) usuario).getIdHabitante());
        } else if (usuario instanceof Representante) {
            editor.putInt(K_ID_REPRESENTANTE, ((Representante) usuario).getIdRepresentante());
        }

        editor.apply();
    }

    private static SharedPreferences preferencias() {
        Context contexto = VecindexApp.contexto();
        if (contexto == null) {
            return null;
        }
        return contexto.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /**
     * Vencimiento real de la sesion: se lee el "exp" del JWT. Si el token no se puede
     * interpretar, se usa el respaldo de {@link #VIGENCIA_TOKEN_MS}.
     */
    private static long vencimiento(String token) {
        long segundos = leerExpiracion(token);
        if (segundos <= 0) {
            return System.currentTimeMillis() + VIGENCIA_TOKEN_MS;
        }
        return segundos * 1000L;
    }

    /** Lee el "exp" (segundos) del payload del JWT, o 0 si no se puede. */
    private static long leerExpiracion(String token) {
        if (token == null) {
            return 0;
        }
        String[] partes = token.split("\\.");
        if (partes.length != 3) {
            return 0;
        }
        try {
            byte[] datos = Base64.decode(partes[1],
                    Base64.URL_SAFE | Base64.NO_PADDING | Base64.NO_WRAP);
            JSONObject payload = new JSONObject(new String(datos, StandardCharsets.UTF_8));
            return payload.optLong("exp", 0);
        } catch (IllegalArgumentException | JSONException e) {
            // Token opaco o payload que no es JSON: se usa el respaldo.
            return 0;
        }
    }
}
