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
            ContentValues valores = new ContentValues();
            valores.put(VecindexDbHelper.COLUMN_ID_PETICION, peticion.getId_peticion());
            valores.put(VecindexDbHelper.COLUMN_ID_COMUNIDAD, idComunidad);
            valores.put(VecindexDbHelper.COLUMN_ID_ESTATUS, peticion.getId_estatus());
            valores.put(VecindexDbHelper.COLUMN_TITULO, peticion.getTitulo());
            valores.put(VecindexDbHelper.COLUMN_DESCRIPCION, peticion.getDescripcion());
            valores.put(VecindexDbHelper.COLUMN_TIPO_PROBLEMA, peticion.getTipo_problema());
            valores.put(VecindexDbHelper.COLUMN_ESTATUS, peticion.getEstatus());
            valores.put(VecindexDbHelper.COLUMN_TOTAL_APOYOS, peticion.getTotal_apoyos());
            valores.put(VecindexDbHelper.COLUMN_MI_APOYO, peticion.isMi_apoyo() ? 1 : 0);
            valores.put(VecindexDbHelper.COLUMN_ES_MIA, peticion.isEs_mia() ? 1 : 0);
            valores.put(VecindexDbHelper.COLUMN_FECHA_CREACION, peticion.getFecha_creacion());
            db.insert(VecindexDbHelper.TABLE_PETICIONES, null, valores);
        }
    }

    public List<Peticion> obtener(int idComunidad){
        List<Peticion> lista = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String[] columnas = {
                VecindexDbHelper.COLUMN_ID_PETICION,
                VecindexDbHelper.COLUMN_ID_ESTATUS,
                VecindexDbHelper.COLUMN_TITULO,
                VecindexDbHelper.COLUMN_DESCRIPCION,
                VecindexDbHelper.COLUMN_TIPO_PROBLEMA,
                VecindexDbHelper.COLUMN_ESTATUS,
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
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_ID_PETICION));
                int idEstatus = cursor.getInt(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_ID_ESTATUS));
                String titulo = cursor.getString(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_TITULO));
                String descripcion = cursor.getString(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_DESCRIPCION));
                String tipoProblema = cursor.getString(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_TIPO_PROBLEMA));
                String estatus = cursor.getString(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_ESTATUS));
                int totalApoyos = cursor.getInt(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_TOTAL_APOYOS));
                boolean miApoyo = cursor.getInt(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_MI_APOYO)) == 1;
                boolean esMia = cursor.getInt(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_ES_MIA)) == 1;
                String fecha = cursor.getString(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_FECHA_CREACION));

                lista.add(new Peticion(id, idComunidad, idEstatus, titulo, descripcion, tipoProblema,
                        estatus, totalApoyos, miApoyo, esMia, fecha));
            }
            cursor.close();
        }
        return lista;
    }

    public void borrar(){
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(VecindexDbHelper.TABLE_PETICIONES, null, null);
    }

    public void cerrar(){
        dbHelper.close();
    }

}
