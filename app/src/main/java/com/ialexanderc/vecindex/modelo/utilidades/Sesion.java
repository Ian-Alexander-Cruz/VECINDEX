package com.ialexanderc.vecindex.modelo.utilidades;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.ialexanderc.vecindex.modelo.general.Configuracion;
import com.ialexanderc.vecindex.modelo.general.Usuario;
import com.ialexanderc.vecindex.modelo.habitante.Habitante;
import com.ialexanderc.vecindex.modelo.representante.Representante;

/**
 * GUÍA PARA LA IA / EQUIPO
 * ==================================================================
 * Guarda la sesión en SQLite (ya no en SharedPreferences).
 *
 * Tabla "sesion": una sola fila (id = 1). Columnas:
 *   id, token, vence, rol, id_usuario, id_rol, id_estado,
 *   id_habitante, id_representante, nombre, correo
 *
 * Flujo:
 *   1. El login llama a Sesion.iniciar(usuario, token).
 *   2. Al abrir la app, PrimerPantalla llama a Sesion.restaurar().
 *   3. Al cerrar sesión, la Activity llama a Sesion.cerrar().
 *
 * Por qué SQLite:
 *   - Es base de datos local, no archivos sueltos de preferencias.
 *   - Se puede consultar, actualizar y borrar con SQL.
 *   - Si mañana se guardan más datos (por ejemplo borradores), se agregan
 *     tablas en el mismo archivo.
 * ==================================================================
 */
public final class Sesion {

    /** Nombre del archivo de base de datos. */
    private static final String BD = "vecindex.db";

    /** Súbelo a 2 cuando cambie el esquema (ver onUpgrade). */
    private static final int VERSION_BD = 1;

    private static final String TABLA = "sesion";

    private static final String C_ID = "id";
    private static final String C_TOKEN = "token";
    private static final String C_VENCE = "vence";
    private static final String C_ROL = "rol";
    private static final String C_ID_USUARIO = "id_usuario";
    private static final String C_ID_ROL = "id_rol";
    private static final String C_ID_ESTADO = "id_estado";
    private static final String C_ID_HABITANTE = "id_habitante";
    private static final String C_ID_REPRESENTANTE = "id_representante";
    private static final String C_NOMBRE = "nombre";
    private static final String C_CORREO = "correo";

    /** El token del API dura 1 hora; se restaura hasta los 55 minutos. */
    private static final long VIGENCIA_MS = 55L * 60L * 1000L;

    private static Usuario usuarioActual;
    private static String tokenActual;

    private Sesion() {
    }

