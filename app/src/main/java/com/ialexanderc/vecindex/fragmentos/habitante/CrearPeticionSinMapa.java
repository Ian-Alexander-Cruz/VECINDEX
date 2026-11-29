package com.ialexanderc.vecindex.fragmentos.habitante;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Parcelable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.modelo.general.Evento;
import com.ialexanderc.vecindex.modelo.general.Peticion;
import com.ialexanderc.vecindex.modelo.utilidades.Formulario;
import android.net.Uri;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import java.util.ArrayList;
import java.util.List;

import java.text.Normalizer;

public class CrearPeticionSinMapa extends DialogFragment {

    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            getDialog().getWindow().setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_crear_peticion_sin_mapa, container, false);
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

        enviar.setOnClickListener(v -> {
            if(!formulario.validar()){
                Toast.makeText(requireContext(), "Completa los campos correctamente", Toast.LENGTH_SHORT).show();
                return;
            }
            if(spinnerTipoProblema.getSelectedItemPosition() == 0){
                Toast.makeText(requireContext(), "Selecciona un tipo de problema", Toast.LENGTH_SHORT).show();
                return;
            }
            Peticion peticion = new Peticion(etTitulo.getText().toString(), etDescripcion.getText().toString(), etDireccionProblema.getText().toString(), etDetallesUbicacion.getText().toString());
            dismiss();

        });

        imgFotos = view.findViewById(R.id.img_fotos_evidencia);
        imgFotos.setOnClickListener(v -> seleccionarFoto.launch("image/*"));
    }
    private final List<Uri> fotosUri = new ArrayList<>();
    private ImageView imgFotos;

    private final ActivityResultLauncher<String> seleccionarFoto =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    fotosUri.add(uri);                 // guarda la URI para enviarla después
                    imgFotos.setImageURI(uri);         // la muestra en el ImageView
                }
                if (fotosUri.isEmpty()) {
                    Toast.makeText(requireContext(), "Agrega al menos una foto", Toast.LENGTH_SHORT).show();
                    return;
                }
            });


}