package com.ialexanderc.vecindex.fragmentos.habitante;

import android.content.ActivityNotFoundException;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.DialogFragment;

import com.google.android.material.button.MaterialButton;
import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.modelo.general.Peticion;
import com.ialexanderc.vecindex.modelo.utilidades.Formulario;

import java.util.ArrayList;
import java.util.List;

public class CrearPeticionConMapa extends DialogFragment {

    private ImageView imgFoto;
    Uri uriFotoActual;

    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() != null && getDialog().getWindow() != null) {
            Window ventana = getDialog().getWindow();
            ventana.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            // altura limitada para que el ScrollView se desplace y no se corte la parte superior
            DisplayMetrics medidas = getResources().getDisplayMetrics();
            int alto = (int) (medidas.heightPixels * 0.85f);
            ventana.setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, alto);
        }
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_crear_peticion_con_mapa, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        view.findViewById(R.id.btn_cerrar_dialog).setOnClickListener(v -> dismiss());

        EditText etTitulo = view.findViewById(R.id.et_titulo_peticion);
        EditText etDescripcion = view.findViewById(R.id.et_descripcion_peticion);
        EditText etDireccionProblema = view.findViewById(R.id.et_direccion_problema);
        EditText etDetallesUbicacion = view.findViewById(R.id.et_detalles_ubicacion);

        MaterialButton enviar = view.findViewById(R.id.btn_enviar_peticion);

        Formulario formulario = new Formulario(enviar, ContextCompat.getColor(requireContext(), R.color.azul));
        formulario.agregar(etTitulo, null, s -> !s.trim().isEmpty() && s.trim().length() <= 50);
        formulario.agregar(etDescripcion, null, s -> !s.trim().isEmpty() && s.trim().length() <= 100);
        formulario.agregar(etDireccionProblema,   null, s -> !s.trim().isEmpty() && s.trim().length() <= 100);
        formulario.agregar(etDetallesUbicacion,    null, s -> !s.trim().isEmpty() && s.trim().length() <= 200);



        Spinner spinnerTipoProblema = view.findViewById(R.id.spinner_tipo_problema);
        imgFoto = view.findViewById(R.id.img_fotos_evidencia);
        imgFoto.setOnClickListener(v -> abrirGaleria());

        enviar.setOnClickListener(v -> {
            if(!formulario.validar()){
                Toast.makeText(requireContext(), "Completa los campos correctamente", Toast.LENGTH_SHORT).show();
                return;
            }
            if(spinnerTipoProblema.getSelectedItemPosition() == 0){
                Toast.makeText(requireContext(), "Selecciona un tipo de problema", Toast.LENGTH_SHORT).show();
                return;
            }
            if(fotosUri.isEmpty()){
                Toast.makeText(requireContext(), "Selecciona una foto por lo menos", Toast.LENGTH_SHORT).show();
                return;
            }
            Peticion peticion = new Peticion(etTitulo.getText().toString(), etDescripcion.getText().toString(), etDireccionProblema.getText().toString(), etDetallesUbicacion.getText().toString());
            peticion.setIdTipoProblema(spinnerTipoProblema.getSelectedItemPosition());
            Bundle args = getArguments();
            if (args != null) {
                peticion.setLatitud(args.getDouble("latitud", 0));
                peticion.setLongitud(args.getDouble("longitud", 0));
            }
            Bundle resultado = new Bundle();
            resultado.putParcelable("peticion", peticion);
            getParentFragmentManager().setFragmentResult("peticion_creada", resultado);
            dismiss();

        });

        launcherGaleria = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uriSeleccionada -> {
                    if (uriSeleccionada != null) {
                        fotosUri.add(uriSeleccionada);
                        uriFotoActual = uriSeleccionada;
                        imgFoto.setImageURI(uriFotoActual);
                        Toast.makeText(requireContext(), "Imagen cargada desde la Galería", Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }
    private final List<Uri> fotosUri = new ArrayList<>();

    private ActivityResultLauncher<String> launcherGaleria;


    private void abrirGaleria(){
        try {
            launcherGaleria.launch("image/*");
        } catch (ActivityNotFoundException e) {
            Toast.makeText(requireContext(), "No se encontró aplicación de galería", Toast.LENGTH_SHORT).show();
        }
    }


}