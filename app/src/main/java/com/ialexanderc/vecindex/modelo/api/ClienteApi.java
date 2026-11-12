package com.ialexanderc.vecindex.modelo.api;

import com.ialexanderc.vecindex.modelo.utilidades.Constantes;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Construye (una sola vez) el cliente Retrofit que habla con {@link Constantes#URL_BASE_API}.
 */
public final class ClienteApi {

    // Render puede tardar en despertar la instancia gratuita.
    private static final long ESPERA_SEGUNDOS = 30;

    private static volatile ApiVecindex servicio;

    private ClienteApi() {

    }

    public static ApiVecindex servicio() {
        if (servicio == null) {
            synchronized (ClienteApi.class) {
                if (servicio == null) {
                    OkHttpClient cliente = new OkHttpClient.Builder()
                            .connectTimeout(ESPERA_SEGUNDOS, TimeUnit.SECONDS)
                            .readTimeout(ESPERA_SEGUNDOS, TimeUnit.SECONDS)
                            .writeTimeout(ESPERA_SEGUNDOS, TimeUnit.SECONDS)
                            .build();

                    servicio = new Retrofit.Builder()
                            .baseUrl(Constantes.URL_BASE_API)
                            .client(cliente)
                            .addConverterFactory(GsonConverterFactory.create())
                            .build()
                            .create(ApiVecindex.class);
                }
            }
        }
        return servicio;
    }
}
