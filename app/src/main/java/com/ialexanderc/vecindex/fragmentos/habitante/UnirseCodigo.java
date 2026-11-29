package com.ialexanderc.vecindex.fragmentos.habitante;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.databinding.FragmentUnirseCodigoBinding;
import com.ialexanderc.vecindex.fragmentos.general.BuscarComunidad;

import java.util.regex.Pattern;


public class UnirseCodigo extends DialogFragment {
    private static final Pattern PATRON_CODIGO = Pattern.compile("^(?:[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}|[A-Z0-9]{5}(?:-[A-Z0-9]{5}){3})$", Pattern.CASE_INSENSITIVE);
    private FragmentUnirseCodigoBinding binding;

    private final ActivityResultLauncher<Intent> escaner = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), resultado -> {
                if(resultado.getResultCode() != Activity.RESULT_OK || resultado.getData() == null || binding == null)return;
                String codigo = resultado.getData().getStringExtra("SCAN_RESULT");
                if(codigo != null) binding.etCodigo.setText(codigo.trim());
            }
    );

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentUnirseCodigoBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding.btnCerrarCodigo.setOnClickListener(v -> dismiss());

        binding.btnEscanear.setOnClickListener(v -> {
            Intent intent = new Intent("com.google.zxing.client.android.SCAN");
            intent.putExtra("SCAN_MODE", "QR_CODE_MODE");
            try {
                escaner.launch(intent);
            }catch (ActivityNotFoundException e){
                Toast.makeText(requireContext(), R.string.sin_lector_qr, Toast.LENGTH_LONG).show();
            }
        });

        binding.btnUnirse.setOnClickListener(v -> {
            String codigo = binding.etCodigo.getText().toString().trim().toUpperCase();
            if(!PATRON_CODIGO.matcher(codigo).matches()){
                binding.etCodigo.setError(getString(R.string.codigo_invalido));
                return;
            }
            Bundle argumentos = new Bundle();
            argumentos.putString("CODIGO", codigo);
            BuscarComunidad buscar = new BuscarComunidad();
            buscar.setArguments(argumentos);
            buscar.show(getParentFragmentManager(), "BuscarComunidad");
            dismiss();
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}