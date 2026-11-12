package com.ialexanderc.vecindex.modelo.general;

import com.ialexanderc.vecindex.modelo.api.RespuestaLogin;
import com.ialexanderc.vecindex.modelo.api.RespuestaRegistro;

import retrofit2.Call;

public interface ServicioAutenticacion {

    /**
     * Envia el inicio de sesion. Devuelve la llamada en curso para poder cancelarla, o
     * {@code null} si la implementacion no hace peticiones de red.
     */
    Call<RespuestaLogin> iniciarSesion(String correo, String contra, Callback callback);

    /**
     * Envia el registro. Devuelve la llamada en curso para poder cancelarla, o {@code null}
     * si la implementacion no hace peticiones de red.
     */
    Call<RespuestaRegistro> registrar(String nombre, String correo, String contra, Callback callback);

    interface Callback {

        void onExito(Usuario usuario);

        void onError(String mensaje);
    }
}
