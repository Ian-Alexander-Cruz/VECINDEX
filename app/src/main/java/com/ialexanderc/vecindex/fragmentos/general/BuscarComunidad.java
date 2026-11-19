package com.ialexanderc.vecindex.fragmentos.general;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.modelo.general.Comunidad;
import com.ialexanderc.vecindex.modelo.utilidades.ItemLista;
import com.ialexanderc.vecindex.modelo.utilidades.ItemsAdapter;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;

/**
 * INSTRUCCIONES (miércoles 18) — BUSCAR COMUNIDAD
 * ==================================================================
 * Diálogo donde el habitante escribe el nombre de una comunidad, ve los
 * resultados y puede pedir unirse.
 *
 * EL XML YA TRAE (fragment_buscar_comunidad.xml):
 *   et_buscar_comunidad    -> campo de texto
 *   btn_buscar_confirmar   -> botón "Buscar"
 *   rv_comunidades         -> RecyclerView (SIN layoutManager en el XML)
 *   txt_sin_resultados     -> texto "No se encontraron comunidades"
 *   btn_cerrar_buscar      -> botón "Cerrar"
 *
 * CLASES QUE YA EXISTEN Y SE REUTILIZAN (no crear nuevas):
 *   Comunidad    -> implementa ItemLista y Parcelable. Su layout es
 *                   item_comunidad.xml (nombre, descripción, integrantes).
 *   ItemsAdapter -> adapter genérico. Con getItemViewType() elige el
 *                   layout de cada elemento, así sirve para comunidades
 *                   y después para peticiones, eventos y publicaciones.
 *   ItemLista    -> interfaz que pide layout() y enlazar(View).
 *
 * Lo que YA está resuelto en este archivo:
 *   - El RecyclerView, su LayoutManager y el adapter vacío.
 *   - El botón "Cerrar".
 *   - Cancelar la llamada en onDestroyView (regla del proyecto).
 *
 * Lo que falta: los PASOS 2, 3, 4 y 5.
 * ==================================================================
 */
public class BuscarComunidad extends DialogFragment {

    // Lista que ve el adapter. Se llena en onExito() del PASO 2.
    private final List<ItemLista> comunidades = new ArrayList<>();

    private RecyclerView lista;
    private ItemsAdapter adapter;
    private TextView sinResultados;

    // Llamada en curso, para cancelarla si el diálogo se cierra antes.
    private Call<?> llamada;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_buscar_comunidad, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        lista = view.findViewById(R.id.rv_comunidades);
        sinResultados = view.findViewById(R.id.txt_sin_resultados);

        /*
         * PASO 1 — Adapter y LayoutManager (YA RESUELTO).
         *
         * El XML no trae app:layoutManager, así que se pone en código.
         * El mismo ItemsAdapter recibirá Comunidad, Peticion, Evento, etc.
         */
        lista.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ItemsAdapter(comunidades);
        lista.setAdapter(adapter);

        // Cerrar: ya resuelto.
        view.findViewById(R.id.btn_cerrar_buscar).setOnClickListener(v -> dismiss());

