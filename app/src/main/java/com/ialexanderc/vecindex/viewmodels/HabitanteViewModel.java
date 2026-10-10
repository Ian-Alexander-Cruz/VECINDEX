package com.ialexanderc.vecindex.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class HabitanteViewModel extends ViewModel {
    private final MutableLiveData<Boolean> conComunidad = new MutableLiveData<>(false);
    private final MutableLiveData<Integer> pagina = new MutableLiveData<>(0);

    public LiveData<Boolean> getConComunidad() { return conComunidad; }
    public void setConComunidad(boolean valor) { conComunidad.setValue(valor); }
    public LiveData<Integer> getPagina() { return pagina; }
    public void setPagina(int p) { pagina.setValue(p); }
}
