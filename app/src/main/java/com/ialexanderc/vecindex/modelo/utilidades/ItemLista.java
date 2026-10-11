package com.ialexanderc.vecindex.modelo.utilidades;

import android.view.View;

import androidx.annotation.LayoutRes;

public interface ItemLista {
    @LayoutRes int layout();
    void enlazar(View v);
}
