package com.ialexanderc.vecindex.modelo.habitante;

import android.os.Parcel;
import android.os.Parcelable;

import com.ialexanderc.vecindex.modelo.general.Comunidad;
import com.ialexanderc.vecindex.modelo.general.Configuracion;
import com.ialexanderc.vecindex.modelo.general.Membresia;
import com.ialexanderc.vecindex.modelo.general.Usuario;

import java.util.List;

/**
 * Habitante: usuario con id_habitante y sus membresías.
 *
 * El API devuelve "membresias" como arreglo. La app trabaja con una sola
 * comunidad, así que membresiaNormal() devuelve la que está en estado NORMAL.
 */
public class Habitante extends Usuario {

    private Integer idHabitante;
    private List<Membresia> membresias;

    public Habitante() {
    }

    public Habitante(String nombre, String correo, Configuracion config, Comunidad comunidad) {
        super(nombre, correo, config, comunidad);
    }

    protected Habitante(Parcel in) {
        super(in);
        idHabitante = leerEntero(in);
        membresias = in.createTypedArrayList(Membresia.CREATOR);
    }

    public Integer getIdHabitante() {
        return idHabitante;
    }

    public void setIdHabitante(Integer idHabitante) {
        this.idHabitante = idHabitante;
    }

    public List<Membresia> getMembresias() {
        return membresias;
    }

    public void setMembresias(List<Membresia> membresias) {
        this.membresias = membresias;
    }

    /** La cuenta puede operar solo si está en estado 1 (NORMAL). */
    public boolean estaActiva() {
        return cuentaNormal();
    }

    /** La membresía aceptada, o null si todavía no pertenece a ninguna comunidad. */
    public Membresia membresiaNormal() {
        if (membresias == null) {
            return null;
        }
        for (Membresia membresia : membresias) {
            if ("NORMAL".equalsIgnoreCase(membresia.getEstado())) {
                return membresia;
            }
        }
        return null;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        escribirEntero(dest, idHabitante);
        dest.writeTypedList(membresias);
    }

    public static final Parcelable.Creator<Habitante> CREATOR = new Parcelable.Creator<Habitante>() {
        @Override
        public Habitante createFromParcel(Parcel in) {
            return new Habitante(in);
        }

        @Override
        public Habitante[] newArray(int size) {
            return new Habitante[size];
        }
    };
}
