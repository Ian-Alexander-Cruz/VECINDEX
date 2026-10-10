package com.ialexanderc.vecindex.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class HabitanteViewModel extends ViewModel {
    private final MutableLiveData<Boolean> conComunidad = new MutableLiveData<>(false);

    public LiveData<Boolean> getConComunidad() { return conComunidad; }
    public void setConComunidad(boolean valor) { conComunidad.setValue(valor); }
}
