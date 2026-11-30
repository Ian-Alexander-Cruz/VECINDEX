package com.ialexanderc.vecindex.fragmentos.representante;

import static com.ialexanderc.vecindex.modelo.utilidades.XMLUtilities.irAActivityIzquierda;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.gson.JsonObject;
import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.activities.Acceso;
import com.ialexanderc.vecindex.databinding.FragmentSolicitudesEntradaBinding;
import com.ialexanderc.vecindex.fragmentos.api.ApiVecindex;
import com.ialexanderc.vecindex.modelo.representante.Integrante;
import com.ialexanderc.vecindex.modelo.utilidades.Sesion;
import com.ialexanderc.vecindex.modelo.utilidades.habitantes.SolicitudesAdapter;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SolicitudesEntrada extends BottomSheetDialogFragment {
    private FragmentSolicitudesEntradaBinding binding;
    private SolicitudesAdapter adapter;
    private boolean ocupado;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSolicitudesEntradaBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        adapter = new SolicitudesAdapter(new ArrayList<>(), this::aceptar, this::confirmarRechazo);
        binding.recyclerSolicitudes.setAdapter(adapter);
        binding.txtSolicitudesVacio.setText(R.string.estado_cargando);
        cargar();
    }

    private void cargar(){
        Context contexto = requireContext().getApplicationContext();
        Integrante.listarSolicitudes(Sesion.getToken(contexto), new Callback<List<Integrante>>() {
            @Override
            public void onResponse(Call<List<Integrante>> call, Response<List<Integrante>> response) {
                if(!isAdded() || binding == null) return;
                if(response.isSuccessful() && response.body() != null){
                    adapter.actualizar(response.body());
                    binding.txtSolicitudesVacio.setText(R.string.sin_solicitudes);
                    binding.txtSolicitudesVacio.setVisibility(response.body().isEmpty() ? View.VISIBLE : View.GONE);
                    return;
                }
                binding.txtSolicitudesVacio.setText(R.string.sin_solicitudes);
                error(contexto, response);
            }

            @Override
            public void onFailure(Call<List<Integrante>> call, Throwable throwable) {
                if(!isAdded() || binding == null) return;
                binding.txtSolicitudesVacio.setText(R.string.aviso_sin_conexion_lectura);
            }
        });
    }

    private void aceptar(Integrante solicitud){
        if(ocupado) return;
        ocupado = true;
        Context contexto = requireContext().getApplicationContext();
        solicitud.aceptar(Sesion.getToken(contexto), respuesta(contexto, R.string.solicitud_aceptada));
    }

    private void confirmarRechazo(Integrante solicitud){
        new MaterialAlertDialogBuilder(requireContext())
                .setMessage(getString(R.string.rechazar_solicitud_confirmar, solicitud.getNombre()))
                .setNegativeButton(R.string.cancelar, null)
                .setPositiveButton(R.string.rechazar, (dialogo, boton) -> rechazar(solicitud))
                .show();
    }

    private void rechazar(Integrante solicitud){
        if(ocupado) return;
        ocupado = true;
        Context contexto = requireContext().getApplicationContext();
        solicitud.rechazar(Sesion.getToken(contexto), respuesta(contexto, R.string.solicitud_rechazada));
    }

    private Callback<JsonObject> respuesta(Context contexto, int mensaje){
        return new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                ocupado = false;
                if(!isAdded() || binding == null) return;
                if(response.isSuccessful()){
                    Toast.makeText(contexto, mensaje, Toast.LENGTH_SHORT).show();
                    cargar();
                    return;
                }
                error(contexto, response);
                if(response.code() == 404) cargar();
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable throwable) {
                ocupado = false;
                if(!isAdded() || binding == null) return;
                Toast.makeText(contexto, R.string.error_conectar_reintentar, Toast.LENGTH_SHORT).show();
            }
        };
    }

    private void error(Context contexto, Response<?> response){
        String error = ApiVecindex.leerError(response);
        Toast.makeText(contexto, error != null ? error : getString(R.string.error_generico), Toast.LENGTH_LONG).show();
        if(response.code() == 401 || response.code() == 403){
            Sesion.cerrar(contexto);
            dismiss();
            irAActivityIzquierda(requireActivity(), Acceso.class, true);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
