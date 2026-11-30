package com.ialexanderc.vecindex.modelo.bd;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class VecindexDbHelper extends SQLiteOpenHelper {
    public static final String NOMBRE_BD = "Vecindex.db";
    public static final int VERSION = 7;
    /*
    habitante
     */
    public static final String TABLE_HABITANTES = "habitante";
    public static final String COLUMN_ID_HABITANTE = "id_habitante";
    public static final String COLUMN_ID_USUARIO = "id_usuario";
    public static final String COLUMN_NOMBRE = "nombre";
    public static final String COLUMN_CORREO = "correo";
    public static final String COLUMN_FECHA_REGISTRO = "fecha_registro";
    public static final String COLUMN_ID_ESTADO = "id_estado";
    /*
     representante
      */
    public static final String TABLE_REPRESENTANTES = "representante";
    public static final String COLUMN_ID_REPRESENTANTE = "id_representante";
    public static final String COLUMN_VIGENCIA = "vigencia";
    public static final String COLUMN_ID_ESTADO_COMUNIDAD = "id_estado_comunidad";
    public static final String COLUMN_ESTADO_COMUNIDAD = "estado_comunidad";
    /*
    integrante
     */
    public static final String TABLE_INTEGRANTES = "integrantes";
    public static final String COLUMN_ID_INTEGRANTE = "id_integrante";
    public static final String COLUMN_ID_COMUNIDAD = "id_comunidad";
    public static final String COLUMN_SILENCIADO = "silenciado";
    public static final String COLUMN_FECHA_SOLICITUD = "fecha_solicitud";
    public static final String COLUMN_ESTADO = "estado";
    public static final String COLUMN_COMUNIDAD = "comunidad";
    /*
    integrante comunidad
     */
    public static final String TABLE_INTEGRANTES_COMUNIDAD = "integrantes_comunidad";
    public static final String COLUMN_FECHA_INGRESO = "fecha_ingreso";
    /*
    comunidad
     */
    public static final String TABLE_COMUNIDADES = "comunidades";
    public static final String COLUMN_DESCRIPCION = "descripcion";
    public static final String COLUMN_CODIGO = "codigo";
    public static final String COLUMN_MAXIMO_HABITANTES = "maximo_habitantes";
    /*
    publicacion
     */
    public static final String TABLE_PUBLICACIONES = "publicaciones";
    public static final String COLUMN_ID_PUBLICACION = "id_publicacion";
    public static final String COLUMN_TITULO = "titulo";
    public static final String COLUMN_FECHA_PUBLICACION = "fecha_publicacion";
    /*
    encuesta
     */
    public static final String TABLE_ENCUESTAS = "encuestas";
    public static final String COLUMN_ID_ENCUESTA = "id_encuesta";
    public static final String COLUMN_FECHA_CREACION = "fecha_creacion";
    public static final String COLUMN_FECHA_CIERRE = "fecha_cierre";
    public static final String COLUMN_ABIERTA = "abierta";
    public static final String COLUMN_TOTAL_VOTOS = "total_votos";
    public static final String COLUMN_MI_VOTO = "mi_voto";
    /*
    opcion encuesta
     */
    public static final String TABLE_OPCIONES = "opciones_encuesta";
    public static final String COLUMN_ID_OPCION = "id_opcion";
    public static final String COLUMN_OPCION = "opcion";
    /*
    peticion
     */
    public static final String TABLE_PETICIONES = "peticiones";
    public static final String COLUMN_ID_PETICION = "id_peticion";
    public static final String COLUMN_ID_ESTATUS = "id_estatus";
    public static final String COLUMN_TIPO_PROBLEMA = "tipo_problema";
    public static final String COLUMN_ESTATUS = "estatus";
    public static final String COLUMN_TOTAL_APOYOS = "total_apoyos";
    public static final String COLUMN_MI_APOYO = "mi_apoyo";
    public static final String COLUMN_ES_MIA = "es_mia";
    public static final String COLUMN_ID_TIPO_PROBLEMA = "id_tipo_problema";
    public static final String COLUMN_UBICACION = "ubicacion";
    public static final String COLUMN_DETALLE_UBICACION = "detalle_ubicacion";
    public static final String COLUMN_LATITUD = "latitud";
    public static final String COLUMN_LONGITUD = "longitud";
    public static final String COLUMN_AUTOR = "autor";
    /*
    evento
     */
    public static final String TABLE_EVENTOS = "eventos";
    public static final String COLUMN_ID_EVENTO = "id_evento";
    public static final String COLUMN_ID_TIPO_EVENTO = "id_tipo_evento";
    public static final String COLUMN_FECHA_EVENTO = "fecha_evento";
    public static final String COLUMN_TIPO_EVENTO = "tipo_evento";

    private static final String SQL_CREATE_HABITANTES =
            "CREATE TABLE " + TABLE_HABITANTES + " (" +
                    COLUMN_ID_HABITANTE + " INTEGER PRIMARY KEY, " +
                    COLUMN_ID_USUARIO + " INTEGER NOT NULL, " +
                    COLUMN_NOMBRE + " TEXT NOT NULL, " +
                    COLUMN_CORREO + " TEXT NOT NULL, " +
                    COLUMN_FECHA_REGISTRO + " TEXT, " +
                    COLUMN_ID_ESTADO + " INTEGER NOT NULL);";

    private static final String SQL_CREATE_REPRESENTANTES =
            "CREATE TABLE " + TABLE_REPRESENTANTES + " (" +
                    COLUMN_ID_REPRESENTANTE + " INTEGER PRIMARY KEY, " +
                    COLUMN_ID_USUARIO + " INTEGER NOT NULL, " +
                    COLUMN_NOMBRE + " TEXT NOT NULL, " +
                    COLUMN_CORREO + " TEXT NOT NULL, " +
                    COLUMN_FECHA_REGISTRO + " TEXT, " +
                    COLUMN_VIGENCIA + " TEXT, " +
                    COLUMN_ID_ESTADO + " INTEGER NOT NULL, " +
                    COLUMN_ID_COMUNIDAD + " INTEGER NOT NULL, " +
                    COLUMN_ID_ESTADO_COMUNIDAD + " INTEGER NOT NULL, " +
                    COLUMN_ESTADO_COMUNIDAD + " TEXT);";

    private static final String SQL_CREATE_INTEGRANTES =
            "CREATE TABLE " + TABLE_INTEGRANTES + " (" +
                    COLUMN_ID_INTEGRANTE + " INTEGER PRIMARY KEY, " +
                    COLUMN_ID_ESTADO + " INTEGER NOT NULL, " +
                    COLUMN_ID_COMUNIDAD + " INTEGER NOT NULL, " +
                    COLUMN_SILENCIADO + " INTEGER NOT NULL, " +
                    COLUMN_FECHA_SOLICITUD + " TEXT, " +
                    COLUMN_ESTADO + " TEXT, " +
                    COLUMN_COMUNIDAD + " TEXT);";

    private static final String SQL_CREATE_COMUNIDADES =
            "CREATE TABLE " + TABLE_COMUNIDADES + " (" +
                    COLUMN_ID_COMUNIDAD + " INTEGER PRIMARY KEY, " +
                    COLUMN_NOMBRE + " TEXT, " +
                    COLUMN_DESCRIPCION + " TEXT, " +
                    COLUMN_CODIGO + " TEXT, " +
                    COLUMN_MAXIMO_HABITANTES + " INTEGER NOT NULL);";

    private static final String SQL_CREATE_PUBLICACIONES =
            "CREATE TABLE " + TABLE_PUBLICACIONES + " (" +
                    COLUMN_ID_PUBLICACION + " INTEGER PRIMARY KEY, " +
                    COLUMN_ID_COMUNIDAD + " INTEGER NOT NULL, " +
                    COLUMN_TITULO + " TEXT, " +
                    COLUMN_DESCRIPCION + " TEXT, " +
                    COLUMN_FECHA_PUBLICACION + " TEXT);";

    private static final String SQL_CREATE_ENCUESTAS =
            "CREATE TABLE " + TABLE_ENCUESTAS + " (" +
                    COLUMN_ID_ENCUESTA + " INTEGER PRIMARY KEY, " +
                    COLUMN_ID_COMUNIDAD + " INTEGER NOT NULL, " +
                    COLUMN_TITULO + " TEXT, " +
                    COLUMN_FECHA_CREACION + " TEXT, " +
                    COLUMN_FECHA_CIERRE + " TEXT, " +
                    COLUMN_ABIERTA + " INTEGER NOT NULL, " +
                    COLUMN_TOTAL_VOTOS + " INTEGER NOT NULL, " +
                    COLUMN_MI_VOTO + " INTEGER);";

    private static final String SQL_CREATE_OPCIONES =
            "CREATE TABLE " + TABLE_OPCIONES + " (" +
                    COLUMN_ID_OPCION + " INTEGER PRIMARY KEY, " +
                    COLUMN_ID_ENCUESTA + " INTEGER NOT NULL, " +
                    COLUMN_ID_COMUNIDAD + " INTEGER NOT NULL, " +
                    COLUMN_OPCION + " TEXT, " +
                    COLUMN_TOTAL_VOTOS + " INTEGER NOT NULL);";

    private static final String SQL_CREATE_PETICIONES =
            "CREATE TABLE " + TABLE_PETICIONES + " (" +
                    COLUMN_ID_PETICION + " INTEGER PRIMARY KEY, " +
                    COLUMN_ID_COMUNIDAD + " INTEGER NOT NULL, " +
                    COLUMN_ID_HABITANTE + " INTEGER NOT NULL, " +
                    COLUMN_ID_TIPO_PROBLEMA + " INTEGER NOT NULL, " +
                    COLUMN_ID_ESTATUS + " INTEGER NOT NULL, " +
                    COLUMN_TITULO + " TEXT, " +
                    COLUMN_DESCRIPCION + " TEXT, " +
                    COLUMN_TIPO_PROBLEMA + " TEXT, " +
                    COLUMN_ESTATUS + " TEXT, " +
                    COLUMN_UBICACION + " TEXT, " +
                    COLUMN_DETALLE_UBICACION + " TEXT, " +
                    COLUMN_LATITUD + " REAL, " +
                    COLUMN_LONGITUD + " REAL, " +
                    COLUMN_AUTOR + " TEXT, " +
                    COLUMN_TOTAL_APOYOS + " INTEGER NOT NULL, " +
                    COLUMN_MI_APOYO + " INTEGER NOT NULL, " +
                    COLUMN_ES_MIA + " INTEGER NOT NULL, " +
                    COLUMN_FECHA_CREACION + " TEXT);";

    private static final String SQL_CREATE_EVENTOS =
            "CREATE TABLE " + TABLE_EVENTOS + " (" +
                    COLUMN_ID_EVENTO + " INTEGER PRIMARY KEY, " +
                    COLUMN_ID_COMUNIDAD + " INTEGER NOT NULL, " +
                    COLUMN_ID_TIPO_EVENTO + " INTEGER NOT NULL, " +
                    COLUMN_TITULO + " TEXT, " +
                    COLUMN_DESCRIPCION + " TEXT, " +
                    COLUMN_FECHA_EVENTO + " TEXT, " +
                    COLUMN_FECHA_CREACION + " TEXT, " +
                    COLUMN_TIPO_EVENTO + " TEXT);";

    private static final String SQL_CREATE_INTEGRANTES_COMUNIDAD =
            "CREATE TABLE " + TABLE_INTEGRANTES_COMUNIDAD + " (" +
                    COLUMN_ID_INTEGRANTE + " INTEGER PRIMARY KEY, " +
                    COLUMN_ID_COMUNIDAD + " INTEGER NOT NULL, " +
                    COLUMN_ID_HABITANTE + " INTEGER NOT NULL, " +
                    COLUMN_ID_ESTADO + " INTEGER NOT NULL, " +
                    COLUMN_SILENCIADO + " INTEGER NOT NULL, " +
                    COLUMN_FECHA_SOLICITUD + " TEXT, " +
                    COLUMN_FECHA_INGRESO + " TEXT, " +
                    COLUMN_ESTADO + " TEXT, " +
                    COLUMN_NOMBRE + " TEXT, " +
                    COLUMN_CORREO + " TEXT);";

    public VecindexDbHelper(Context context){
        super(context, NOMBRE_BD, null, VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(SQL_CREATE_HABITANTES);
        db.execSQL(SQL_CREATE_INTEGRANTES);
        db.execSQL(SQL_CREATE_COMUNIDADES);
        db.execSQL(SQL_CREATE_PUBLICACIONES);
        db.execSQL(SQL_CREATE_ENCUESTAS);
        db.execSQL(SQL_CREATE_OPCIONES);
        db.execSQL(SQL_CREATE_PETICIONES);
        db.execSQL(SQL_CREATE_EVENTOS);
        db.execSQL(SQL_CREATE_REPRESENTANTES);
        db.execSQL(SQL_CREATE_INTEGRANTES_COMUNIDAD);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HABITANTES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_INTEGRANTES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_COMUNIDADES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PUBLICACIONES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ENCUESTAS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_OPCIONES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PETICIONES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EVENTOS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_REPRESENTANTES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_INTEGRANTES_COMUNIDAD);
        onCreate(db);
    }
}
