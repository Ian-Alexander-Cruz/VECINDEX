package com.ialexanderc.vecindex.fragmentos.general;

import android.os.Bundle;
import android.view.View;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.ialexanderc.vecindex.R;

public class Eventos extends Fragment {

    private final OnBackPressedCallback atras = new OnBackPressedCallback(false) {
        @Override public void handleOnBackPressed() { getChildFragmentManager().popBackStack(); }
    };

    public Eventos() { super(R.layout.fragment_eventos_principales); }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getChildFragmentManager().addOnBackStackChangedListener(this::actualizarAtras);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), atras);
    }

    @Override public void onResume() { super.onResume(); actualizarAtras(); }
    @Override public void onPause() { super.onPause(); atras.setEnabled(false); }

    private void actualizarAtras() {
        atras.setEnabled(isResumed() && getChildFragmentManager().getBackStackEntryCount() > 0);
    }
}