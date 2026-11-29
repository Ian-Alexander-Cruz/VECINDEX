package com.ialexanderc.vecindex.activities;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Parcelable;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.gson.JsonObject;
import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.databinding.ActivityPerfilBinding;
import com.ialexanderc.vecindex.fragmentos.api.ApiVecindex;
import com.ialexanderc.vecindex.fragmentos.general.CambiarContra;
import com.ialexanderc.vecindex.modelo.habitante.Usuario;
import com.ialexanderc.vecindex.modelo.utilidades.Formulario;
import com.ialexanderc.vecindex.modelo.utilidades.Sesion;
import com.ialexanderc.vecindex.modelo.utilidades.Validador;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PerfilActivity extends AppCompatActivity {
    private ActivityPerfilBinding binding;
    private Usuario usuario;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityPerfilBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Parcelable dato = getIntent().getParcelableExtra("USUARIO");
        if(!(dato instanceof Usuario)){
            finish();
            return;
        }
        usuario = (Usuario) dato;

        binding.etPerfilNombre.setText(usuario.getNombre());
        binding.etPerfilCorreo.setText(usuario.getCorreo());
        binding.txtPerfilRol.setText(getString(R.string.rol_valor, usuario.getRol()));

        Formulario formulario = new Formulario(binding.btnGuardarPerfil, Color.parseColor("#201C4E"));
        formulario.agregar(binding.etPerfilNombre, binding.txtErrNombre, Validador::validarNombre);
        formulario.agregar(binding.etPerfilCorreo, binding.txtErrCorreo, Validador::validarCorreo);

        binding.btnGuardarPerfil.setOnClickListener(v -> {
            if(!formulario.validar()){
                Toast.makeText(this, R.string.aviso_ingresa_campos, Toast.LENGTH_SHORT).show();
                return;
            }
            guardar(null);
        });

        binding.btnCambiarContra.setOnClickListener(v -> new CambiarContra().show(getSupportFragmentManager(), "CambiarContra"));

        getSupportFragmentManager().setFragmentResultListener("cambiar_contra", this, (clave, datos) -> {
            if(!formulario.validar()){
                Toast.makeText(this, R.string.aviso_ingresa_campos, Toast.LENGTH_SHORT).show();
                return;
            }
            guardar(datos.getString("contra"));
        });
    }

    private void guardar(String contra){
        Usuario cambios = new Usuario();
        cambios.setNombre(binding.etPerfilNombre.getText().toString().trim());
        cambios.setCorreo(binding.etPerfilCorreo.getText().toString().trim());
        cambios.setContra(contra);

        binding.btnGuardarPerfil.setEnabled(false);
        binding.btnGuardarPerfil.setText(R.string.estado_guardando);

        cambios.editarPerfil(Sesion.getToken(this), new Callback<>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if(isFinishing() || isDestroyed()) return;
                if(response.isSuccessful() && response.body() != null){
                    usuario.setNombre(response.body().get("nombre").getAsString());
                    usuario.setCorreo(response.body().get("correo").getAsString());
                    Context contexto = getApplicationContext();
                    new Thread(() -> {
                        usuario.actualizarLocal(contexto);
                        runOnUiThread(() -> {
                            if(isFinishing() || isDestroyed()) return;
                            Toast.makeText(PerfilActivity.this, R.string.perfil_actualizado, Toast.LENGTH_SHORT).show();
                            Intent datos = new Intent();
                            datos.putExtra("USUARIO", (Parcelable) usuario);
                            setResult(RESULT_OK, datos);
                            finish();
                        });
                    }).start();
                    return;
                }
                String error = ApiVecindex.leerError(response);
                Toast.makeText(PerfilActivity.this, error != null ? error : getString(R.string.error_generico), Toast.LENGTH_LONG).show();
                if(response.code() == 401 || response.code() == 403) {
                    Sesion.cerrar(PerfilActivity.this);
                    Intent intent = new Intent(PerfilActivity.this, Acceso.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    return;
                }
                restaurarBoton();
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable throwable) {
                if(isFinishing() || isDestroyed()) return;
                Toast.makeText(PerfilActivity.this, R.string.error_conectar_reintentar, Toast.LENGTH_LONG).show();
                restaurarBoton();
            }
        });
    }

    private void restaurarBoton(){
        binding.btnGuardarPerfil.setEnabled(true);
        binding.btnGuardarPerfil.setText(R.string.guardar_cambios);
    }
}
