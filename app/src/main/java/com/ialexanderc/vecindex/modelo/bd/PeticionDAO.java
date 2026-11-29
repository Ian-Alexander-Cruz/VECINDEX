package com.ialexanderc.vecindex.modelo.bd;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.ialexanderc.vecindex.modelo.general.Peticion;

import java.util.ArrayList;
import java.util.List;

public class PeticionDAO {
    private final VecindexDbHelper dbHelper;

    public PeticionDAO(Context context){
        this.dbHelper = new VecindexDbHelper(context);
    }

    public void reemplazar(int idComunidad, List<Peticion> peticiones){
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(VecindexDbHelper.TABLE_PETICIONES, VecindexDbHelper.COLUMN_ID_COMUNIDAD + " = ?",
                new String[]{String.valueOf(idComunidad)});
        for(Peticion peticion: peticiones){
            insertar(db, idComunidad, peticion);
        }
    }

    public void guardar(Peticion peticion){
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(VecindexDbHelper.TABLE_PETICIONES, VecindexDbHelper.COLUMN_ID_PETICION + " = ?",
                new String[]{String.valueOf(peticion.getId_peticion())});
        insertar(db, peticion.getId_comunidad(), peticion);
    }

    private void insertar(SQLiteDatabase db, int idComunidad, Peticion peticion){
        ContentValues valores = new ContentValues();
        valores.put(VecindexDbHelper.COLUMN_ID_PETICION, peticion.getId_peticion());
        valores.put(VecindexDbHelper.COLUMN_ID_COMUNIDAD, idComunidad);
        valores.put(VecindexDbHelper.COLUMN_ID_HABITANTE, peticion.getId_habitante());
        valores.put(VecindexDbHelper.COLUMN_ID_TIPO_PROBLEMA, peticion.getId_tipo_problema());
        valores.put(VecindexDbHelper.COLUMN_ID_ESTATUS, peticion.getId_estatus());
        valores.put(VecindexDbHelper.COLUMN_TITULO, peticion.getTitulo());
        valores.put(VecindexDbHelper.COLUMN_DESCRIPCION, peticion.getDescripcion());
        valores.put(VecindexDbHelper.COLUMN_TIPO_PROBLEMA, peticion.getTipo_problema());
        valores.put(VecindexDbHelper.COLUMN_ESTATUS, peticion.getEstatus());
        valores.put(VecindexDbHelper.COLUMN_UBICACION, peticion.getUbicacion());
        valores.put(VecindexDbHelper.COLUMN_DETALLE_UBICACION, peticion.getDetalle_ubicacion());
        valores.put(VecindexDbHelper.COLUMN_LATITUD, peticion.getLatitud());
        valores.put(VecindexDbHelper.COLUMN_LONGITUD, peticion.getLongitud());
        valores.put(VecindexDbHelper.COLUMN_AUTOR, peticion.getAutor());
        valores.put(VecindexDbHelper.COLUMN_TOTAL_APOYOS, peticion.getTotal_apoyos());
        valores.put(VecindexDbHelper.COLUMN_MI_APOYO, peticion.isMi_apoyo() ? 1 : 0);
        valores.put(VecindexDbHelper.COLUMN_ES_MIA, peticion.isEs_mia() ? 1 : 0);
        valores.put(VecindexDbHelper.COLUMN_FECHA_CREACION, peticion.getFecha_creacion());
        db.insert(VecindexDbHelper.TABLE_PETICIONES, null, valores);
    }

    public List<Peticion> obtener(int idComunidad){
        List<Peticion> lista = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String[] columnas = {
                VecindexDbHelper.COLUMN_ID_PETICION,
                VecindexDbHelper.COLUMN_ID_HABITANTE,
                VecindexDbHelper.COLUMN_ID_TIPO_PROBLEMA,
                VecindexDbHelper.COLUMN_ID_ESTATUS,
                VecindexDbHelper.COLUMN_TITULO,
                VecindexDbHelper.COLUMN_DESCRIPCION,
                VecindexDbHelper.COLUMN_TIPO_PROBLEMA,
                VecindexDbHelper.COLUMN_ESTATUS,
                VecindexDbHelper.COLUMN_UBICACION,
                VecindexDbHelper.COLUMN_DETALLE_UBICACION,
                VecindexDbHelper.COLUMN_LATITUD,
                VecindexDbHelper.COLUMN_LONGITUD,
                VecindexDbHelper.COLUMN_AUTOR,
                VecindexDbHelper.COLUMN_TOTAL_APOYOS,
                VecindexDbHelper.COLUMN_MI_APOYO,
                VecindexDbHelper.COLUMN_ES_MIA,
                VecindexDbHelper.COLUMN_FECHA_CREACION
        };

        Cursor cursor = db.query(VecindexDbHelper.TABLE_PETICIONES, columnas,
                VecindexDbHelper.COLUMN_ID_COMUNIDAD + " = ?", new String[]{String.valueOf(idComunidad)},
                null, null, VecindexDbHelper.COLUMN_FECHA_CREACION + " DESC");

        if (cursor != null) {
            while (cursor.moveToNext()) {
                int indiceLat = cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_LATITUD);
                int indiceLng = cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_LONGITUD);
                lista.add(new Peticion(
                        cursor.getInt(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_ID_PETICION)),
                        idComunidad,
                        cursor.getInt(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_ID_HABITANTE)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_ID_TIPO_PROBLEMA)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_ID_ESTATUS)),
                        cursor.getString(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_TITULO)),
                        cursor.getString(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_DESCRIPCION)),
                        cursor.getString(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_TIPO_PROBLEMA)),
                        cursor.getString(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_ESTATUS)),
                        cursor.getString(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_UBICACION)),
                        cursor.getString(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_DETALLE_UBICACION)),
                        cursor.isNull(indiceLat) ? null : cursor.getDouble(indiceLat),
                        cursor.isNull(indiceLng) ? null : cursor.getDouble(indiceLng),
                        cursor.getString(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_AUTOR)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_TOTAL_APOYOS)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_MI_APOYO)) == 1,
                        cursor.getInt(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_ES_MIA)) == 1,
                        cursor.getString(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_FECHA_CREACION))));
            }
            cursor.close();
        }
        return lista;
    }

    public void borrar(){
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(VecindexDbHelper.TABLE_PETICIONES, null, null);
    }

    public void borrar(int idPeticion){
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(VecindexDbHelper.TABLE_PETICIONES, VecindexDbHelper.COLUMN_ID_PETICION + " = ?",
                new String[]{String.valueOf(idPeticion)});
    }

    public void cerrar(){
        dbHelper.close();
    }
}
