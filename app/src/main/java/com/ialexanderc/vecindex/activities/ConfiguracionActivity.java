package com.ialexanderc.vecindex.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.RadioGroup;
import android.widget.Spinner;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.os.LocaleListCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.ialexanderc.vecindex.R;

import java.util.Locale;

public class ConfiguracionActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_configuracion);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        int guardado = getSharedPreferences("theme", MODE_PRIVATE)
                .getInt("night_mode", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);

        RadioGroup temas = findViewById(R.id.rg_tema);
        if (guardado == AppCompatDelegate.MODE_NIGHT_NO) temas.check(R.id.rb_tema_claro);
        else if (guardado == AppCompatDelegate.MODE_NIGHT_YES) temas.check(R.id.rb_tema_oscuro);
        else temas.check(R.id.rb_tema_sistema);

        temas.setOnCheckedChangeListener((grupo, id) -> {
            int modo;
            if (id == R.id.rb_tema_claro) modo = AppCompatDelegate.MODE_NIGHT_NO;
            else if (id == R.id.rb_tema_oscuro) modo = AppCompatDelegate.MODE_NIGHT_YES;
            else modo = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;

            getSharedPreferences("theme", MODE_PRIVATE).edit().putInt("night_mode", modo).apply();
            AppCompatDelegate.setDefaultNightMode(modo);
        });
        String[] codigos = {"es", "en"};
        String actual;
        if(AppCompatDelegate.getApplicationLocales().isEmpty()){
            actual = Locale.getDefault().getLanguage();
        }else {
            actual = AppCompatDelegate.getApplicationLocales().get(0).getLanguage();
        }

        int posicionActual = actual.equals("en") ? 1 : 0;

        Spinner idiomas = findViewById(R.id.spinner_idioma);
        idiomas.setSelection(posicionActual);
        idiomas.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if(position == posicionActual) return;
                String elegido = codigos[position];
                getSharedPreferences("idioma", MODE_PRIVATE).edit().putString("idioma", elegido).apply();
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(elegido));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
    }
}