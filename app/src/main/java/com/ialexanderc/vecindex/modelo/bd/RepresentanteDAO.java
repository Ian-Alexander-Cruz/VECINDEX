package com.ialexanderc.vecindex.modelo.bd;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.ialexanderc.vecindex.modelo.representante.Representante;

public class RepresentanteDAO {
    private final VecindexDbHelper dbHelper;

    public RepresentanteDAO(Context context){
        this.dbHelper = new VecindexDbHelper(context);
    }

    public void guardar(Representante representante){
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues valores = new ContentValues();
        valores.put(VecindexDbHelper.COLUMN_ID_REPRESENTANTE, representante.getId_representante());
        valores.put(VecindexDbHelper.COLUMN_ID_USUARIO, representante.getId_usuario());
        valores.put(VecindexDbHelper.COLUMN_NOMBRE, representante.getNombre());
        valores.put(VecindexDbHelper.COLUMN_CORREO, representante.getCorreo());
        valores.put(VecindexDbHelper.COLUMN_FECHA_REGISTRO, representante.getFecha_registro());
        valores.put(VecindexDbHelper.COLUMN_VIGENCIA, representante.getVigencia());
        valores.put(VecindexDbHelper.COLUMN_ID_ESTADO, representante.getId_estado());
        valores.put(VecindexDbHelper.COLUMN_ID_COMUNIDAD, representante.getId_comunidad());
        valores.put(VecindexDbHelper.COLUMN_ID_ESTADO_COMUNIDAD, representante.getId_estado_comunidad());
        valores.put(VecindexDbHelper.COLUMN_ESTADO_COMUNIDAD, representante.getEstado_comunidad());

        db.delete(VecindexDbHelper.TABLE_REPRESENTANTES, null, null);
        db.insert(VecindexDbHelper.TABLE_REPRESENTANTES, null, valores);
    }

    public Representante obtener(){
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String[] columnas = {
                VecindexDbHelper.COLUMN_ID_REPRESENTANTE,
                VecindexDbHelper.COLUMN_ID_USUARIO,
                VecindexDbHelper.COLUMN_NOMBRE,
                VecindexDbHelper.COLUMN_CORREO,
                VecindexDbHelper.COLUMN_FECHA_REGISTRO,
                VecindexDbHelper.COLUMN_VIGENCIA,
                VecindexDbHelper.COLUMN_ID_ESTADO,
                VecindexDbHelper.COLUMN_ID_COMUNIDAD,
                VecindexDbHelper.COLUMN_ID_ESTADO_COMUNIDAD,
                VecindexDbHelper.COLUMN_ESTADO_COMUNIDAD
        };

        Cursor cursor = db.query(VecindexDbHelper.TABLE_REPRESENTANTES, columnas, null, null, null, null, null);
        Representante representante = null;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                int idRepresentante = cursor.getInt(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_ID_REPRESENTANTE));
                int idUsuario = cursor.getInt(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_ID_USUARIO));
                String nombre = cursor.getString(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_NOMBRE));
                String correo = cursor.getString(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_CORREO));
                String fechaRegistro = cursor.getString(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_FECHA_REGISTRO));
                String vigencia = cursor.getString(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_VIGENCIA));
                int idEstado = cursor.getInt(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_ID_ESTADO));

                representante = new Representante(idUsuario, "representante", nombre, correo, null, fechaRegistro, idRepresentante, null, vigencia, idEstado);
                representante.setComunidad(
                        cursor.getInt(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_ID_COMUNIDAD)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_ID_ESTADO_COMUNIDAD)),
                        cursor.getString(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_ESTADO_COMUNIDAD)));
            }
            cursor.close();
        }
        return representante;
    }

    public void borrar(){
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(VecindexDbHelper.TABLE_REPRESENTANTES, null, null);
    }

    public void cerrar(){
        dbHelper.close();
    }

}
