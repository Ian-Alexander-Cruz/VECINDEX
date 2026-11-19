package com.ialexanderc.vecindex.modelo.general;

import android.os.Parcel;
import android.os.Parcelable;
import android.view.View;
import android.widget.TextView;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.modelo.utilidades.ItemLista;

import java.util.function.Consumer;

public class Comunidad implements ItemLista, Parcelable {

    private final int idComunidad;
    private final String nombre, descripcion, integrantes, ubicacion;

    // Qué hacer cuando se toca la tarjeta, igual que en Evento.
    // No viaja en el Parcel: una función no se puede guardar ahí.
    private final Consumer<Comunidad> alAbrir;

    /** Constructor corto, para las pantallas que solo pintan la tarjeta. */
    public Comunidad(String nombre, String descripcion, String integrantes) {
        this(0, nombre, descripcion, integrantes, null, null);
    }

    /** Constructor completo: el que se usa con los datos que manda el API. */
    public Comunidad(int idComunidad, String nombre, String descripcion,
                     String integrantes, String ubicacion, Consumer<Comunidad> alAbrir) {
        this.idComunidad = idComunidad;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.integrantes = integrantes;
        this.ubicacion = ubicacion;
        this.alAbrir = alAbrir;
    }

    protected Comunidad(Parcel in) {
        idComunidad = in.readInt();
        nombre = in.readString();
        descripcion = in.readString();
        integrantes = in.readString();
        ubicacion = in.readString();
        // Una función no se puede reconstruir desde el Parcel: quien reciba
        // esta comunidad tendrá que volver a decidir qué hacer al tocarla.
        alAbrir = null;
    }

    public int getIdComunidad() {
        return idComunidad;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getIntegrantes() {
        return integrantes;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    @Override
    public int layout() {
        return R.layout.item_comunidad;
    }

    @Override
    public void enlazar(View v) {
        ((TextView) v.findViewById(R.id.txt_com_nombre)).setText(nombre);
        ((TextView) v.findViewById(R.id.txt_com_desc)).setText(descripcion);
        ((TextView) v.findViewById(R.id.txt_com_integrantes)).setText(integrantes);

        // El RecyclerView reutiliza las tarjetas, así que si esta comunidad no
        // tiene nada que hacer al tocarla hay que quitar el clic que le quedó
        // de la tarjeta anterior. Si no, se abriría el detalle equivocado.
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
        dest.writeInt(idComunidad);
        dest.writeString(nombre);
        dest.writeString(descripcion);
        dest.writeString(integrantes);
        dest.writeString(ubicacion);
    }

    public static final Parcelable.Creator<Comunidad> CREATOR = new Parcelable.Creator<Comunidad>() {
        @Override
        public Comunidad createFromParcel(Parcel in) {
            return new Comunidad(in);
        }

        @Override
        public Comunidad[] newArray(int size) {
            return new Comunidad[size];
        }
    };
}