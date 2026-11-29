package com.ialexanderc.vecindex.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.ialexanderc.vecindex.modelo.habitante.Habitante;
import com.ialexanderc.vecindex.modelo.habitante.Membresia;

public class HabitanteViewModel extends ViewModel {
    private final MutableLiveData<Integer> pagina = new MutableLiveData<>(0);
    private final MutableLiveData<Boolean> conComunidad = new MutableLiveData<>(false);
    private final MutableLiveData<Habitante> habitante = new MutableLiveData<>();
    private final MutableLiveData<Membresia> membresia = new MutableLiveData<>();
    private final MutableLiveData<Boolean> seleccionarPunto = new MutableLiveData<>(false);

    public LiveData<Integer> getPagina() { return pagina; }
    public LiveData<Boolean> getConComunidad() { return conComunidad; }
    public LiveData<Habitante> getHabitante() {return habitante;}
    public LiveData<Membresia> getMembresia() {return membresia;}
    public LiveData<Boolean> getSeleccionarPunto() { return seleccionarPunto; }
    public void setPagina(int p) { pagina.setValue(p); }
    public void setConComunidad(boolean valor) { conComunidad.setValue(valor); }
    public void setHabitante(Habitante valor) { habitante.setValue(valor);}
    public void setMembresia(Membresia valor) {membresia.setValue(valor);}
    public void setSeleccionarPunto(boolean valor) { seleccionarPunto.setValue(valor); }

}