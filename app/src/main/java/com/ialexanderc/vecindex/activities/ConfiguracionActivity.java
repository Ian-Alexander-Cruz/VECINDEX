package com.ialexanderc.vecindex.activities;

import android.os.Bundle;
import android.widget.RadioGroup;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.fragmentos.general.CambiarContra;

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
    }
}