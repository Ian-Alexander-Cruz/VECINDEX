package com.ialexanderc.vecindex.fragmentos.general;

import static com.ialexanderc.vecindex.modelo.utilidades.XMLUtilities.irA;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.modelo.general.Evento;
import com.ialexanderc.vecindex.modelo.general.EventoItem;
import com.ialexanderc.vecindex.modelo.utilidades.ItemLista;
import com.ialexanderc.vecindex.modelo.utilidades.ItemsAdapter;
import com.ialexanderc.vecindex.viewmodels.HabitanteViewModel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ListaEventos extends Fragment {

    public ListaEventos() { super(R.layout.fragment_eventos); }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }
}