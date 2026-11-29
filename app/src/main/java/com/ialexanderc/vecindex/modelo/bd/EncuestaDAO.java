package com.ialexanderc.vecindex.modelo.bd;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.ialexanderc.vecindex.modelo.general.Encuesta;
import com.ialexanderc.vecindex.modelo.general.OpcionEncuesta;

import java.util.ArrayList;
import java.util.List;

public class EncuestaDAO {

    private final VecindexDbHelper dbHelper;

    public EncuestaDAO(Context context){
        this.dbHelper = new VecindexDbHelper(context);
    }

    public void reemplazar(int idComunidad, List<Encuesta> encuestas){
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        String[] argumentos = {String.valueOf(idComunidad)};
        db.delete(VecindexDbHelper.TABLE_OPCIONES, VecindexDbHelper.COLUMN_ID_COMUNIDAD + " = ?", argumentos);
        db.delete(VecindexDbHelper.TABLE_ENCUESTAS, VecindexDbHelper.COLUMN_ID_COMUNIDAD + " = ?", argumentos);
        for(Encuesta encuesta: encuestas){
            insertar(db, idComunidad, encuesta);
        }
    }

    public void guardar(Encuesta encuesta){
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        String[] argumentos = {String.valueOf(encuesta.getId_encuesta())};
        db.delete(VecindexDbHelper.TABLE_OPCIONES, VecindexDbHelper.COLUMN_ID_ENCUESTA + " = ?", argumentos);
        db.delete(VecindexDbHelper.TABLE_ENCUESTAS, VecindexDbHelper.COLUMN_ID_ENCUESTA + " = ?", argumentos);
        insertar(db, encuesta.getId_comunidad(), encuesta);
    }

    private void insertar(SQLiteDatabase db, int idComunidad, Encuesta encuesta){
        ContentValues valores = new ContentValues();
        valores.put(VecindexDbHelper.COLUMN_ID_ENCUESTA, encuesta.getId_encuesta());
        valores.put(VecindexDbHelper.COLUMN_ID_COMUNIDAD, idComunidad);
        valores.put(VecindexDbHelper.COLUMN_TITULO, encuesta.getTitulo());
        valores.put(VecindexDbHelper.COLUMN_FECHA_CREACION, encuesta.getFecha_creacion());
        valores.put(VecindexDbHelper.COLUMN_FECHA_CIERRE, encuesta.getFecha_cierre());
        valores.put(VecindexDbHelper.COLUMN_ABIERTA, encuesta.isAbierta() ? 1 : 0);
        valores.put(VecindexDbHelper.COLUMN_TOTAL_VOTOS, encuesta.getTotal_votos());
        valores.put(VecindexDbHelper.COLUMN_MI_VOTO, encuesta.getMi_voto());
        db.insert(VecindexDbHelper.TABLE_ENCUESTAS, null, valores);

        if(encuesta.getOpciones() == null) return;
        for(OpcionEncuesta opcion: encuesta.getOpciones()){
            ContentValues valoresOpcion = new ContentValues();
            valoresOpcion.put(VecindexDbHelper.COLUMN_ID_OPCION, opcion.getId_opcion());
            valoresOpcion.put(VecindexDbHelper.COLUMN_ID_ENCUESTA, encuesta.getId_encuesta());
            valoresOpcion.put(VecindexDbHelper.COLUMN_ID_COMUNIDAD, idComunidad);
            valoresOpcion.put(VecindexDbHelper.COLUMN_OPCION, opcion.getOpcion());
            valoresOpcion.put(VecindexDbHelper.COLUMN_TOTAL_VOTOS, opcion.getTotal_votos());
            db.insert(VecindexDbHelper.TABLE_OPCIONES, null, valoresOpcion);
        }
    }

    public List<Encuesta> obtener(int idComunidad){
        List<Encuesta> lista = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String[] columnas = {
                VecindexDbHelper.COLUMN_ID_ENCUESTA,
                VecindexDbHelper.COLUMN_TITULO,
                VecindexDbHelper.COLUMN_FECHA_CREACION,
                VecindexDbHelper.COLUMN_FECHA_CIERRE,
                VecindexDbHelper.COLUMN_ABIERTA,
                VecindexDbHelper.COLUMN_TOTAL_VOTOS,
                VecindexDbHelper.COLUMN_MI_VOTO
        };

        Cursor cursor = db.query(VecindexDbHelper.TABLE_ENCUESTAS, columnas,
                VecindexDbHelper.COLUMN_ID_COMUNIDAD + " = ?", new String[]{String.valueOf(idComunidad)},
                null, null, VecindexDbHelper.COLUMN_FECHA_CREACION + " DESC");

        if (cursor != null) {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_ID_ENCUESTA));
                String titulo = cursor.getString(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_TITULO));
                String fechaCreacion = cursor.getString(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_FECHA_CREACION));
                String fechaCierre = cursor.getString(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_FECHA_CIERRE));
                boolean abierta = cursor.getInt(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_ABIERTA)) == 1;
                int totalVotos = cursor.getInt(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_TOTAL_VOTOS));
                int indiceVoto = cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_MI_VOTO);
                Integer miVoto = cursor.isNull(indiceVoto) ? null : cursor.getInt(indiceVoto);

                lista.add(new Encuesta(id, idComunidad, titulo, fechaCreacion, fechaCierre,
                        abierta, totalVotos, miVoto, obtenerOpciones(db, id)));
            }
            cursor.close();
        }
        return lista;
    }

    private List<OpcionEncuesta> obtenerOpciones(SQLiteDatabase db, int idEncuesta){
        List<OpcionEncuesta> opciones = new ArrayList<>();

        String[] columnas = {
                VecindexDbHelper.COLUMN_ID_OPCION,
                VecindexDbHelper.COLUMN_OPCION,
                VecindexDbHelper.COLUMN_TOTAL_VOTOS
        };

        Cursor cursor = db.query(VecindexDbHelper.TABLE_OPCIONES, columnas,
                VecindexDbHelper.COLUMN_ID_ENCUESTA + " = ?", new String[]{String.valueOf(idEncuesta)},
                null, null, VecindexDbHelper.COLUMN_ID_OPCION + " ASC");

        if (cursor != null) {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_ID_OPCION));
                String opcion = cursor.getString(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_OPCION));
                int votos = cursor.getInt(cursor.getColumnIndexOrThrow(VecindexDbHelper.COLUMN_TOTAL_VOTOS));

                opciones.add(new OpcionEncuesta(id, opcion, votos));
            }
            cursor.close();
        }
        return opciones;
    }



    public void borrar(){
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(VecindexDbHelper.TABLE_OPCIONES, null, null);
        db.delete(VecindexDbHelper.TABLE_ENCUESTAS, null, null);
    }

    public void cerrar(){
        dbHelper.close();
    }

}
