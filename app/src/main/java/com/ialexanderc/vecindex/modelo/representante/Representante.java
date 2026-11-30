package com.ialexanderc.vecindex.modelo.representante;

import android.content.Context;
import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import com.google.gson.JsonObject;
import com.ialexanderc.vecindex.fragmentos.api.ApiVecindex;
import com.ialexanderc.vecindex.modelo.bd.RepresentanteDAO;
import com.ialexanderc.vecindex.modelo.general.Comunidad;
import com.ialexanderc.vecindex.modelo.habitante.Usuario;

import retrofit2.Callback;

public class Representante extends Usuario implements Parcelable {
    int id_representante;
    String constancia;
    String vigencia;
    int id_estado;
    int id_comunidad;
    int id_estado_comunidad;
    String estado_comunidad;

    protected Representante(Parcel in) {
        super(in);
        id_representante = in.readInt();
        constancia = in.readString();
        vigencia = in.readString();
        id_estado = in.readInt();
        id_comunidad = in.readInt();
        id_estado_comunidad = in.readInt();
        estado_comunidad = in.readString();
    }

    public Representante() {

    }

    public Representante(int id_usuario, String rol, String nombre, String correo, String contra, String fecha_registro, int id_representante, String constancia, String vigencia, int id_estado) {
        super(id_usuario, rol, nombre, correo, contra, fecha_registro);
        this.id_representante = id_representante;
        this.constancia = constancia;
        this.vigencia = vigencia;
        this.id_estado = id_estado;
    }

    @Override
    public void actualizarLocal(Context context) {
        RepresentanteDAO representanteDAO = new RepresentanteDAO(context);
        representanteDAO.guardar(this);
        representanteDAO.cerrar();
    }

    public static Representante obtenerLocal(Context context){
        RepresentanteDAO representanteDAO = new RepresentanteDAO(context);
        Representante representante = representanteDAO.obtener();
        representanteDAO.cerrar();
        return representante;
    }

    @Override
    public void eliminarCuenta(String token, Callback<JsonObject> callback) {
        ApiVecindex.getApi().eliminarRepresentante("Bearer " + token).enqueue(callback);
    }

    public Representante(Usuario usuario){
        super(usuario.getId_usuario(), usuario.getRol(), usuario.getNombre(), usuario.getCorreo(), usuario.getContra(), usuario.getFecha_registro());
    }

    public void obtenerPerfil(String token, Callback<JsonObject> callback){
        ApiVecindex.getApi().perfilRepresentante("Bearer " + token).enqueue(callback);
    }

    public void obtenerComunidad(String token, Callback<Comunidad> callback){
        ApiVecindex.getApi().miComunidad("Bearer " + token).enqueue(callback);
    }

    public static final Creator<Representante> CREATOR = new Creator<Representante>() {
        @Override
        public Representante createFromParcel(Parcel in) {
            return new Representante(in);
        }

        @Override
        public Representante[] newArray(int size) {
            return new Representante[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        escribirEn(dest);
        dest.writeInt(id_representante);
        dest.writeString(constancia);
        dest.writeString(vigencia);
        dest.writeInt(id_estado);
        dest.writeInt(id_comunidad);
        dest.writeInt(id_estado_comunidad);
        dest.writeString(estado_comunidad);
    }

    public void setComunidad(int id_comunidad, int id_estado_comunidad, String estado_comunidad) {
        this.id_comunidad = id_comunidad;
        this.id_estado_comunidad = id_estado_comunidad;
        this.estado_comunidad = estado_comunidad;
    }

    public int getId_comunidad() {
        return id_comunidad;
    }

    public int getId_estado_comunidad() {
        return id_estado_comunidad;
    }

    public String getEstado_comunidad() {
        return estado_comunidad;
    }

    public int getId_representante() {
        return id_representante;
    }

    public void setId_representante(int id_representante) {
        this.id_representante = id_representante;
    }

    public String getConstancia() {
        return constancia;
    }

    public void setConstancia(String constancia) {
        this.constancia = constancia;
    }

    public String getVigencia() {
        return vigencia;
    }

    public void setVigencia(String vigencia) {
        this.vigencia = vigencia;
    }

    public int getId_estado() {
        return id_estado;
    }

    public void setId_estado(int id_estado) {
        this.id_estado = id_estado;
    }
}
