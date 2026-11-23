package com.ialexanderc.vecindex.fragmentos.api;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiVecindex {
    private static final String URL_BASE = "https://vecindex-web.onrender.com";
    private static IApiVecindex api;

    public static IApiVecindex getApi() {
        if (api == null) {
            Retrofit rf = new Retrofit.Builder()
                    .baseUrl(URL_BASE)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
            api = rf.create(IApiVecindex.class);
        }
        return api;
    }
}
