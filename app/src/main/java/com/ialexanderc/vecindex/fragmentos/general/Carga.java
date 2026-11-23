package com.ialexanderc.vecindex.fragmentos.general;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.fragmentos.api.ApiVecindex;

import java.util.Random;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Carga extends Fragment {

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_carga, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        ApiVecindex.despertar(new Callback<>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                irAPrimerPantalla();
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                irAPrimerPantalla();
            }
        });

    }
    private void irAPrimerPantalla(){
        if(!isAdded()) return;
        NavHostFragment.findNavController(this).navigate(R.id.action_carga_a_primer);
    }
}