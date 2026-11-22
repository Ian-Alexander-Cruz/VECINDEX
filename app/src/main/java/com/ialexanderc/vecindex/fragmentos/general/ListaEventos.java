package com.ialexanderc.vecindex.fragmentos.general;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.ialexanderc.vecindex.R;

public class ListaEventos extends BottomSheetDialogFragment {


    public ListaEventos() {
        super(R.layout.fragment_detalle_evento);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }
}
