package com.ialexanderc.vecindex.modelo.utilidades;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.ialexanderc.vecindex.R;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class Formulario implements TextWatcher {
    private final int COLOR_BOTON;

    private static class Campo {
        final EditText et;
        final TextView error;
        final Predicate<String> valido;
        boolean tocado;

        Campo(EditText et, TextView error, Predicate<String> valido) {
            this.et = et; this.error = error; this.valido = valido;
        }
    }

    private final List<Campo> campos = new ArrayList<>();
    private final MaterialButton boton;

    public Formulario(MaterialButton boton, int COLOR_BOTON) {
        this.boton = boton;
        this.COLOR_BOTON = COLOR_BOTON;
    }

    public Formulario agregar(EditText et, @Nullable TextView error, Predicate<String> valido) {
        campos.add(new Campo(et, error, valido));
        et.addTextChangedListener(this);
        return this;
    }

    public boolean validar() {
        campos.forEach(c -> c.tocado = true);
        return refrescar();
    }

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) {
        for (Campo c : campos) c.tocado |= c.et.length() > 0;
        refrescar();
    }

    @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
    @Override public void afterTextChanged(Editable s) {}

    private boolean refrescar() {
        Context ctx = boton.getContext();
        boolean todoValido = true, hayError = false;

        for (Campo c : campos) {
            boolean valido = c.valido.test(c.et.getText().toString());
            boolean error = !valido && c.tocado;
            int color = ContextCompat.getColor(ctx, error ? R.color.rosa : R.color.terciario);

            if (c.error != null) c.error.setVisibility(error ? View.VISIBLE : View.INVISIBLE);
            c.et.setBackgroundResource(error ? R.drawable.circulo_error : R.drawable.circulo);
            c.et.setTextColor(color);
            c.et.setHintTextColor(color);

            todoValido &= valido;
            hayError |= error;
        }
        boton.setBackgroundTintList(ColorStateList.valueOf(
                hayError ? ContextCompat.getColor(ctx, R.color.rosa) : COLOR_BOTON));
        return todoValido;
    }
}