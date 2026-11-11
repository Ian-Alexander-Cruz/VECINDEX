package com.ialexanderc.vecindex.modelo.general;

public interface ServicioAutenticacion {

    void iniciarSesion(String correo, String contra, Callback callback);

    void registrar(String nombre, String correo, String contra, Callback callback);

    interface Callback {

        void onExito(Usuario usuario);

        void onError(String mensaje);
    }
}
