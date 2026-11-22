package com.ialexanderc.vecindex.modelo.habitante;

import android.os.Parcel;
import android.os.Parcelable;
import android.view.View;

import androidx.annotation.NonNull;

import com.ialexanderc.vecindex.fragmentos.api.IApiVecindex;

import java.util.Date;

import retrofit2.Callback;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class Habitante extends Usuario implements Parcelable {
    private int id_habitante;
    private int id_estado;

    public Habitante() {
        super();
    }

    public Habitante(int id_usuario, int id_rol, String nombre, String correo, String contra, Date fecha_registro, int id_habitante, int id_estado) {
        super(id_usuario, id_rol, nombre, correo, contra, fecha_registro);
        this.id_habitante = id_habitante;
        this.id_estado = id_estado;
    }

    protected Habitante(Parcel in) {
        super(in);
        id_habitante = in.readInt();
        id_estado = in.readInt();
    }

    public static final Creator<Habitante> CREATOR = new Creator<Habitante>() {
        @Override
        public Habitante createFromParcel(Parcel in) {
            return new Habitante(in);
        }

        @Override
        public Habitante[] newArray(int size) {
            return new Habitante[size];
        }
    };

    public void registrar(Callback<Habitante> callback){
        Retrofit rf = new Retrofit.Builder()
                .baseUrl("https://vecindex-web.onrender.com")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        IApiVecindex api = rf.create(IApiVecindex.class);
        api.registro(this).enqueue(callback);

    }

    public int getId_habitante() {
        return id_habitante;
    }

    public void setId_habitante(int id_habitante) {
        this.id_habitante = id_habitante;
    }

    public int getId_estado() {
        return id_estado;
    }

    public void setId_estado(int id_estado) {
        this.id_estado = id_estado;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        escribirEn(dest);
        dest.writeInt(id_habitante);
        dest.writeInt(id_estado);
    }
}
