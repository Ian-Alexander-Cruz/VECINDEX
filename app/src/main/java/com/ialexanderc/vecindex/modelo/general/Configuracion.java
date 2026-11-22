package com.ialexanderc.vecindex.modelo.general;

import android.os.Parcel;
import android.os.Parcelable;

public class Configuracion implements Parcelable {

    public Configuracion() {

    }

    protected Configuracion(Parcel in) {

    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        // Sin campos por ahora.
    }

    public static final Parcelable.Creator<Configuracion> CREATOR = new Parcelable.Creator<Configuracion>() {
        @Override
        public Configuracion createFromParcel(Parcel in) {
            return new Configuracion(in);
        }

        @Override
        public Configuracion[] newArray(int size) {
            return new Configuracion[size];
        }
    };
}
