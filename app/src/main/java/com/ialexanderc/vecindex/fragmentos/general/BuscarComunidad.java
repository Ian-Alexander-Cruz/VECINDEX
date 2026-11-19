package com.ialexanderc.vecindex.fragmentos.general;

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
import com.ialexanderc.vecindex.modelo.general.Comunidad;
import com.ialexanderc.vecindex.modelo.utilidades.ItemLista;
import com.ialexanderc.vecindex.modelo.utilidades.ItemsAdapter;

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
 * PENDIENTE: el PASO 2 (buscar de verdad contra el API) y el PASO 6 (el botón
 * de solicitud), que esperan a las rutas del compañero.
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

        // PASO 1 — El XML no trae app:layoutManager, así que se pone aquí.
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

        // PASO 3 — Al abrir todavía no hay nada, así que se muestra el aviso
        // de "no se encontraron comunidades" en lugar de una lista en blanco.
        mostrarResultados();
    }

    /** Se ejecuta al tocar "Buscar" o la lupa del teclado. */
    private void buscar() {
        String nombre = etBuscar.getText().toString().trim();
        if (nombre.isEmpty()) {
            Toast.makeText(requireContext(), R.string.buscar_comunidad_hint, Toast.LENGTH_SHORT).show();
            return;
        }

        // PASO 2 — PENDIENTE. Aquí irá:
        //   llamada = ApiVecindex.listarComunidades(nombre, callback);
        // y dentro del onExito se convierte cada ComunidadDto en una Comunidad,
        // exactamente como se hace abajo con los datos de prueba.
        comunidades.clear();
        comunidades.addAll(buscarDePrueba(nombre));
        adapter.notifyDataSetChanged();
        mostrarResultados();
    }

    /**
     * TEMPORAL — datos inventados mientras no existe listarComunidades().
     *
     * Sirven para comprobar hoy que la lista, el estado vacío y el detalle
     * funcionan. Filtra por el texto escrito, así también se puede probar el
     * caso de que no haya resultados: busca "El Rosario" y aparece una; busca
     * "zzz" y aparece el aviso de que no se encontró nada.
     *
     * BORRAR este método completo al conectar el PASO 2.
     */
    private List<Comunidad> buscarDePrueba(String texto) {
        List<Comunidad> todas = new ArrayList<>();
        todas.add(new Comunidad(1, "Unidad El Rosario",
                "Unidad habitacional con cuatro edificios y área verde",
                getString(R.string.integrante_formato, 12, 50),
                "Av. El Rosario 200", this::mostrarDetalle));
        todas.add(new Comunidad(2, "Conjunto Azcapotzalco",
                "Conjunto de tres torres cerca del metro",
                getString(R.string.integrante_formato, 48, 50),
                "Calle Hidalgo 15", this::mostrarDetalle));

        List<Comunidad> encontradas = new ArrayList<>();
        for (Comunidad comunidad : todas) {
            if (comunidad.getNombre().toLowerCase().contains(texto.toLowerCase())) {
                encontradas.add(comunidad);
            }
        }
        return encontradas;
    }

    /**
     * PASO 5 — Detalle de una comunidad.
     *
     * No es una pantalla nueva: es un diálogo de Material con los datos que
     * ya traía la tarjeta. Se abre porque cada Comunidad recibe este método
     * como su "alAbrir", igual que hace Evento.
     */
    private void mostrarDetalle(Comunidad comunidad) {
        // Si el diálogo se cerró mientras tanto, no hay dónde mostrar nada.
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
                    // PASO 6 (mañana): POST /api/comunidad/solicitud con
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