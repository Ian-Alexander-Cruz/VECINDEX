package com.ialexanderc.vecindex.modelo.bd;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.ialexanderc.vecindex.modelo.representante.Integrante;

import java.util.ArrayList;
import java.util.List;

public class IntegranteComunidadDAO {
    private final VecindexDbHelper dbHelper;

    public IntegranteComunidadDAO(Context context){
        this.dbHelper = new VecindexDbHelper(context);
    }

    public void reemplazar(List<Integrante> integrantes){
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(VecindexDbHelper.TABLE_INTEGRANTES_COMUNIDAD, null, null);
        for(Integrante integrante : integrantes){
            ContentValues valores = new ContentValues();
            valores.put(VecindexDbHelper.COLUMN_ID_INTEGRANTE, integrante.getId_integrante());
            valores.put(VecindexDbHelper.COLUMN_ID_COMUNIDAD, integrante.getId_comunidad());
            valores.put(VecindexDbHelper.COLUMN_ID_HABITANTE, integrante.getId_habitante());
            valores.put(VecindexDbHelper.COLUMN_ID_ESTADO, integrante.getId_estado());
            valores.put(VecindexDbHelper.COLUMN_SILENCIADO, integrante.isSilenciado() ? 1 : 0);
            valores.put(VecindexDbHelper.COLUMN_FECHA_SOLICITUD, integrante.getFecha_solicitud());
            valores.put(VecindexDbHelper.COLUMN_FECHA_INGRESO, integrante.getFecha_ingreso());
            valores.put(VecindexDbHelper.COLUMN_ESTADO, integrante.getEstado());
            valores.put(VecindexDbHelper.COLUMN_NOMBRE, integrante.getNombre());
            valores.put(VecindexDbHelper.COLUMN_CORREO, integrante.getCorreo());
            db.insert(VecindexDbHelper.TABLE_INTEGRANTES_COMUNIDAD, null, valores);
        }
    }

    public List<Integrante> obtener(){
        List<Integrante> lista = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String[] columnas = {
                VecindexDbHelper.COLUMN_ID_INTEGRANTE,
                VecindexDbHelper.COLUMN_ID_COMUNIDAD,
                VecindexDbHelper.COLUMN_ID_HABITANTE,
                VecindexDbHelper.COLUMN_ID_ESTADO,
                VecindexDbHelper.COLUMN_SILENCIADO,
                VecindexDbHelper.COLUMN_FECHA_SOLICITUD,
                VecindexDbHelper.COLUMN_FECHA_INGRESO,
                VecindexDbHelper.COLUMN_ESTADO,
                VecindexDbHelper.COLUMN_NOMBRE,
                VecindexDbHelper.COLUMN_CORREO
        };

        Cursor cursor = db.query(VecindexDbHelper.TABLE_INTEGRANTES_COMUNIDAD, columnas,
                null, null, null, null, VecindexDbHelper.COLUMN_ID_INTEGRANTE + " ASC");

        if(cursor != null){
            while(cursor.moveToNext()){
                lista.add(new Integrante(
                        cursor.getInt(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_ID_INTEGRANTE)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_ID_COMUNIDAD)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_ID_HABITANTE)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_ID_ESTADO)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_SILENCIADO)) == 1,
                        cursor.getString(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_FECHA_SOLICITUD)),
                        cursor.getString(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_FECHA_INGRESO)),
                        cursor.getString(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_ESTADO)),
                        cursor.getString(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_NOMBRE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_CORREO))));
            }
            cursor.close();
        }
        return lista;
    }

    public void borrar(){
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(VecindexDbHelper.TABLE_INTEGRANTES_COMUNIDAD, null, null);
    }

    public void borrar(int idIntegrante){
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(VecindexDbHelper.TABLE_INTEGRANTES_COMUNIDAD, VecindexDbHelper.COLUMN_ID_INTEGRANTE + " = ?", new String[]{String.valueOf(idIntegrante)});
    }

    public void cerrar(){
        dbHelper.close();
    }
}
