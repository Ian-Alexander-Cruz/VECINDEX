package com.ialexanderc.vecindex.modelo.bd;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class VecindexDbHelper extends SQLiteOpenHelper {
    public static final String NOMBRE_BD = "Vecindex.db";
    public static final int VERSION = 1;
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
    integrante
     */
    public static final String TABLE_INTEGRANTES = "integrantes";
    public static final String COLUMN_ID_INTEGRANTE = "id_integrante";
    public static final String COLUMN_ID_COMUNIDAD = "id_comunidad";
    public static final String COLUMN_SILENCIADO = "silenciado";
    public static final String COLUMN_FECHA_SOLICITUD = "fecha_solicitud";
    public static final String COLUMN_ESTADO = "estado";
    public static final String COLUMN_COMUNIDAD = "comunidad";

    private static final String SQL_CREATE_HABITANTES =
            "CREATE TABLE " + TABLE_HABITANTES + " (" +
                    COLUMN_ID_HABITANTE + " INTEGER PRIMARY KEY, " +
                    COLUMN_ID_USUARIO + " INTEGER NOT NULL, " +
                    COLUMN_NOMBRE + " TEXT NOT NULL, " +
                    COLUMN_CORREO + " TEXT NOT NULL, " +
                    COLUMN_FECHA_REGISTRO + " TEXT, " +
                    COLUMN_ID_ESTADO + " INTEGER NOT NULL);";

    private static final String SQL_CREATE_INTEGRANTES =
            "CREATE TABLE " + TABLE_INTEGRANTES + " (" +
                    COLUMN_ID_INTEGRANTE + " INTEGER PRIMARY KEY, " +
                    COLUMN_ID_ESTADO + " INTEGER NOT NULL, " +
                    COLUMN_ID_COMUNIDAD + " INTEGER NOT NULL, " +
                    COLUMN_SILENCIADO + " INTEGER NOT NULL, " +
                    COLUMN_FECHA_SOLICITUD + " TEXT, " +
                    COLUMN_ESTADO + " TEXT, " +
                    COLUMN_COMUNIDAD + " TEXT);";

    public VecindexDbHelper(Context context){
        super(context, NOMBRE_BD, null, VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(SQL_CREATE_HABITANTES);
        db.execSQL(SQL_CREATE_INTEGRANTES);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HABITANTES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_INTEGRANTES);
        onCreate(db);
    }
}
