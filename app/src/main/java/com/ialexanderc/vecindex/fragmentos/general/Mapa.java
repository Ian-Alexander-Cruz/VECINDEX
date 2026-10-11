package com.ialexanderc.vecindex.fragmentos.general;

import android.app.ActivityManager;
import android.content.Context;
import android.content.pm.ConfigurationInfo;
import android.os.Build;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.modelo.general.Peticion;
import com.ialexanderc.vecindex.viewmodels.HabitanteViewModel;
import com.ialexanderc.vecindex.viewmodels.MapaViewModel;

import java.util.Arrays;

public class Mapa extends Fragment {

    public Mapa() { super(R.layout.fragment_mapa); }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        new ViewModelProvider(this).get(MapaViewModel.class).setCompatible(esCompatible());
    }

    private boolean esCompatible() {
        ActivityManager am = (ActivityManager) requireContext().getSystemService(Context.ACTIVITY_SERVICE);
        ConfigurationInfo info = am.getDeviceConfigurationInfo();
        boolean opengl3 = info.reqGlEsVersion >= 0x30000;
        boolean x86De32Bits = Build.SUPPORTED_64_BIT_ABIS.length == 0 && Build.SUPPORTED_ABIS[0].startsWith("x86");
        return opengl3 && !x86De32Bits;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }
}