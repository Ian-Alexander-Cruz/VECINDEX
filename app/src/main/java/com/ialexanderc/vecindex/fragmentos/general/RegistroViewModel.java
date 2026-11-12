package com.ialexanderc.vecindex.fragmentos.general;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.ialexanderc.vecindex.modelo.api.RespuestaRegistro;
import com.ialexanderc.vecindex.modelo.general.AutenticacionApi;
import com.ialexanderc.vecindex.modelo.general.ServicioAutenticacion;
import com.ialexanderc.vecindex.modelo.general.Usuario;

import retrofit2.Call;

/**
 * Guarda el estado del registro para que la peticion y su resultado sobrevivan a la
 * recreacion de la vista (por ejemplo, una rotacion) y para poder cancelar la llamada.
 */
public class RegistroViewModel extends ViewModel {

    /** Resultado del registro que observa el fragmento. */
    public static final class Resultado {

        public enum Tipo {
            INACTIVO,
            CARGANDO,
            EXITO,
            ERROR
        }

        private static final Resultado INACTIVO = new Resultado(Tipo.INACTIVO, null);
        private static final Resultado CARGANDO = new Resultado(Tipo.CARGANDO, null);
        private static final Resultado EXITO = new Resultado(Tipo.EXITO, null);

        private final Tipo tipo;
        private final String mensaje;

        private Resultado(Tipo tipo, String mensaje) {
            this.tipo = tipo;
            this.mensaje = mensaje;
        }

        private static Resultado error(String mensaje) {
            return new Resultado(Tipo.ERROR, mensaje);
        }

        public Tipo getTipo() {
            return tipo;
        }

        public String getMensaje() {
            return mensaje;
        }
    }

    private final ServicioAutenticacion servicio = new AutenticacionApi();
    private final MutableLiveData<Resultado> resultado = new MutableLiveData<>(Resultado.INACTIVO);

    private Call<RespuestaRegistro> llamada;

    public LiveData<Resultado> getResultado() {
        return resultado;
    }

    public void registrar(String nombre, String correo, String contra) {
        Resultado actual = resultado.getValue();
        if (actual != null && actual.getTipo() == Resultado.Tipo.CARGANDO) {
            // Evita un segundo envio mientras la peticion anterior sigue viva.
            return;
        }

        resultado.setValue(Resultado.CARGANDO);
        llamada = servicio.registrar(nombre, correo, contra, new ServicioAutenticacion.Callback() {
            @Override
            public void onExito(Usuario usuario) {
                llamada = null;
                resultado.setValue(Resultado.EXITO);
            }

            @Override
            public void onError(String mensaje) {
                llamada = null;
                resultado.setValue(Resultado.error(mensaje));
            }
        });
    }

    /**
     * Vuelve a INACTIVO despues de atender un resultado, para que no se repita (por
     * ejemplo, una navegacion doble) cuando se recrea la vista.
     */
    public void consumirResultado() {
        Resultado actual = resultado.getValue();
        if (actual != null && actual.getTipo() != Resultado.Tipo.CARGANDO) {
            resultado.setValue(Resultado.INACTIVO);
        }
    }

    @Override
    protected void onCleared() {
        if (llamada != null) {
            llamada.cancel();
            llamada = null;
        }
    }
}
