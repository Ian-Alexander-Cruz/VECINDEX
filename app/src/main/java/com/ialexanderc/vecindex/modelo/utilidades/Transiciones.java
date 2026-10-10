package com.ialexanderc.vecindex.modelo.utilidades;

import androidx.viewpager2.widget.ViewPager2;

public final class Transiciones {
    private Transiciones() {}

    public static final ViewPager2.PageTransformer ESCALA = (page, pos) -> {
        float a = Math.abs(pos);
        page.setAlpha(1 - 0.5f * a);
        page.setScaleX(1 - 0.08f * a);
        page.setScaleY(1 - 0.08f * a);
    };
}
