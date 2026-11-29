package com.ialexanderc.vecindex.fragmentos.api;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import com.google.gson.JsonParser;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.Url;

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

    public static String descargarTexto(String url){
        if(url == null) return null;
        try (InputStream entrada = new URL(url).openStream()){
            ByteArrayOutputStream salida = new ByteArrayOutputStream();
            byte[] bufer = new byte[8192];
            int leidos;
            while((leidos = entrada.read(bufer)) != -1) salida.write(bufer, 0, leidos);
            return salida.toString("UTF-8");
        } catch (IOException e){
            return null;
        }
    }

    public static Bitmap descargarImagen(String url, int reduccion){
        if(url == null)return null;
        BitmapFactory.Options opciones = new BitmapFactory.Options();
        opciones.inSampleSize = reduccion;
        try (InputStream entrada = new URL(url).openStream()){
            return BitmapFactory.decodeStream(entrada, null, opciones);
        }catch (IOException e){
            return null;
        }
    }
}
