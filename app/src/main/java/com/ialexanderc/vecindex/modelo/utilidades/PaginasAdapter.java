package com.ialexanderc.vecindex.modelo.utilidades;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import java.util.List;
import java.util.function.Supplier;

public class PaginasAdapter extends FragmentStateAdapter {
    private final List<Supplier<Fragment>> paginas;

    public PaginasAdapter(FragmentActivity a, List<Supplier<Fragment>> paginas) {
        super(a);
        this.paginas = paginas;
    }

    @NonNull
    @Override
    public Fragment createFragment(int posicion) { return paginas.get(posicion).get(); }

    @Override
    public int getItemCount() { return paginas.size(); }
}

