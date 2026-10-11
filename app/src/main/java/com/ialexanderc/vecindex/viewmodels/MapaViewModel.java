package com.ialexanderc.vecindex.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.ialexanderc.vecindex.modelo.general.Peticion;

import java.util.Arrays;
import java.util.List;

public class MapaViewModel extends ViewModel {
    private final MutableLiveData<Boolean> compatible = new MutableLiveData<>(true);
    private final MutableLiveData<Peticion> seleccionada = new MutableLiveData<>();
    private final MutableLiveData<Integer> centrar = new MutableLiveData<>(0);
    private final MutableLiveData<List<Peticion>> peticiones = new MutableLiveData<>();

    public LiveData<Boolean> getCompatible() { return compatible; }
    public LiveData<Peticion> getSeleccionada() { return seleccionada; }
    public LiveData<Integer> getCentrar() { return centrar; }
    public LiveData<List<Peticion>> getPeticiones() { return peticiones; }

    public void setCompatible(boolean valor) { compatible.setValue(valor); }
    public void seleccionar(Peticion p) { seleccionada.setValue(p); }
    public void pedirCentrar() { centrar.setValue(centrar.getValue() + 1); }
    public void setPeticiones(List<Peticion> nuevas) { peticiones.setValue(nuevas); }
}