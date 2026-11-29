package com.ialexanderc.vecindex.modelo.bd;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.ialexanderc.vecindex.modelo.general.Publicacion;

import java.util.ArrayList;
import java.util.List;

public class PublicacionDAO {

    private final VecindexDbHelper dbHelper;

    public PublicacionDAO(Context context){
        this.dbHelper = new VecindexDbHelper(context);
    }

    public void reemplazar(int idComunidad, List<Publicacion> publicaciones){
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(VecindexDbHelper.TABLE_PUBLICACIONES, VecindexDbHelper.COLUMN_ID_COMUNIDAD + " = ?",
                new String[]{String.valueOf(idComunidad)});
        for(Publicacion publicacion: publicaciones){
            ContentValues valores = new ContentValues();
            valores.put(VecindexDbHelper.COLUMN_ID_PUBLICACION, publicacion.getId_publicacion());
            valores.put(VecindexDbHelper.COLUMN_ID_COMUNIDAD, idComunidad);
            valores.put(VecindexDbHelper.COLUMN_TITULO, publicacion.getTitulo());
            valores.put(VecindexDbHelper.COLUMN_DESCRIPCION, publicacion.getDescripcion());
            valores.put(VecindexDbHelper.COLUMN_FECHA_PUBLICACION, publicacion.getFecha_publicacion());
            db.insert(VecindexDbHelper.TABLE_PUBLICACIONES, null, valores);
        }
    }

    public List<Publicacion> obtener(int idComunidad){
        List<Publicacion> lista = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String[] columnas = {
                VecindexDbHelper.COLUMN_ID_PUBLICACION,
                VecindexDbHelper.COLUMN_TITULO,
                VecindexDbHelper.COLUMN_DESCRIPCION,
                VecindexDbHelper.COLUMN_FECHA_PUBLICACION
        };

        Cursor cursor = db.query(VecindexDbHelper.TABLE_PUBLICACIONES, columnas,
                VecindexDbHelper.COLUMN_ID_COMUNIDAD + " = ?", new String[]{String.valueOf(idComunidad)},
                null, null, VecindexDbHelper.COLUMN_FECHA_PUBLICACION + " DESC");

        if (cursor != null) {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_ID_PUBLICACION));
                String titulo = cursor.getString(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_TITULO));
                String descripcion = cursor.getString(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_DESCRIPCION));
                String fecha = cursor.getString(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_FECHA_PUBLICACION));

                lista.add(new Publicacion(id, idComunidad, titulo, descripcion, null, fecha));
            }
            cursor.close();
        }
        return lista;
    }

    public void borrar(){
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(VecindexDbHelper.TABLE_PUBLICACIONES, null, null);
    }

    public void cerrar(){
        dbHelper.close();
    }
}
