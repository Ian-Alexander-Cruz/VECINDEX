package com.ialexanderc.vecindex.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class RepresentanteViewModel extends ViewModel {
    private final MutableLiveData<Integer> pagina = new MutableLiveData<>(0);
    private final MutableLiveData<Boolean> conComunidad = new MutableLiveData<>(false);

    public LiveData<Integer> getPagina() { return pagina; }
    public LiveData<Boolean> getConComunidad() { return conComunidad; }
    public void setPagina(int p) { pagina.setValue(p); }
    public void setConComunidad(boolean valor) { conComunidad.setValue(valor); }
}
