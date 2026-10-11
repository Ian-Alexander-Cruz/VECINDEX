package com.ialexanderc.vecindex.fragmentos.general;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.activities.HabitanteActivity;
import com.ialexanderc.vecindex.activities.RepresentanteActivity;
import com.ialexanderc.vecindex.modelo.habitante.Habitante;

public class Cabecera extends Fragment {

    public Cabecera() {
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_cabecera, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        ImageButton btnMenu = view.findViewById(R.id.btn_menu_lateral);
        if (requireActivity() instanceof RepresentanteActivity) {
            btnMenu.setOnClickListener(v -> {
                DrawerLayout drawer = requireActivity().findViewById(R.id.drawerRep);
                if (drawer != null) {
                    drawer.openDrawer(GravityCompat.START);
                }
            });
        }else if (requireActivity() instanceof HabitanteActivity){
            btnMenu.setOnClickListener(v -> {
                DrawerLayout drawer = requireActivity().findViewById(R.id.drawer);
                if (drawer != null) {
                    drawer.openDrawer(GravityCompat.START);
                }
            });
        }
    }
}