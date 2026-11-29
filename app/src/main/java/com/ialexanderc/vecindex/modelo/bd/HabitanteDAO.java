package com.ialexanderc.vecindex.modelo.bd;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.ialexanderc.vecindex.modelo.habitante.Habitante;

public class HabitanteDAO {
    private final VecindexDbHelper dbHelper;

    public HabitanteDAO(Context context){
        this.dbHelper = new VecindexDbHelper(context);
    }

    public void guardar(Habitante habitante){
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues valores = new ContentValues();
        valores.put(VecindexDbHelper.COLUMN_ID_HABITANTE, habitante.getId_habitante());
        valores.put(VecindexDbHelper.COLUMN_ID_USUARIO, habitante.getId_usuario());
        valores.put(VecindexDbHelper.COLUMN_NOMBRE, habitante.getNombre());
        valores.put(VecindexDbHelper.COLUMN_CORREO, habitante.getCorreo());
        valores.put(VecindexDbHelper.COLUMN_FECHA_REGISTRO, habitante.getFecha_registro());
        valores.put(VecindexDbHelper.COLUMN_ID_ESTADO, habitante.getId_estado());

        db.delete(VecindexDbHelper.TABLE_HABITANTES, null, null);
        db.insert(VecindexDbHelper.TABLE_HABITANTES, null, valores);
    }

    public Habitante obtener(){
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String[] columnas = {
                VecindexDbHelper.COLUMN_ID_HABITANTE,
                VecindexDbHelper.COLUMN_ID_USUARIO,
                VecindexDbHelper.COLUMN_NOMBRE,
                VecindexDbHelper.COLUMN_CORREO,
                VecindexDbHelper.COLUMN_FECHA_REGISTRO,
                VecindexDbHelper.COLUMN_ID_ESTADO
        };

        Cursor cursor = db.query(VecindexDbHelper.TABLE_HABITANTES, columnas, null, null, null, null, null);
        Habitante habitante = null;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                int idHabitante = cursor.getInt(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_ID_HABITANTE));
                int idUsuario = cursor.getInt(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_ID_USUARIO));
                String nombre = cursor.getString(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_NOMBRE));
                String correo = cursor.getString(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_CORREO));
                String fechaRegistro = cursor.getString(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_FECHA_REGISTRO));
                int idEstado = cursor.getInt(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_ID_ESTADO));

                habitante = new Habitante(idUsuario, "habitante", nombre, correo, null, fechaRegistro, idHabitante, idEstado);
            }
            cursor.close();
        }
        return habitante;
    }

    public void borrar(){
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(VecindexDbHelper.TABLE_HABITANTES, null, null);
    }

    public void cerrar(){
        dbHelper.close();
    }
}
