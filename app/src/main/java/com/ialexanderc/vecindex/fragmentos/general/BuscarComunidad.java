package com.ialexanderc.vecindex.fragmentos.general;

import static com.ialexanderc.vecindex.modelo.utilidades.XMLUtilities.irAActivityIzquierda;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.activities.Acceso;
import com.ialexanderc.vecindex.modelo.api.ApiVecindex;
import com.ialexanderc.vecindex.modelo.general.Comunidad;
import com.ialexanderc.vecindex.modelo.utilidades.ItemLista;
import com.ialexanderc.vecindex.modelo.utilidades.ItemsAdapter;
import com.ialexanderc.vecindex.modelo.utilidades.Sesion;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;

/**
 * Diálogo donde el habitante busca una comunidad, ve los resultados y puede
 * pedir unirse.
 *
 * Reutiliza tres cosas que ya existen, sin crear clases nuevas:
 *   Comunidad    -> cada tarjeta de la lista
 *   ItemsAdapter -> el adaptador genérico
 *   ItemLista    -> la interfaz que las une
 *
 * PENDIENTE: el botón "Solicitud para unirse", que espera la ruta
 * POST /api/comunidad/solicitud.
 */
public class BuscarComunidad extends DialogFragment {

    // Lista que ve el adaptador. Se vacía y se vuelve a llenar en cada búsqueda.
    private final List<ItemLista> comunidades = new ArrayList<>();

    private RecyclerView lista;
    private ItemsAdapter adapter;
    private TextView sinResultados;
    private EditText etBuscar;
    private MaterialButton btnBuscar;

    // Llamada en curso, para cancelarla si el diálogo se cierra antes.
    private Call<?> llamada;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_buscar_comunidad, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        lista = view.findViewById(R.id.rv_comunidades);
        sinResultados = view.findViewById(R.id.txt_sin_resultados);
        etBuscar = view.findViewById(R.id.et_buscar_comunidad);
        btnBuscar = view.findViewById(R.id.btn_buscar_confirmar);

        // El XML no trae app:layoutManager, así que se pone aquí.
        lista.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ItemsAdapter(comunidades);
        lista.setAdapter(adapter);

        view.findViewById(R.id.btn_cerrar_buscar).setOnClickListener(v -> dismiss());
        btnBuscar.setOnClickListener(v -> buscar());

        // El XML pide imeOptions="actionSearch": esto hace que la lupa del
        // teclado también busque, en lugar de no hacer nada.
        etBuscar.setOnEditorActionListener((v, accion, evento) -> {
            if (accion == EditorInfo.IME_ACTION_SEARCH) {
                buscar();
                return true;
            }
            return false;
        });

        // Al abrir todavía no hay nada, así que se muestra el aviso en lugar
        // de una lista en blanco.
        mostrarResultados();
    }

    /** Se ejecuta al tocar "Buscar" o la lupa del teclado. */
    private void buscar() {
        String nombre = etBuscar.getText().toString().trim();
        if (nombre.isEmpty()) {
            Toast.makeText(requireContext(), R.string.buscar_comunidad_hint, Toast.LENGTH_SHORT).show();
            return;
        }

        mostrarCargando(true);
        llamada = ApiVecindex.listarComunidades(nombre, new ApiVecindex.CallbackComunidades() {

            @Override
            public void onExito(List<ApiVecindex.ComunidadDto> datos) {
                // Si el diálogo ya se cerró, no hay dónde pintar nada.
                if (lista == null) {
                    return;
                }
                mostrarCargando(false);

                comunidades.clear();
                for (ApiVecindex.ComunidadDto dto : datos) {
                    comunidades.add(convertir(dto));
                }
                adapter.notifyDataSetChanged();

                // Una lista vacía es una respuesta válida: significa que no
                // hay ninguna comunidad con ese nombre.
                mostrarResultados();
            }

            @Override
            public void onError(String mensaje) {
                if (lista == null) {
                    return;
                }
                mostrarCargando(false);
                Toast.makeText(requireContext(), mensaje, Toast.LENGTH_LONG).show();

                if (!Sesion.haySesion()) {
                    dismiss();
                    irAActivityIzquierda(requireActivity(), Acceso.class, true);
                }
            }
        });
    }

    /**
     * Convierte lo que manda el servidor en una tarjeta de la lista.
     *
     * El "alAbrir" que recibe es lo que hace que al tocar la tarjeta se abra
     * el detalle, igual que en Evento.
     */
    private Comunidad convertir(ApiVecindex.ComunidadDto dto) {
        // integrantes es Integer y puede venir nulo: el API no lo manda en
        // todas las rutas. Si falta, se muestra 0 en lugar de reventar.
        int cuantos = dto.getIntegrantes() != null ? dto.getIntegrantes() : 0;
        String integrantes = getString(R.string.integrante_formato, cuantos, dto.getMaximoHabitantes());

        return new Comunidad(dto.getIdComunidad(), dto.getNombre(), dto.getDescripcion(),
                integrantes, dto.getUbicacion(), this::mostrarDetalle);
    }

    /**
     * Detalle de una comunidad.
     *
     * No es una pantalla nueva: es un diálogo de Material con los datos que
     * ya traía la tarjeta.
     */
    private void mostrarDetalle(Comunidad comunidad) {
        if (lista == null) {
            return;
        }

        StringBuilder mensaje = new StringBuilder();
        if (comunidad.getDescripcion() != null) {
            mensaje.append(comunidad.getDescripcion());
        }
        if (comunidad.getUbicacion() != null) {
            mensaje.append("\n\n")
                    .append(getString(R.string.ubicacion_comunidad))
                    .append("\n")
                    .append(comunidad.getUbicacion());
        }
        if (comunidad.getIntegrantes() != null) {
            mensaje.append("\n\n").append(comunidad.getIntegrantes());
        }

        AlertDialog dialogo = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(comunidad.getNombre())
                .setMessage(mensaje.toString())
                .setNegativeButton(R.string.cerrar, null)
                .setPositiveButton(R.string.solicitud_para_unirse, (d, boton) -> {
                    // MAÑANA: POST /api/comunidad/solicitud con
                    // comunidad.getIdComunidad().
                })
                .show();

        // El botón se ve, pero apagado: la ruta de solicitud todavía no existe.
        // Para encenderlo mañana basta con borrar esta línea.
        dialogo.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);
    }

    /** Muestra la lista o el aviso de "sin resultados", según corresponda. */
    private void mostrarResultados() {
        if (comunidades.isEmpty()) {
            lista.setVisibility(View.GONE);
            sinResultados.setVisibility(View.VISIBLE);
        } else {
            lista.setVisibility(View.VISIBLE);
            sinResultados.setVisibility(View.GONE);
        }
    }

    /** Bloquea el botón mientras se espera al servidor. */
    private void mostrarCargando(boolean cargando) {
        btnBuscar.setEnabled(!cargando);
        btnBuscar.setText(cargando
                ? getString(R.string.estado_cargando)
                : getString(R.string.buscar));
    }

    @Override
    public void onDestroyView() {
        if (llamada != null) {
            llamada.cancel();
            llamada = null;
        }
        lista = null;
        adapter = null;
        sinResultados = null;
        etBuscar = null;
        btnBuscar = null;
        super.onDestroyView();
    }
}