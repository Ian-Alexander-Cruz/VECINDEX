package com.ialexanderc.vecindex.fragmentos.api;

import com.google.gson.JsonParser;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiVecindex {
    private static final String URL_BASE = "https://vecindex-web.onrender.com";
    private static final int SEGUNDOS_ESPERA = 60;
    private static IApiVecindex api;

    public static IApiVecindex getApi() {
        if (api == null) {
            OkHttpClient cliente = new OkHttpClient.Builder()
                    .connectTimeout(SEGUNDOS_ESPERA, TimeUnit.SECONDS)
                    .readTimeout(SEGUNDOS_ESPERA, TimeUnit.SECONDS)
                    .writeTimeout(SEGUNDOS_ESPERA, TimeUnit.SECONDS)
                    .build();
            Retrofit rf = new Retrofit.Builder()
                    .baseUrl(URL_BASE)
                    .client(cliente)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
            api = rf.create(IApiVecindex.class);
        }
        return api;
    }

    public static String leerError(Response<?> response){
        try {
            return JsonParser.parseString(response.errorBody().string()).getAsJsonObject().get("error").getAsString();
        }catch (Exception e){
            return null;
        }
    }

    public static void despertar(Callback<Void> callback){
        getApi().estado().enqueue(callback);
    }
}
