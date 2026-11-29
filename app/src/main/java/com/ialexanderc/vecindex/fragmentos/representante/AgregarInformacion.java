package com.ialexanderc.vecindex.fragmentos.representante;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.modelo.general.Publicacion;
import com.ialexanderc.vecindex.modelo.utilidades.Formulario;
import com.ialexanderc.vecindex.modelo.utilidades.inicioHab.ItemsInicioHab;
import com.ialexanderc.vecindex.viewmodels.RepresentanteViewModel;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class AgregarInformacion extends DialogFragment {
    private static final String ARG_EDITAR = "editar";

    private String rutaImagen;

    private final ActivityResultLauncher<String> galeria = registerForActivityResult(
            new ActivityResultContracts.GetContent(), uri -> {
                if (uri == null) return;

                rutaImagen = uri.toString();

                ImageView imagen = requireView().findViewById(R.id.img_informacion);
                imagen.setImageTintList(null);
                imagen.setPadding(0, 0, 0, 0);
                imagen.setScaleType(ImageView.ScaleType.CENTER_CROP);
                imagen.setImageURI(uri);
            });

    public AgregarInformacion() { super(R.layout.fragment_agregar_informacion); }

    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            getDialog().getWindow().setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        boolean editar = getArguments() != null && getArguments().getBoolean(ARG_EDITAR);
        if (editar) {
            ((TextView) view.findViewById(R.id.tv_titulo_dialog)).setText("Editar información");
            ((MaterialButton) view.findViewById(R.id.btn_publicar_informacion)).setText("Guardar cambios");
            view.findViewById(R.id.btn_eliminar_informacion).setVisibility(View.VISIBLE);
        }

        view.findViewById(R.id.btn_cerrar_dialog).setOnClickListener(v -> dismiss());

        RepresentanteViewModel vm = new ViewModelProvider(requireActivity()).get(RepresentanteViewModel.class);

        EditText etTitulo = view.findViewById(R.id.et_titulo_informacion);
        EditText etDescripcion = view.findViewById(R.id.et_descripcion_informacion);
        ImageView imagen = view.findViewById(R.id.img_informacion);

        MaterialButton btnPublicar = view.findViewById(R.id.btn_publicar_informacion);

        Formulario formulario = new Formulario(btnPublicar, ContextCompat.getColor(requireContext(), R.color.azul));
        formulario.agregar(etTitulo, null, s -> !s.trim().isEmpty() && s.trim().length() <= 60);
        formulario.agregar(etDescripcion, null, s -> !s.trim().isEmpty() && s.trim().length() <= 500);

        imagen.setOnClickListener(a -> galeria.launch("image/*"));

        btnPublicar.setOnClickListener(a -> {
            if (!formulario.validar()) {
                Toast.makeText(view.getContext(), R.string.aviso_ingresa_campos, Toast.LENGTH_SHORT).show();
            } else {
                String titulo = etTitulo.getText().toString().trim();
                String descripcion = etDescripcion.getText().toString().trim();

                Calendar hoy = Calendar.getInstance();
                String fecha = String.format(Locale.getDefault(), "%02d/%02d/%d",
                        hoy.get(Calendar.DAY_OF_MONTH), hoy.get(Calendar.MONTH) + 1, hoy.get(Calendar.YEAR));

                Publicacion publicacion = new Publicacion(0, titulo, descripcion, rutaImagen, fecha);

                ArrayList<ItemsInicioHab> lista = vm.getItems().getValue();
                if (lista == null) {
                    lista = new ArrayList<>();
                }
                lista.add(publicacion);
                vm.setItems(lista);

                Toast.makeText(view.getContext(), R.string.aviso_publicacion_creada, Toast.LENGTH_SHORT).show();
                dismiss();
            }
        });
    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();
    }
}