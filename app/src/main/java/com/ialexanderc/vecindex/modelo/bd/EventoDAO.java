package com.ialexanderc.vecindex.modelo.bd;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.ialexanderc.vecindex.modelo.general.Evento;

import java.util.ArrayList;
import java.util.List;

public class EventoDAO {
    private final VecindexDbHelper dbHelper;

    public EventoDAO(Context context){
        this.dbHelper = new VecindexDbHelper(context);
    }

    public void reemplazar(int idComunidad, List<Evento> eventos){
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(VecindexDbHelper.TABLE_EVENTOS, VecindexDbHelper.COLUMN_ID_COMUNIDAD + " = ?",
                new String[]{String.valueOf(idComunidad)});
        for(Evento evento: eventos){
            ContentValues valores = new ContentValues();
            valores.put(VecindexDbHelper.COLUMN_ID_EVENTO, evento.getIdEvento());
            valores.put(VecindexDbHelper.COLUMN_ID_COMUNIDAD, idComunidad);
            valores.put(VecindexDbHelper.COLUMN_ID_TIPO_EVENTO, evento.getIdTipoEvento());
            valores.put(VecindexDbHelper.COLUMN_TITULO, evento.getTitulo());
            valores.put(VecindexDbHelper.COLUMN_DESCRIPCION, evento.getDescripcion());
            valores.put(VecindexDbHelper.COLUMN_FECHA_EVENTO, evento.getFechaEvento());
            valores.put(VecindexDbHelper.COLUMN_FECHA_CREACION, evento.getFechaCreacion());
            valores.put(VecindexDbHelper.COLUMN_TIPO_EVENTO, evento.getTipoEvento());
            db.insert(VecindexDbHelper.TABLE_EVENTOS, null, valores);
        }
    }

    public List<Evento> obtener(int idComunidad){
        List<Evento> lista = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String[] columnas = {
                VecindexDbHelper.COLUMN_ID_EVENTO,
                VecindexDbHelper.COLUMN_ID_TIPO_EVENTO,
                VecindexDbHelper.COLUMN_TITULO,
                VecindexDbHelper.COLUMN_DESCRIPCION,
                VecindexDbHelper.COLUMN_FECHA_EVENTO,
                VecindexDbHelper.COLUMN_FECHA_CREACION,
                VecindexDbHelper.COLUMN_TIPO_EVENTO
        };

        Cursor cursor = db.query(VecindexDbHelper.TABLE_EVENTOS, columnas,
                VecindexDbHelper.COLUMN_ID_COMUNIDAD + " = ?", new String[]{String.valueOf(idComunidad)},
                null, null, VecindexDbHelper.COLUMN_FECHA_EVENTO + " DESC");

        if (cursor != null) {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_ID_EVENTO));
                int idTipo = cursor.getInt(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_ID_TIPO_EVENTO));
                String titulo = cursor.getString(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_TITULO));
                String descripcion = cursor.getString(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_DESCRIPCION));
                String fechaEvento = cursor.getString(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_FECHA_EVENTO));
                String fechaCreacion = cursor.getString(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_FECHA_CREACION));
                String tipo = cursor.getString(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_TIPO_EVENTO));

                lista.add(new Evento(id, idComunidad, idTipo, titulo, descripcion, fechaEvento, fechaCreacion, tipo));
            }
            cursor.close();
        }
        return lista;
    }

    public void borrar(){
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(VecindexDbHelper.TABLE_EVENTOS, null, null);
    }

    public void cerrar(){
        dbHelper.close();
    }

}
