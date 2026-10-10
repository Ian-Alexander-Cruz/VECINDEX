package com.ialexanderc.vecindex.fragmentos.general;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.ialexanderc.vecindex.R;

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

        view.findViewById(R.id.btn_menu_lateral).setOnClickListener(v -> {
            if (getParentFragment() != null && getParentFragment().getView() != null) {
                DrawerLayout drawer = getParentFragment().getView().findViewById(R.id.drawer);
                if (drawer != null) {
                    drawer.openDrawer(GravityCompat.START);
                }
            }
        });
    }
}