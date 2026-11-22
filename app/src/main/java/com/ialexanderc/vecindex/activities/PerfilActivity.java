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

import com.google.android.material.button.MaterialButton;
import com.ialexanderc.vecindex.R;

public class PerfilActivity extends AppCompatActivity {

    private EditText etNombre;
    private EditText etCorreo;
    private TextView txtErrorNombre;
    private TextView txtErrorCorreo;
    private TextView txtRol;

    private MaterialButton btnGuardar;
    private MaterialButton btnCambiarContra;
    private MaterialButton btnEliminar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_perfil);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void cargarPerfil() {

    }

    private void guardarCambios() {

    }

    private void confirmarEliminar() {

    }

    private void eliminarCuenta() {

    }

    private void mostrarCargando(boolean cargando) {
        btnGuardar.setEnabled(!cargando);
        btnCambiarContra.setEnabled(!cargando);
        btnEliminar.setEnabled(!cargando);
        btnGuardar.setText(cargando ? getString(R.string.estado_guardando) : getString(R.string.guardar_cambios));
    }

    private void volverAlLogin() {
        Intent intent = new Intent(this, Acceso.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}