package com.ialexanderc.vecindex.fragmentos.representante;


import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.ialexanderc.vecindex.R;
import com.google.android.material.button.MaterialButton;
import com.ialexanderc.vecindex.modelo.general.Evento;
import com.ialexanderc.vecindex.modelo.utilidades.Formulario;
import com.ialexanderc.vecindex.viewmodels.RepresentanteViewModel;

import java.util.Calendar;
import java.util.Locale;
import java.util.ArrayList;

public class CrearEvento extends DialogFragment {

    public CrearEvento() {

    }

    @Override
    public void onStart() {
        super.onStart();

        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            getDialog().getWindow().setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_crear_evento, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RepresentanteViewModel vm = new ViewModelProvider(requireActivity()).get(RepresentanteViewModel.class);


        EditText etTitulo = view.findViewById(R.id.et_titulo_evento);
        EditText etDescripcion = view.findViewById(R.id.et_descripcion_evento);
        EditText etFecha = view.findViewById(R.id.et_fecha_evento);
        Spinner spinnerTipo = view.findViewById(R.id.spinner_tipo_evento);

        MaterialButton btnCrearEvento = view.findViewById(R.id.btn_crear_evento);

        Formulario formulario = new Formulario(btnCrearEvento, ContextCompat.getColor(requireContext(), R.color.azul));
        formulario.agregar(etTitulo, null, s -> !s.trim().isEmpty() && s.trim().length() <= 150);
        formulario.agregar(etFecha, null, s -> !s.trim().isEmpty());

        etFecha.setOnClickListener(a -> {
            Calendar hoy = Calendar.getInstance();
            DatePickerDialog calendario = new DatePickerDialog(requireContext(), (vista, anio, mes, dia) -> {
                new TimePickerDialog(requireContext(), (vista2, hora, minuto) -> {
                    etFecha.setText(String.format(Locale.getDefault(), "%02d/%02d/%d %02d:%02d",
                            dia, mes + 1, anio, hora, minuto));
                }, hoy.get(Calendar.HOUR_OF_DAY), hoy.get(Calendar.MINUTE), true).show();
            }, hoy.get(Calendar.YEAR), hoy.get(Calendar.MONTH), hoy.get(Calendar.DAY_OF_MONTH));
            calendario.getDatePicker().setMinDate(System.currentTimeMillis());
            calendario.show();
        });

        view.findViewById(R.id.btn_cerrar_dialog).setOnClickListener(a -> {
            dismiss();
        });

        btnCrearEvento.setOnClickListener(a -> {
            if (!formulario.validar()){
                Toast.makeText(view.getContext(), "Ingresa los campos correctamente", Toast.LENGTH_SHORT).show();
            }else{
                String titulo = etTitulo.getText().toString().trim();
                String descripcion = etDescripcion.getText().toString().trim();
                String fecha = etFecha.getText().toString();

                Evento evento = new Evento(
                        0,
                        spinnerTipo.getSelectedItemPosition(),
                        titulo,
                        descripcion.isEmpty() ? null : descripcion,
                        fecha);

                Log.d("CrearEvento", "Evento: " + evento.getTitulo() + " | " + evento.getFechaEvento()
                        + " | tipo " + evento.getIdTipoEvento());

                ArrayList<Evento> lista = vm.getEventos().getValue();
                if (lista == null){
                    lista = new ArrayList<>();
                }
                lista.add(evento);
                vm.setEventos(lista);

                Toast.makeText(view.getContext(), "Evento creado", Toast.LENGTH_SHORT).show();
                dismiss();
            }
        });

    }
}