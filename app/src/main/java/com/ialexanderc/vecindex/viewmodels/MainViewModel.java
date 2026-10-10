package com.ialexanderc.vecindex.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.ialexanderc.vecindex.modelo.Habitante.Habitante;
import com.ialexanderc.vecindex.modelo.Representante.Representante;

public class MainViewModel extends ViewModel {
    private final MutableLiveData<Habitante> habitante = new MutableLiveData<>();
    private final MutableLiveData<Representante> representante = new MutableLiveData<>();


    public LiveData<Representante> getRepresentante(){
        return representante;
    }
    public void setRepresentante(Representante param) {
        representante.setValue(param);
    }


    public LiveData<Habitante> getHabitante(){
        return habitante;
    }
    public void setHabitante(Habitante param) {
        habitante.setValue(param);
    }
}
