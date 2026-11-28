package com.ialexanderc.vecindex.modelo.habitante;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import com.google.gson.JsonObject;
import com.ialexanderc.vecindex.fragmentos.api.ApiVecindex;

import java.util.Date;

import retrofit2.Callback;

public class Habitante extends Usuario implements Parcelable {
    private int id_habitante;
    private int id_estado;

    public Habitante() {
        super();
    }

    public Habitante(int id_usuario, String rol, String nombre, String correo, String contra, String fecha_registro, int id_habitante, int id_estado) {
        super(id_usuario, rol, nombre, correo, contra, fecha_registro);
        this.id_habitante = id_habitante;
        this.id_estado = id_estado;
    }

    public Habitante(Usuario usuario){
        super(usuario.getId_usuario(), usuario.getRol(), usuario.getNombre(), usuario.getCorreo(), usuario.getContra(), usuario.getFecha_registro());
    }

    protected Habitante(Parcel in) {
        super(in);
        id_habitante = in.readInt();
        id_estado = in.readInt();
    }

    public static final Creator<Habitante> CREATOR = new Creator<>() {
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
        ApiVecindex.getApi().registro(this).enqueue(callback);
    }

    public void obtenerPerfil(String token, Callback<JsonObject> callback){
        ApiVecindex.getApi().perfilHabitante("Bearer " + token).enqueue(callback);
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
