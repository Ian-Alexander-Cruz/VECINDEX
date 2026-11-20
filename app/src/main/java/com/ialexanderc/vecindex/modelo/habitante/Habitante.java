package com.ialexanderc.vecindex.modelo.habitante;

import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.ialexanderc.vecindex.modelo.general.Comunidad;
import com.ialexanderc.vecindex.modelo.general.Configuracion;
import com.ialexanderc.vecindex.modelo.general.Usuario;
import com.ialexanderc.vecindex.modelo.utilidades.ApiVecindex;

import java.io.Serializable;
import java.util.Date;

import okhttp3.OkHttpClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class Habitante extends Usuario {
    int id_estado;

    public Habitante(int id_usuario, int id_rol, String correo, String nombre, Date fecha_registro, String contrasena, int id_estado) {
        super(id_usuario, id_rol, correo, nombre, fecha_registro, contrasena);
        this.id_estado = id_estado;
    }

    public Habitante(String correo, String nombre, String contrasena) {
        super(correo, nombre, contrasena);
    }

    public void registrar(Habitante habitante, View view){
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://vecindex-web.onrender.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        ApiVecindex api = retrofit.create(ApiVecindex.class);
        api.registrar(habitante).enqueue(new Callback<>() {

            @Override
            public void onResponse(@NonNull Call<Habitante> call, @NonNull Response<Habitante> response) {
                Gson gson = new Gson();
                if(response.isSuccessful() && response.body() != null){
                    Log.d("VECINDEX", "Respuesta: " + gson.toJson(response.body()));
                    Toast.makeText(view.getContext(), "Registrado Correctamente", Toast.LENGTH_SHORT).show();
                }else {
                    try {
                        String crudo = response.errorBody() != null ? response.errorBody().string() : "";
                        Log.d("VECINDEX", "HTTP" + response.code() + " -> " + crudo);
                        JsonObject error = JsonParser.parseString(crudo).getAsJsonObject();
                        String mensaje = error.has("error")
                                ? error.get("error").getAsString() : "Error " + response.code();
                        Toast.makeText(view.getContext(), mensaje, Toast.LENGTH_LONG).show();
                    }catch (Exception e){
                        Log.e("VECINDEX", "No se pudo leer el error", e);
                        Toast.makeText(view.getContext(), "Error HTTP " + response.code(), Toast.LENGTH_LONG).show();
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<Habitante> call, @NonNull Throwable throwable) {
                Log.e("VECINDEX", "Error de red", throwable);
                Toast.makeText(view.getContext(), "Error de red", Toast.LENGTH_LONG).show();
            }
        });
    }
}
