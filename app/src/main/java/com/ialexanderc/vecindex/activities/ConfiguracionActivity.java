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
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.fragmentos.general.CambiarContra;
import com.ialexanderc.vecindex.modelo.utilidades.VecindexApp;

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
        findViewById(R.id.view_config_cambiar_contra).setOnClickListener(v -> {
            CambiarContra cambiarContra = new CambiarContra();
            cambiarContra.show(getSupportFragmentManager(), "cambiar_contra");
        });

        // Idioma: el spinner usa @array/idiomas, donde 0 = Español y 1 = English.
        Spinner spinnerIdioma = findViewById(R.id.spinner_idioma);

        // Se marca la opción que el usuario está viendo antes de escuchar los cambios,
        // para que al abrir la pantalla no se dispare un cambio de idioma sin querer.
        boolean enEspanol = VecindexApp.idiomaActual().startsWith(VecindexApp.IDIOMA_ESPANOL);
        spinnerIdioma.setSelection(enEspanol ? 0 : 1);

        spinnerIdioma.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> padre, View vista, int posicion, long id) {
                VecindexApp.aplicarIdioma(posicion == 1 ? VecindexApp.IDIOMA_INGLES : VecindexApp.IDIOMA_ESPANOL);
            }

            @Override
            public void onNothingSelected(AdapterView<?> padre) {
                // El spinner siempre tiene una opción marcada, así que no hay nada que hacer.
            }
        });
    }
}