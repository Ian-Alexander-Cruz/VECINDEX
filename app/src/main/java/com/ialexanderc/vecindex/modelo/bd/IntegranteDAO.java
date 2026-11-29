package com.ialexanderc.vecindex.modelo.bd;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.ialexanderc.vecindex.modelo.habitante.Membresia;

import java.util.ArrayList;
import java.util.List;

public class IntegranteDAO {
    private final VecindexDbHelper dbHelper;

    public IntegranteDAO(Context context){
        this.dbHelper = new VecindexDbHelper(context);
    }

    public void reemplazar(List<Membresia> membresias){
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(VecindexDbHelper.TABLE_INTEGRANTES, null, null);
        for(Membresia membresia: membresias){
            db.insert(VecindexDbHelper.TABLE_INTEGRANTES, null, valores(membresia));
        }
    }

    public void guardar(Membresia membresia){
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.insert(VecindexDbHelper.TABLE_INTEGRANTES, null, valores(membresia));
    }

    private ContentValues valores(Membresia membresia){
        ContentValues valores = new ContentValues();
        valores.put(VecindexDbHelper.COLUMN_ID_INTEGRANTE, membresia.getId_integrante());
        valores.put(VecindexDbHelper.COLUMN_ID_ESTADO, membresia.getId_estado());
        valores.put(VecindexDbHelper.COLUMN_ID_COMUNIDAD, membresia.getId_comunidad());
        valores.put(VecindexDbHelper.COLUMN_SILENCIADO, membresia.isSilenciado() ? 1 : 0);
        valores.put(VecindexDbHelper.COLUMN_FECHA_SOLICITUD, membresia.getFecha_solicitud());
        valores.put(VecindexDbHelper.COLUMN_ESTADO, membresia.getEstado());
        valores.put(VecindexDbHelper.COLUMN_COMUNIDAD, membresia.getComunidad());
        return valores;
    }

    public List<Membresia> obtenerMembresias(){
        return obtener(VecindexDbHelper.COLUMN_ID_ESTADO + " = ?");
    }

    public List<Membresia> obtenerSolicitudes(){
        return obtener(VecindexDbHelper.COLUMN_ID_ESTADO + " != ?");
    }

    private List<Membresia> obtener(String seleccion){
        List<Membresia> lista = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String[] columnas = {
                VecindexDbHelper.COLUMN_ID_INTEGRANTE,
                VecindexDbHelper.COLUMN_ID_ESTADO,
                VecindexDbHelper.COLUMN_ID_COMUNIDAD,
                VecindexDbHelper.COLUMN_SILENCIADO,
                VecindexDbHelper.COLUMN_FECHA_SOLICITUD,
                VecindexDbHelper.COLUMN_ESTADO,
                VecindexDbHelper.COLUMN_COMUNIDAD
        };

        Cursor cursor = db.query(VecindexDbHelper.TABLE_INTEGRANTES, columnas,
                seleccion, new String[]{"1"}, null, null, VecindexDbHelper.COLUMN_COMUNIDAD + " ASC");

        if (cursor != null) {
            while (cursor.moveToNext()) {
                int idIntegrante = cursor.getInt(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_ID_INTEGRANTE));
                int idEstado = cursor.getInt(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_ID_ESTADO));
                int idComunidad = cursor.getInt(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_ID_COMUNIDAD));
                boolean silenciado = cursor.getInt(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_SILENCIADO)) == 1;
                String fechaSolicitud = cursor.getString(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_FECHA_SOLICITUD));
                String estado = cursor.getString(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_ESTADO));
                String comunidad = cursor.getString(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_COMUNIDAD));

                lista.add(new Membresia(idIntegrante, idEstado, idComunidad, silenciado, fechaSolicitud, estado, comunidad));
            }
            cursor.close();
        }
        return lista;
    }

    public void borrar(){
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(VecindexDbHelper.TABLE_INTEGRANTES, null, null);
    }

    public void borrar(int idIntegrante){
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(VecindexDbHelper.TABLE_INTEGRANTES, VecindexDbHelper.COLUMN_ID_INTEGRANTE + " = ?", new String[]{String.valueOf(idIntegrante)});
    }

    public void cerrar(){
        dbHelper.close();
    }
}


