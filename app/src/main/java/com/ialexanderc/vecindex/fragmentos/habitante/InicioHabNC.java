package com.ialexanderc.vecindex.fragmentos.habitante;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.databinding.FragmentInicioHabNCBinding;
import com.ialexanderc.vecindex.modelo.habitante.Membresia;
import com.ialexanderc.vecindex.modelo.utilidades.membresias.ItemInicio;
import com.ialexanderc.vecindex.modelo.utilidades.membresias.MembresiasAdapter;
import com.ialexanderc.vecindex.modelo.utilidades.membresias.Titulo;

import java.util.ArrayList;
import java.util.List;

public class InicioHabNC extends Fragment {
    private FragmentInicioHabNCBinding binding;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentInicioHabNCBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Context contexto = requireContext().getApplicationContext();
        new Thread(() -> {
            List<Membresia> membresias = Membresia.obtenerLocales(contexto);
            List<Membresia> solicitudes = Membresia.obtenerSolicitudesLocales(contexto);
            Activity actividad = getActivity();
            if(actividad == null) return;
            actividad.runOnUiThread(() -> {
                if(isAdded() && binding != null) mostrar(membresias, solicitudes);
            });
        }).start();
    }

    private void mostrar(List<Membresia> membresias, List<Membresia> solicitudes){
        List<ItemInicio> items = new ArrayList<>();
        if(!membresias.isEmpty()){
            items.add(titulo(R.string.tus_comunidades));
            items.addAll(membresias);
        }
        if(!solicitudes.isEmpty()){
            items.add(titulo(R.string.tus_solicitudes));
            items.addAll(solicitudes);
        }
        binding.layoutSinComunidad.setVisibility(membresias.isEmpty() ? View.VISIBLE : View.GONE);
        binding.rvMembresias.setAdapter(new MembresiasAdapter(items, membresia -> {
            //TODO: me falta implementar el detalle de la solicitud o mandar a inicioHab
        }));
    }

    private Titulo titulo(int idTexto){
        Titulo titulo = new Titulo();
        titulo.setTexto(getString(idTexto));
        return  titulo;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}