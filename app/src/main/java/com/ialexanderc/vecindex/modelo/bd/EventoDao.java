package com.ialexanderc.vecindex.modelo.bd;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteStatement;

import com.ialexanderc.vecindex.modelo.general.Evento;

import java.util.ArrayList;
import java.util.List;

/**
 * GUÍA PARA LA IA / EQUIPO
 * ==================================================================
 * Acceso a la tabla "eventos" de la caché local (vecindex_datos.db).
 *
 * Modo caché: el API sigue siendo la fuente de verdad. Aquí solo se guarda una
 * copia de la última respuesta para poder pintar la lista sin red. No hay cola
 * de pendientes ni estados de sincronización.
 *
 * Reglas que sigue esta clase:
 *   - SQL con "?" y bind, nunca concatenando valores del usuario.
 *   - INSERT OR REPLACE: si el evento ya existe, se actualiza con lo nuevo.
 *   - Sin DROP TABLE: ver EventosDbHelper.
 *
 * Ojo con el clic: Evento guarda su Consumer<Evento> fuera del Parcel y aquí se
 * reconstruye con null, así que los eventos que salen del DAO no tienen acción
 * al tocarlos. La pantalla decide qué hacer (o los envuelve antes de pintar).
 * ==================================================================
 */
public class EventoDao {

    /** Orden de la lista: primero los eventos con fecha, del más próximo al más lejano. */
    private static final String ORDEN =
            EventosDbHelper.C_FECHA_EVENTO + " IS NULL, " + EventosDbHelper.C_FECHA_EVENTO + " ASC";

    private static final String INSERTAR =
            "INSERT OR REPLACE INTO " + EventosDbHelper.TABLA + " ("
                    + EventosDbHelper.C_ID_EVENTO + ", "
                    + EventosDbHelper.C_ID_COMUNIDAD + ", "
                    + EventosDbHelper.C_ID_TIPO_EVENTO + ", "
                    + EventosDbHelper.C_TITULO + ", "
                    + EventosDbHelper.C_DESCRIPCION + ", "
                    + EventosDbHelper.C_TIPO + ", "
                    + EventosDbHelper.C_FECHA + ", "
                    + EventosDbHelper.C_FECHA_EVENTO + ", "
                    + EventosDbHelper.C_FECHA_CREACION + ", "
                    + EventosDbHelper.C_TIENE_CHAT
                    + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private final EventosDbHelper ayudante;

    public EventoDao(Context contexto) {
        // Se guarda el contexto de la aplicación: un Dao puede sobrevivir a la
        // pantalla que lo creó y no debe retener una Activity.
        this.ayudante = new EventosDbHelper(contexto.getApplicationContext());
    }

    /**
     * Guarda un evento. Si el id ya existe, lo reemplaza.
     *
     * @return el id de la fila, o -1 si el evento es null.
     */
    public long insertar(Evento evento) {
        if (evento == null) {
            return -1;
        }

        SQLiteDatabase bd = ayudante.getWritableDatabase();
        SQLiteStatement sentencia = bd.compileStatement(INSERTAR);
        try {
            enlazar(sentencia, evento);
            return sentencia.executeInsert();
        } finally {
            sentencia.close();
            bd.close();
        }
    }

    /**
     * Reemplaza la caché completa con la lista que acaba de mandar el API.
     *
     * Se hace en una sola transacción: si algo falla a mitad de la lista, no
     * queda una caché mezclada con eventos viejos y nuevos.
     *
     * @return cuántos eventos se guardaron.
     */
    public int insertarTodos(List<Evento> eventos) {
        if (eventos == null || eventos.isEmpty()) {
            return 0;
        }

        SQLiteDatabase bd = ayudante.getWritableDatabase();
        SQLiteStatement sentencia = bd.compileStatement(INSERTAR);
        bd.beginTransaction();
        try {
            int guardados = 0;
            for (Evento evento : eventos) {
                if (evento == null) {
                    continue;
                }
                enlazar(sentencia, evento);
                sentencia.executeInsert();
                guardados++;
            }
            bd.setTransactionSuccessful();
            return guardados;
        } finally {
            bd.endTransaction();
            sentencia.close();
            bd.close();
        }
    }

    /** Devuelve toda la caché ordenada por fecha del evento. */
    public List<Evento> obtenerTodos() {
        return consultar(null, null);
    }

