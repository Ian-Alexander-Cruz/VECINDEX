package com.ialexanderc.vecindex.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.modelo.habitante.Habitante;
import com.ialexanderc.vecindex.modelo.habitante.Representante;
import com.ialexanderc.vecindex.modelo.habitante.Usuario;
import com.ialexanderc.vecindex.viewmodels.HabitanteViewModel;

public class PerfilActivity extends AppCompatActivity {

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_perfil);



        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Habitante habitante = getIntent().getParcelableExtra("HABITANTE");
        Representante representante = getIntent().getParcelableExtra("REPRESENTANTE");

        txtNombre = findViewById(R.id.txt_perfil_etq_nombre);
        etNombre = findViewById(R.id.et_perfil_nombre);
        etCorreo = findViewById(R.id.et_perfil_correo);
        txtRol = findViewById(R.id.txt_perfil_rol);

        if(habitante != null){
            cargarPerfil(habitante);
        } else if(representante != null){
            cargarPerfil(representante);
        }



    }
    TextView txtNombre;
    EditText etNombre;
    EditText etCorreo;
    TextView txtRol;



    public void cargarPerfil(Usuario usuario){
        etNombre.setText(usuario.getNombre());
        etCorreo.setText(usuario.getCorreo());
        txtRol.setText(getString(R.string.rol_formato, usuario.getRol()));
    }
}
