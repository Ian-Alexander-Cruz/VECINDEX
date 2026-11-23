package com.ialexanderc.vecindex.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.ialexanderc.vecindex.modelo.general.Evento;

import java.util.ArrayList;

public class RepresentanteViewModel extends ViewModel {

    private final MutableLiveData<Integer> pagina = new MutableLiveData<>(0);
    private final MutableLiveData<Boolean> conComunidad = new MutableLiveData<>(false);
    private final MutableLiveData<ArrayList<Evento>> eventos = new MutableLiveData<>();

    public LiveData<Integer> getPagina() { return pagina; }
    public LiveData<Boolean> getConComunidad() { return conComunidad; }
    public LiveData<ArrayList<Evento>> getEventos(){return eventos;}
    public void setPagina(int p) { pagina.setValue(p); }
    public void setConComunidad(boolean valor) { conComunidad.setValue(valor); }
    public void setEventos(ArrayList<Evento> valor){eventos.setValue(valor);}

}