    /**
     * Guarda la sesión en memoria y en SQLite.
     * Lo llama ApiVecindex cuando el login sale bien.
     */
    public static void iniciar(Usuario usuario, String token) {
        usuarioActual = usuario;
        tokenActual = token;

        ContentValues valores = new ContentValues();
        valores.put(C_ID, 1);
        valores.put(C_TOKEN, token);
        valores.put(C_VENCE, System.currentTimeMillis() + VIGENCIA_MS);
        valores.put(C_ROL, usuario.getRol());
        valores.put(C_ID_USUARIO, usuario.getIdUsuario());
        valores.put(C_ID_ROL, usuario.getIdRol());
        valores.put(C_ID_ESTADO, usuario.getIdEstado() == null ? 0 : usuario.getIdEstado());
        valores.put(C_NOMBRE, usuario.getNombre());
        valores.put(C_CORREO, usuario.getCorreo());

        if (usuario instanceof Habitante) {
            valores.put(C_ID_HABITANTE, ((Habitante) usuario).getIdHabitante());
            valores.put(C_ID_REPRESENTANTE, 0);
        } else if (usuario instanceof Representante) {
            valores.put(C_ID_HABITANTE, 0);
            valores.put(C_ID_REPRESENTANTE, ((Representante) usuario).getIdRepresentante());
        } else {
            valores.put(C_ID_HABITANTE, 0);
            valores.put(C_ID_REPRESENTANTE, 0);
        }

        SQLiteDatabase bd = ayudante().getWritableDatabase();
        try {
            bd.insertWithOnConflict(TABLA, null, valores, SQLiteDatabase.CONFLICT_REPLACE);
        } finally {
            bd.close();
        }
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

    /** Borra la sesión de memoria y de SQLite. */
    public static void cerrar() {
        usuarioActual = null;
        tokenActual = null;

        SQLiteDatabase bd = ayudante().getWritableDatabase();
        try {
            bd.delete(TABLA, null, null);
        } finally {
            bd.close();
        }
    }

    /**
     * Recupera la sesión guardada en SQLite.
     *
     * @return true si había una sesión vigente y se restauró.
     */
    public static boolean restaurar() {
        if (haySesion()) {
            return true;
        }

        SQLiteDatabase bd = ayudante().getWritableDatabase();
        Cursor cursor = null;
        try {
            cursor = bd.query(TABLA, null, C_ID + " = 1", null, null, null, null);
            if (cursor == null || !cursor.moveToFirst()) {
                return false;
            }

            long vence = cursor.getLong(cursor.getColumnIndexOrThrow(C_VENCE));
            if (vence < System.currentTimeMillis()) {
                bd.delete(TABLA, null, null);
                return false;
            }

            String rol = cursor.getString(cursor.getColumnIndexOrThrow(C_ROL));
            String nombre = cursor.getString(cursor.getColumnIndexOrThrow(C_NOMBRE));
            String correo = cursor.getString(cursor.getColumnIndexOrThrow(C_CORREO));
            int idUsuario = cursor.getInt(cursor.getColumnIndexOrThrow(C_ID_USUARIO));
            int idRol = cursor.getInt(cursor.getColumnIndexOrThrow(C_ID_ROL));
            int idEstado = cursor.getInt(cursor.getColumnIndexOrThrow(C_ID_ESTADO));
            int idHabitante = cursor.getInt(cursor.getColumnIndexOrThrow(C_ID_HABITANTE));
            int idRepresentante = cursor.getInt(cursor.getColumnIndexOrThrow(C_ID_REPRESENTANTE));

            Usuario usuario;
            if ("habitante".equals(rol)) {
                Habitante habitante = new Habitante(nombre, correo, new Configuracion(), null);
                habitante.setIdUsuario(idUsuario);
                habitante.setIdRol(idRol);
                habitante.setIdEstado(idEstado == 0 ? null : idEstado);
                habitante.setIdHabitante(idHabitante);
                habitante.setRol(rol);
                usuario = habitante;
            } else if ("representante".equals(rol)) {
                Representante representante = new Representante(nombre, correo,
                        new Configuracion(), null);
                representante.setIdUsuario(idUsuario);
                representante.setIdRol(idRol);
                representante.setIdEstado(idEstado == 0 ? null : idEstado);
                representante.setIdRepresentante(idRepresentante);
                representante.setRol(rol);
                usuario = representante;
            } else {
                bd.delete(TABLA, null, null);
                return false;
            }

            usuarioActual = usuario;
            tokenActual = cursor.getString(cursor.getColumnIndexOrThrow(C_TOKEN));
            return true;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            bd.close();
        }
    }

    /**
     * Crea el ayudante de SQLite. No necesitas cambiar esto.
     */
    private static Ayudante ayudante() {
        return new Ayudante(VecindexApp.contexto());
    }

    /**
     * Abre/crea la base y define el esquema.
     */
    private static final class Ayudante extends SQLiteOpenHelper {

        Ayudante(Context contexto) {
            super(contexto, BD, null, VERSION_BD);
        }

        @Override
        public void onCreate(SQLiteDatabase bd) {
            bd.execSQL("CREATE TABLE " + TABLA + " ("
                    + C_ID + " INTEGER PRIMARY KEY CHECK (" + C_ID + " = 1), "
                    + C_TOKEN + " TEXT NOT NULL, "
                    + C_VENCE + " INTEGER NOT NULL, "
                    + C_ROL + " TEXT NOT NULL, "
                    + C_ID_USUARIO + " INTEGER NOT NULL, "
                    + C_ID_ROL + " INTEGER NOT NULL, "
                    + C_ID_ESTADO + " INTEGER NOT NULL, "
                    + C_ID_HABITANTE + " INTEGER NOT NULL DEFAULT 0, "
                    + C_ID_REPRESENTANTE + " INTEGER NOT NULL DEFAULT 0, "
                    + C_NOMBRE + " TEXT, "
                    + C_CORREO + " TEXT"
                    + ")");
        }

        @Override
        public void onUpgrade(SQLiteDatabase bd, int versionAnterior, int versionNueva) {
            bd.execSQL("DROP TABLE IF EXISTS " + TABLA);
            onCreate(bd);
        }
    }
}
