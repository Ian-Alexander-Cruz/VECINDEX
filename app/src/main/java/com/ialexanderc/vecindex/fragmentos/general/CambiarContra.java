package com.ialexanderc.vecindex.fragmentos.general;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.databinding.FragmentCambiarContraBinding;
import com.ialexanderc.vecindex.modelo.utilidades.Formulario;
import com.ialexanderc.vecindex.modelo.utilidades.Validador;

public class CambiarContra extends DialogFragment {
    private FragmentCambiarContraBinding binding;

    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            getDialog().getWindow().setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentCambiarContraBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Formulario formulario = new Formulario(binding.btnGuardarContrasena, ContextCompat.getColor(requireContext(), R.color.azul));
        formulario.agregar(binding.etContrasenaNueva, null, Validador::validarContra);
        formulario.agregar(binding.etContrasenaConfirmar, null, s -> s.equals(binding.etContrasenaNueva.getText().toString()));

        binding.btnGuardarContrasena.setOnClickListener(v -> {
            String nueva = binding.etContrasenaNueva.getText().toString();
            if(!formulario.validar()) {
                int aviso = Validador.validarContra(nueva) ? R.string.contrasena_no_coincide : R.string.contrasena_regla;
                Toast.makeText(requireContext(), aviso, Toast.LENGTH_LONG).show();
                return;
            }
            Bundle datos = new Bundle();
            datos.putString("contra", nueva);
            getParentFragmentManager().setFragmentResult("cambiar_contra", datos);
            dismiss();
        });

        binding.btnCerrarContrasena.setOnClickListener(v -> dismiss());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}