package com.ialexanderc.vecindex.modelo.general;

import android.os.Parcel;
import android.os.Parcelable;
import android.view.View;
import android.widget.TextView;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.modelo.utilidades.ItemLista;

public class Comunidad implements ItemLista, Parcelable {
    private final String nombre, descripcion, integrantes;

    public Comunidad(String nombre, String descripcion, String integrantes){
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.integrantes = integrantes;
    }

    protected Comunidad(Parcel in) {
        nombre = in.readString();
        descripcion = in.readString();
        integrantes = in.readString();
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
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(nombre);
        dest.writeString(descripcion);
        dest.writeString(integrantes);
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
