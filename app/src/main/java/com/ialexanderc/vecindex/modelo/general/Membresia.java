package com.ialexanderc.vecindex.modelo.general;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * Una fila de "membresias" del perfil del habitante.
 *
 * El JSON llama "comunidad" al NOMBRE de la comunidad, por eso el campo Java
 * se llama nombreComunidad: así no se confunde con el objeto Comunidad.
 */
public class Membresia implements Parcelable {

    private int idIntegrante;
    private int idComunidad;
    private String nombreComunidad;

    /** false = la comunidad NORMAL; true = el habitante silenció esa comunidad. */
    private boolean silenciado;

    /** 1 NORMAL, 3 PENDIENTE, 4 SUSPENDIDO, 5 ELIMINADO, 6 RECHAZADO. */
    private String estado;

    public Membresia() {
    }

    protected Membresia(Parcel in) {
        idIntegrante = in.readInt();
        idComunidad = in.readInt();
        nombreComunidad = in.readString();
        silenciado = in.readByte() != 0;
        estado = in.readString();
    }

    public int getIdIntegrante() {
        return idIntegrante;
    }

    public void setIdIntegrante(int idIntegrante) {
        this.idIntegrante = idIntegrante;
    }

    public int getIdComunidad() {
        return idComunidad;
    }

    public void setIdComunidad(int idComunidad) {
        this.idComunidad = idComunidad;
    }

    public String getNombreComunidad() {
        return nombreComunidad;
    }

    public void setNombreComunidad(String nombreComunidad) {
        this.nombreComunidad = nombreComunidad;
    }

    public boolean isSilenciado() {
        return silenciado;
    }

    public void setSilenciado(boolean silenciado) {
        this.silenciado = silenciado;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(idIntegrante);
        dest.writeInt(idComunidad);
        dest.writeString(nombreComunidad);
        dest.writeByte((byte) (silenciado ? 1 : 0));
        dest.writeString(estado);
    }

    public static final Parcelable.Creator<Membresia> CREATOR = new Parcelable.Creator<Membresia>() {
        @Override
        public Membresia createFromParcel(Parcel in) {
            return new Membresia(in);
        }

        @Override
        public Membresia[] newArray(int size) {
            return new Membresia[size];
        }
    };
}
