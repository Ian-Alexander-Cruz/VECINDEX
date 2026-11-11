package com.ialexanderc.vecindex.modelo.general;

import android.os.Handler;
import android.os.Looper;

import com.ialexanderc.vecindex.modelo.habitante.Habitante;
import com.ialexanderc.vecindex.modelo.representante.Representante;

import java.util.ArrayList;
import java.util.List;


public class AutenticacionLocal implements ServicioAutenticacion {

    private static final long RETRASO_MS = 1000;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final List<Usuario> cuentas = new ArrayList<>();

    public AutenticacionLocal() {
        cuentas.add(new Habitante("Habitante de prueba", "habitante@vecindex.com",
                "Habitante1!", true, new Configuracion(), null));
        cuentas.add(new Representante("Representante de prueba", "representante@vecindex.com",
                "Represent1!", new Configuracion(), null));
    }

    @Override
    public void iniciarSesion(String correo, String contra, Callback callback) {
        handler.postDelayed(() -> {
            Usuario encontrado = buscar(correo, contra);
            if (encontrado != null) {
                callback.onExito(encontrado);
            } else {
                callback.onError("Correo o contraseña incorrectos");
            }
        }, RETRASO_MS);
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