        /*
         * PASO 2 — Buscar contra el API.
         *
         * El compañero va a agregar a ApiVecindex:
         *   Call<?> listarComunidades(String nombre, CallbackComunidades cb)
         * y el DTO anidado:
         *   class ComunidadDto { id_comunidad; nombre; descripcion;
         *                        ubicacion; integrantes; maximo_habitantes; }
         *
         * Aquí solo se llama y se llena la lista. Ejemplo de cómo debe
         * quedar (NO descomentar hasta que el método exista):
         *
         * view.findViewById(R.id.btn_buscar_confirmar).setOnClickListener(v -> {
         *     String nombre = ((EditText) view.findViewById(R.id.et_buscar_comunidad))
         *             .getText().toString().trim();
         *     if (nombre.isEmpty()) {
         *         Toast.makeText(requireContext(), R.string.buscar_comunidad_hint,
         *                 Toast.LENGTH_SHORT).show();
         *         return;
         *     }
         *     llamada = ApiVecindex.listarComunidades(nombre, new ApiVecindex.CallbackComunidades() {
         *         @Override public void onExito(List<ApiVecindex.ComunidadDto> datos) {
         *             comunidades.clear();
         *             for (ApiVecindex.ComunidadDto d : datos) {
         *                 String integrantes = getString(R.string.integrante_formato,
         *                         d.getIntegrantes(), d.getMaximoHabitantes());
         *                 comunidades.add(new Comunidad(d.getNombre(), d.getDescripcion(), integrantes));
         *             }
         *             adapter.notifyDataSetChanged();
         *             mostrarResultados();
         *         }
         *         @Override public void onError(String mensaje) {
         *             Toast.makeText(requireContext(), mensaje, Toast.LENGTH_LONG).show();
         *         }
         *     });
         * });
         *
         * TODO: implementar este listener cuando exista listarComunidades()
         * en ApiVecindex (archivo del compañero).
         */

        /*
         * PASO 3 — Estado vacío.
         *
         * Ya existe mostrarResultados(): si la lista quedó vacía muestra
         * txt_sin_resultados y esconde el RecyclerView; si hay datos hace
         * lo contrario. Solo hay que llamarlo después de adapter.notifyDataSetChanged().
         *
         * TODO: si quieres que el estado vacío aparezca desde el inicio,
         * llama a mostrarResultados() al final de onViewCreated().
         */

        /*
         * PASO 4 — Cancelar la llamada (YA RESUELTO en onDestroyView).
         *
         * Regla del proyecto: una vista ya no existe después de
         * onDestroyView. Por eso la llamada se cancela y se pone en null.
         */

        /*
         * PASO 5 — Ver detalle de una comunidad.
         *
         * Aquí NO se crea una pantalla nueva. Se usa MaterialAlertDialogBuilder
         * (librería Material ya incluida) con nombre, descripción, integrantes
         * y aforo. Para eso, cada Comunidad debe avisar cuál se tocó:
         *   - Opción simple: dentro del onExito del PASO 2, crea el adapter y
         *     asigna un listener al itemView (el adaptador actual no expone click).
         *   - Opción recomendada: agregar a Comunidad un Consumer<Comunidad>
         *     alAbrir y un setOnClickListener en enlazar(View), igual que
         *     Evento.java. Así el click vive en el modelo y el adapter no cambia.
         *
         * TODO: implementar el detalle cuando exista el endpoint.
         */

        /*
         * PASO 6 — Botón "Solicitud para unirse" (MAÑANA).
         *
         * El diálogo de detalle llevará un botón con el texto
         * @string/solicitud_para_unirse. Ese botón llama a:
         *   POST /api/comunidad/solicitud   (aún no existe)
         * Respuesta esperada: {"mensaje": "..."}
         * Errores: 409 si ya es integrante o ya hay solicitud pendiente.
         *
         * TODO: dejar el botón deshabilitado o comentado hasta que el
         * compañero entregue la ruta de solicitud.
         */
    }

    /**
     * PASO 3 — Muestra una cosa u otra según haya resultados.
     * Ya está resuelto: solo llámalo cuando la lista cambie.
     */
    private void mostrarResultados() {
        if (comunidades.isEmpty()) {
            lista.setVisibility(View.GONE);
            sinResultados.setVisibility(View.VISIBLE);
        } else {
            lista.setVisibility(View.VISIBLE);
            sinResultados.setVisibility(View.GONE);
        }
    }

    /**
     * PASO 4 — Regla del proyecto: nada de callbacks tardíos.
     * Si el diálogo se cierra, cancela la llamada y suelta las vistas.
     */
    @Override
    public void onDestroyView() {
        if (llamada != null) {
            llamada.cancel();
            llamada = null;
        }
        lista = null;
        adapter = null;
        sinResultados = null;
        super.onDestroyView();
    }
}
