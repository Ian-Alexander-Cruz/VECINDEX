package com.ialexanderc.vecindex.modelo.bd;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.ialexanderc.vecindex.modelo.general.Comunidad;

public class ComunidadDAO {
    private final VecindexDbHelper dbHelper;

    public ComunidadDAO(Context context){
        this.dbHelper = new VecindexDbHelper(context);
    }

    public void reemplazar(Comunidad comunidad){
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(VecindexDbHelper.TABLE_COMUNIDADES, VecindexDbHelper.COLUMN_ID_COMUNIDAD + " = ?",
                new String[]{String.valueOf(comunidad.getId_comunidad())});
        ContentValues valores = new ContentValues();
        valores.put(VecindexDbHelper.COLUMN_ID_COMUNIDAD, comunidad.getId_comunidad());
        valores.put(VecindexDbHelper.COLUMN_NOMBRE, comunidad.getNombre());
        valores.put(VecindexDbHelper.COLUMN_DESCRIPCION, comunidad.getDescripcion());
        valores.put(VecindexDbHelper.COLUMN_CODIGO, comunidad.getCodigo());
        valores.put(VecindexDbHelper.COLUMN_MAXIMO_HABITANTES, comunidad.getMaximo_habitantes());
        db.insert(VecindexDbHelper.TABLE_COMUNIDADES, null, valores);
    }

    public Comunidad obtener(int idComunidad){
        Comunidad comunidad = null;
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String[] columnas = {
                VecindexDbHelper.COLUMN_ID_COMUNIDAD,
                VecindexDbHelper.COLUMN_NOMBRE,
                VecindexDbHelper.COLUMN_DESCRIPCION,
                VecindexDbHelper.COLUMN_CODIGO,
                VecindexDbHelper.COLUMN_MAXIMO_HABITANTES
        };

        Cursor cursor = db.query(VecindexDbHelper.TABLE_COMUNIDADES, columnas,
                VecindexDbHelper.COLUMN_ID_COMUNIDAD + " = ?", new String[]{String.valueOf(idComunidad)},
                null, null, null);

        if(cursor != null) {
            if(cursor.moveToFirst()){
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_ID_COMUNIDAD));
                String nombre = cursor.getString(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_NOMBRE));
                String descripcion = cursor.getString(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_DESCRIPCION));
                String codigo = cursor.getString(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_CODIGO));
                int maximo = cursor.getInt(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_MAXIMO_HABITANTES));

                comunidad = new Comunidad(id, nombre, descripcion, codigo, null, null, maximo);
            }
            cursor.close();
        }
        return comunidad;
    }

    public void borrar(){
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(VecindexDbHelper.TABLE_COMUNIDADES, null, null);
    }

    public void cerrar(){
        dbHelper.close();
    }
}
