package com.ialexanderc.vecindex.modelo.bd;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * GUÍA PARA LA IA / EQUIPO
 * ==================================================================
 * Base local de datos de la app (caché), separada de "vecindex.db".
 *
 * Por qué una base aparte:
 *   1. Sesion (vecindex.db) guarda el token y su onUpgrade hace DROP TABLE.
 *      Si la caché viviera en esa base, subir la versión de la caché cerraría
 *      la sesión de todos los usuarios.
 *   2. Aquí se puede vaciar y volver a llenar sin tocar la sesión.
 *
 * Por qué NO se usa DROP TABLE en onUpgrade:
 *   - La caché es recuperable, pero borrarla en cada migración obliga a
 *     descargar todo otra vez y deja la pantalla vacía si no hay red.
 *   - Cada versión nueva agrega su migración con ALTER TABLE / UPDATE.
 *
 * Tabla "eventos": copia de lo que devuelve GET /api/evento.
 * ==================================================================
 */
public final class EventosDbHelper extends SQLiteOpenHelper {

    /** Archivo de la caché. Distinto de "vecindex.db" (sesión). */
    public static final String BD = "vecindex_datos.db";

    /** Súbelo a 2 cuando cambie el esquema y agrega la migración en onUpgrade. */
    public static final int VERSION_BD = 1;

    public static final String TABLA = "eventos";

    /** Llave del evento: la manda el API, por eso no lleva AUTOINCREMENT. */
    public static final String C_ID_EVENTO = "id_evento";

    /**
     * Comunidad dueña del evento. En la base del API existe, pero
     * GET /api/evento todavía no la devuelve, así que se guarda null.
     */
    public static final String C_ID_COMUNIDAD = "id_comunidad";

    /** Catálogo ctipoevento; puede faltar. */
    public static final String C_ID_TIPO_EVENTO = "id_tipo_evento";

    public static final String C_TITULO = "titulo";
    public static final String C_DESCRIPCION = "descripcion";

    /** Nombre del tipo ya desnormalizado (ctipoevento.nombre). */
    public static final String C_TIPO = "tipo";

    /** Texto ya formateado que pinta la tarjeta. Se guarda para no reformatear. */
    public static final String C_FECHA = "fecha";

    /** Valor ISO de fecha_evento tal como lo manda el API. */
    public static final String C_FECHA_EVENTO = "fecha_evento";

    /**
     * fecha_creacion de la base del API. Todavía no llega en la respuesta,
     * así que se guarda null hasta que el contrato la incluya.
     */
    public static final String C_FECHA_CREACION = "fecha_creacion";

    /** 1 si el evento tiene chat asociado (echat), 0 si no. */
    public static final String C_TIENE_CHAT = "tiene_chat";

    private static final String CREAR_TABLA =
            "CREATE TABLE " + TABLA + " ("
                    + C_ID_EVENTO + " INTEGER PRIMARY KEY, "
                    + C_ID_COMUNIDAD + " INTEGER, "
                    + C_ID_TIPO_EVENTO + " INTEGER, "
                    + C_TITULO + " TEXT NOT NULL, "
                    + C_DESCRIPCION + " TEXT, "
                    + C_TIPO + " TEXT, "
                    + C_FECHA + " TEXT, "
                    + C_FECHA_EVENTO + " TEXT, "
                    + C_FECHA_CREACION + " TEXT, "
                    + C_TIENE_CHAT + " INTEGER NOT NULL DEFAULT 0"
                    + ")";

    public EventosDbHelper(Context contexto) {
        super(contexto, BD, null, VERSION_BD);
    }

    @Override
    public void onCreate(SQLiteDatabase bd) {
        bd.execSQL(CREAR_TABLA);
    }

    @Override
    public void onUpgrade(SQLiteDatabase bd, int versionAnterior, int versionNueva) {
        // Versión 1 es la inicial: todavía no hay migraciones.
        // Al subir VERSION_BD, agregar aquí el ALTER TABLE de cada salto.
        // Nunca DROP TABLE: se perdería la caché y, con ella, la lista sin red.
    }
}
