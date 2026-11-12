package com.ialexanderc.vecindex.modelo.general;

import android.os.Handler;
import android.os.Looper;

import com.ialexanderc.vecindex.modelo.api.RespuestaLogin;
import com.ialexanderc.vecindex.modelo.api.RespuestaRegistro;
import com.ialexanderc.vecindex.modelo.habitante.Habitante;
import com.ialexanderc.vecindex.modelo.representante.Representante;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;


public class AutenticacionLocal implements ServicioAutenticacion {

    private static final long RETRASO_MS = 1000;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private static final List<Usuario> cuentas = new ArrayList<>();

    static {
        cuentas.add(new Habitante("Habitante de prueba", "habitante@vecindex.com",
                "Habitante1!", true, new Configuracion(), null));
        cuentas.add(new Representante("Representante de prueba", "representante@vecindex.com",
                "Represent1!", new Configuracion(), null));
    }

    @Override
    public Call<RespuestaLogin> iniciarSesion(String correo, String contra, Callback callback) {
        handler.postDelayed(() -> {
            Usuario encontrado = buscar(correo, contra);
            if (encontrado != null) {
                callback.onExito(encontrado);
            } else {
                callback.onError("Correo o contraseña incorrectos");
            }
        }, RETRASO_MS);

        // Esta implementacion local no hace peticiones de red, asi que no hay nada que cancelar.
        return null;
    }

    @Override
    public Call<RespuestaRegistro> registrar(String nombre, String correo, String contra, Callback callback) {
        handler.postDelayed(() -> {
            if (correoRegistrado(correo)) {
                callback.onError("Ya existe una cuenta con ese correo");
                return;
            }
            Usuario nuevo = new Habitante(nombre, correo, contra, true, new Configuracion(), null);
            cuentas.add(nuevo);
            callback.onExito(nuevo);
        }, RETRASO_MS);

        // Esta implementacion local no hace peticiones de red, asi que no hay nada que cancelar.
        return null;
    }

    private boolean correoRegistrado(String correo) {
        for (Usuario cuenta : cuentas) {
            if (cuenta.getCorreo().equalsIgnoreCase(correo)) {
                return true;
            }
        }
        return false;
    }

    private Usuario buscar(String correo, String contra) {
        for (Usuario cuenta : cuentas) {
            if (cuenta.getCorreo().equalsIgnoreCase(correo) && cuenta.getContra().equals(contra)) {
                return cuenta;
            }
        }
        return null;
    }
}