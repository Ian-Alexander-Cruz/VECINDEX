package com.ialexanderc.vecindex.modelo.general;

import android.os.Parcel;
import android.os.Parcelable;
import android.view.View;
import android.widget.TextView;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.modelo.utilidades.ItemLista;

import java.util.function.Consumer;

/**
 * Evento de una comunidad (GET /api/evento).
 *
 * "fecha" es el texto ya formateado para la tarjeta; "fechaEvento" guarda el
 * valor ISO que manda el API (fecha_evento). El id es necesario para abrir el
 * detalle o el chat, porque el API no manda el título como llave.
 */
public class Evento implements ItemLista, Parcelable {

    private int idEvento;
    private Integer idTipoEvento;
    private String titulo;
    private String tipo;
    private String descripcion;
    private String fecha;
    private String fechaEvento;
    private boolean tieneChat;

    // No viaja en el Parcel: una función no se puede guardar ahí.
    private final Consumer<Evento> alAbrir;

    public Evento(String titulo, String tipo, String descripcion, String fecha,
                  boolean tieneChat, Consumer<Evento> alAbrir) {
        this.titulo = titulo;
        this.tipo = tipo;
        this.descripcion = descripcion;
        this.fecha = fecha;
        this.tieneChat = tieneChat;
        this.alAbrir = alAbrir;
    }

    protected Evento(Parcel in) {
        idEvento = in.readInt();
        int idTipo = in.readInt();
        idTipoEvento = idTipo < 0 ? null : idTipo;
        titulo = in.readString();
        tipo = in.readString();
        descripcion = in.readString();
        fecha = in.readString();
        fechaEvento = in.readString();
        tieneChat = in.readByte() != 0;
        alAbrir = null;
    }

    public int getIdEvento() {
        return idEvento;
    }

    public void setIdEvento(int idEvento) {
        this.idEvento = idEvento;
    }

    public Integer getIdTipoEvento() {
        return idTipoEvento;
    }

    public void setIdTipoEvento(Integer idTipoEvento) {
        this.idTipoEvento = idTipoEvento;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    /** Texto ya formateado que se muestra en la tarjeta. */
    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    /** Valor ISO de fecha_evento tal como lo manda el API. */
    public String getFechaEvento() {
        return fechaEvento;
    }

    public void setFechaEvento(String fechaEvento) {
        this.fechaEvento = fechaEvento;
    }

    public boolean isTieneChat() {
        return tieneChat;
    }

    public void setTieneChat(boolean tieneChat) {
        this.tieneChat = tieneChat;
    }

    @Override
    public int layout() {
        return R.layout.item_evento;
    }

    @Override
    public void enlazar(View v) {
        ((TextView) v.findViewById(R.id.txt_evt_tipo)).setText(tipo);
        ((TextView) v.findViewById(R.id.txt_evt_titulo)).setText(titulo);
        ((TextView) v.findViewById(R.id.txt_evt_fecha)).setText(fecha);
        ((TextView) v.findViewById(R.id.txt_evt_desc)).setText(descripcion);
        v.findViewById(R.id.txt_evt_chat).setVisibility(tieneChat ? View.VISIBLE : View.GONE);

        // Igual que en Comunidad: si no hay acción, se quita el clic que dejó
        // la tarjeta anterior.
        if (alAbrir != null) {
            v.setOnClickListener(x -> alAbrir.accept(this));
        } else {
            v.setOnClickListener(null);
        }
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(idEvento);
        dest.writeInt(idTipoEvento == null ? -1 : idTipoEvento);
        dest.writeString(titulo);
        dest.writeString(tipo);
        dest.writeString(descripcion);
        dest.writeString(fecha);
        dest.writeString(fechaEvento);
        dest.writeByte((byte) (tieneChat ? 1 : 0));
    }

    public static final Parcelable.Creator<Evento> CREATOR = new Parcelable.Creator<Evento>() {
        @Override
        public Evento createFromParcel(Parcel in) {
            return new Evento(in);
        }

        @Override
        public Evento[] newArray(int size) {
            return new Evento[size];
        }
    };
}