    /**
     * Busca eventos cuyo título contenga el texto.
     *
     * El texto va como argumento del LIKE, no pegado en el SQL, para que un
     * título con comillas o % no rompa la consulta.
     */
    public List<Evento> buscarPorTitulo(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return obtenerTodos();
        }
        String patron = "%" + texto.trim() + "%";
        return consultar(EventosDbHelper.C_TITULO + " LIKE ?", new String[]{patron});
    }

    /** Borra un evento de la caché. @return cuántas filas se borraron. */
    public int eliminar(int idEvento) {
        SQLiteDatabase bd = ayudante.getWritableDatabase();
        try {
            return bd.delete(EventosDbHelper.TABLA,
                    EventosDbHelper.C_ID_EVENTO + " = ?",
                    new String[]{String.valueOf(idEvento)});
        } finally {
            bd.close();
        }
    }

    /** Deja la tabla vacía (por ejemplo, al cerrar sesión). */
    public int vaciar() {
        SQLiteDatabase bd = ayudante.getWritableDatabase();
        try {
            return bd.delete(EventosDbHelper.TABLA, null, null);
        } finally {
            bd.close();
        }
    }

    /** Libera el ayudante. Las llamadas siguientes lo vuelven a abrir. */
    public void cerrar() {
        ayudante.close();
    }

    // ------------------------------------------------------------------
    // Apoyo interno
    // ------------------------------------------------------------------

    private List<Evento> consultar(String seleccion, String[] argumentos) {
        List<Evento> eventos = new ArrayList<>();

        SQLiteDatabase bd = ayudante.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = bd.query(EventosDbHelper.TABLA, null, seleccion, argumentos,
                    null, null, ORDEN);
            while (cursor.moveToNext()) {
                eventos.add(leer(cursor));
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            bd.close();
        }
        return eventos;
    }

    /** Escribe el evento en la sentencia ya compilada (10 columnas, en orden). */
    private static void enlazar(SQLiteStatement sentencia, Evento evento) {
        sentencia.clearBindings();

        sentencia.bindLong(1, evento.getIdEvento());

        // El API todavía no manda id_comunidad ni fecha_creacion.
        sentencia.bindNull(2);

        if (evento.getIdTipoEvento() == null) {
            sentencia.bindNull(3);
        } else {
            sentencia.bindLong(3, evento.getIdTipoEvento());
        }

        // titulo es NOT NULL en la tabla: si llegara vacío, se guarda "".
        String titulo = evento.getTitulo();
        sentencia.bindString(4, titulo == null ? "" : titulo);

        texto(sentencia, 5, evento.getDescripcion());
        texto(sentencia, 6, evento.getTipo());
        texto(sentencia, 7, evento.getFecha());
        texto(sentencia, 8, evento.getFechaEvento());
        sentencia.bindNull(9);
        sentencia.bindLong(10, evento.isTieneChat() ? 1 : 0);
    }

    private static void texto(SQLiteStatement sentencia, int indice, String valor) {
        if (valor == null) {
            sentencia.bindNull(indice);
        } else {
            sentencia.bindString(indice, valor);
        }
    }

    /** Convierte una fila en Evento (sin acción de clic). */
    private static Evento leer(Cursor cursor) {
        Evento evento = new Evento(
                cursor.getString(cursor.getColumnIndexOrThrow(EventosDbHelper.C_TITULO)),
                cursor.getString(cursor.getColumnIndexOrThrow(EventosDbHelper.C_TIPO)),
                cursor.getString(cursor.getColumnIndexOrThrow(EventosDbHelper.C_DESCRIPCION)),
                cursor.getString(cursor.getColumnIndexOrThrow(EventosDbHelper.C_FECHA)),
                cursor.getInt(cursor.getColumnIndexOrThrow(EventosDbHelper.C_TIENE_CHAT)) != 0,
                null);

        evento.setIdEvento(cursor.getInt(cursor.getColumnIndexOrThrow(EventosDbHelper.C_ID_EVENTO)));

        int columnaTipo = cursor.getColumnIndexOrThrow(EventosDbHelper.C_ID_TIPO_EVENTO);
        evento.setIdTipoEvento(cursor.isNull(columnaTipo) ? null : cursor.getInt(columnaTipo));

        evento.setFechaEvento(cursor.getString(
                cursor.getColumnIndexOrThrow(EventosDbHelper.C_FECHA_EVENTO)));

        return evento;
    }
}
