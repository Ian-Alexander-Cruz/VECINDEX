package com.ialexanderc.vecindex.fragmentos.general;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.ialexanderc.vecindex.modelo.api.ApiVecindex;
import com.ialexanderc.vecindex.modelo.general.Usuario;

import retrofit2.Call;

/**
 * GUÍA PARA LA IA / EQUIPO
 * ==================================================================
 * Estado del inicio de sesión, separado de la pantalla.
 *
 * Por qué existe (y por qué conviene conservarlo):
 *   1. Si giras el teléfono, el Fragment se destruye y se vuelve a crear.
 *      El ViewModel sobrevive, así que la petición y su resultado no se
 *      pierden y la pantalla no se queda "cargando" para siempre.
 *   2. Permite cancelar la llamada en onCleared() cuando la pantalla
 *      desaparece, para no actualizar una vista que ya no existe.
 *
 * No contiene lógica de red: solo llama a ApiVecindex y publica el
 * resultado con LiveData para que InicioSesion lo dibuje.
 * ==================================================================
 */
public class InicioSesionViewModel extends ViewModel {

    /** Resultado del inicio de sesión que observa el fragmento. */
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

    private final MutableLiveData<Resultado> resultado = new MutableLiveData<>(Resultado.INACTIVO);

    private Call<ApiVecindex.RespuestaLogin> llamada;

    public LiveData<Resultado> getResultado() {
        return resultado;
    }

    public void iniciarSesion(String correo, String contra) {
        Resultado actual = resultado.getValue();
        if (actual != null && actual.getTipo() == Resultado.Tipo.CARGANDO) {
            // Evita un segundo envío mientras la petición anterior sigue viva.
            return;
        }

        resultado.setValue(Resultado.CARGANDO);
        llamada = ApiVecindex.iniciarSesion(correo, contra, new ApiVecindex.Callback() {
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
     * Vuelve a INACTIVO después de atender un resultado, para que no se repita
     * (por ejemplo, una navegación doble) cuando se recrea la vista.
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
