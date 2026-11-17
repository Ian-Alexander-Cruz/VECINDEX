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
 *
 * LO QUE FALTA ESTÁ MARCADO CON "TODO (paso N)".
 * Cuando termines un TODO, borra su comentario.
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

        // TODO (paso 1): abre la base con ayudante().getWritableDatabase().
        // TODO (paso 2): guarda UNA sola fila con id = 1 usando
        //   INSERT OR REPLACE INTO sesion (...) VALUES (...).
        //   Valores:
        //     id = 1
        //     token = token
        //     vence = System.currentTimeMillis() + VIGENCIA_MS
        //     rol = usuario.getRol()
        //     id_usuario = usuario.getIdUsuario()
        //     id_rol = usuario.getIdRol()
        //     id_estado = usuario.getIdEstado()
        //     nombre = usuario.getNombre()
        //     correo = usuario.getCorreo()
        //     id_habitante / id_representante según instanceof
        //   Puedes usar ContentValues + db.insertWithOnConflict(...)
        //   o db.execSQL("INSERT OR REPLACE ...").
        // TODO (paso 3): cierra la base.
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

        // TODO: abre la base y ejecuta DELETE FROM sesion;
        //       luego cierra la base.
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

        // TODO (paso 1): abre la base y consulta la fila id = 1.
        //   Puedes usar db.query(...) o db.rawQuery("SELECT * FROM sesion WHERE id = 1", null).
        // TODO (paso 2): si no hay fila, cierra la base y return false.
        // TODO (paso 3): si vence < System.currentTimeMillis(), borra la fila,
        //   cierra la base y return false.
        // TODO (paso 4): reconstruye el usuario según la columna "rol":
        //   - "habitante":
        //       new Habitante(nombre, correo, null, true, new Configuracion(), null)
        //       + setIdUsuario, setIdRol, setIdEstado, setIdHabitante, setRol.
        //   - "representante":
        //       new Representante(nombre, correo, null, new Configuracion(), null)
        //       + setIdUsuario, setIdRol, setIdEstado, setIdRepresentante, setRol.
        //   - otro rol: borra la fila, cierra y return false.
        // TODO (paso 5): asigna usuarioActual y tokenActual, cierra la base
        //   y return true.

        return false;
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
            // TODO: ejecuta el CREATE TABLE con este esquema:
            //
            // CREATE TABLE sesion (
            //   id INTEGER PRIMARY KEY CHECK (id = 1),
            //   token TEXT NOT NULL,
            //   vence INTEGER NOT NULL,
            //   rol TEXT NOT NULL,
            //   id_usuario INTEGER NOT NULL,
            //   id_rol INTEGER NOT NULL,
            //   id_estado INTEGER NOT NULL,
            //   id_habitante INTEGER NOT NULL DEFAULT 0,
            //   id_representante INTEGER NOT NULL DEFAULT 0,
            //   nombre TEXT,
            //   correo TEXT
            // );
            //
            // El CHECK (id = 1) garantiza que solo exista una sesión.
            // Usa bd.execSQL("...").
        }

        @Override
        public void onUpgrade(SQLiteDatabase bd, int versionAnterior, int versionNueva) {
            // TODO: para esta práctica, borra la tabla y vuelve a crearla:
            //   bd.execSQL("DROP TABLE IF EXISTS sesion");
            //   onCreate(bd);
            //
            // Si más adelante hay datos que conservar, aquí se migran.
        }
    }
}
