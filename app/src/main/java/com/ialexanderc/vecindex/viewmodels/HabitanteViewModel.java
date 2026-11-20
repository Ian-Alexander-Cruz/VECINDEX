package com.ialexanderc.vecindex.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.ialexanderc.vecindex.modelo.habitante.Habitante;

public class HabitanteViewModel extends ViewModel {

    private final MutableLiveData<Boolean> conComunidad = new MutableLiveData<>(false);
    private final MutableLiveData<Integer> pagina = new MutableLiveData<>(0);
    private final MutableLiveData<Habitante> habitante = new MutableLiveData<>();

    public LiveData<Boolean> getConComunidad() { return conComunidad; }
    public LiveData<Integer> getPagina() { return pagina; }
    public LiveData<Habitante> getHabitante(){return habitante;};
    public void setConComunidad(boolean valor) { conComunidad.setValue(valor); }
    public void setHabitante(Habitante valor){habitante.setValue(valor);}
    public void setPagina(int p) { pagina.setValue(p); }


}
