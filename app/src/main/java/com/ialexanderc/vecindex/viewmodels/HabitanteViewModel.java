package com.ialexanderc.vecindex.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.ialexanderc.vecindex.modelo.general.Encuesta;
import com.ialexanderc.vecindex.modelo.general.Evento;
import com.ialexanderc.vecindex.modelo.general.Peticion;
import com.ialexanderc.vecindex.modelo.general.Publicacion;

import java.util.Collections;
import java.util.List;

public class HabitanteViewModel extends ViewModel {
    private final MutableLiveData<Integer> pagina = new MutableLiveData<>(0);
    private final MutableLiveData<Boolean> conComunidad = new MutableLiveData<>(false);

    public LiveData<Integer> getPagina() { return pagina; }
    public LiveData<Boolean> getConComunidad() { return conComunidad; }
    public void setPagina(int p) { pagina.setValue(p); }
    public void setConComunidad(boolean valor) { conComunidad.setValue(valor); }

}