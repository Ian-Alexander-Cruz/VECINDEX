package com.ialexanderc.vecindex.fragmentos.general;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.modelo.general.Evento;
import com.ialexanderc.vecindex.modelo.utilidades.ItemLista;
import com.ialexanderc.vecindex.modelo.utilidades.ItemsAdapter;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;

/**
 * Pestaña Eventos: la lista de eventos de la comunidad.
 *
 * <p>Esta pantalla tiene cuatro estados y solo se ve uno a la vez:
 * cargando, lista con tarjetas, vacío (todavía no hay eventos) y error
 * (con el botón Reintentar).</p>
 *
 * <h3>PASO 1 — Lo que tiene que existir del lado del servidor (tu compañero)</h3>
 *
 * <pre>
 * GET /api/evento  ->  200
 * [
 *   { "id_evento": 1, "id_tipo_evento": 3, "tipo": "Junta o asamblea vecinal",
 *     "titulo": "...", "descripcion": "...", "fecha_evento": "2026-12-01T18:00:00",
 *     "tiene_chat": true }
 * ]
 * </pre>
 *
 * Y en {@code ApiVecindex}, con el mismo estilo de {@code listarComunidades}:
 * <ul>
 *   <li>{@code interface CallbackEventos { void onExito(List<EventoDto> eventos); void onError(String mensaje); }}</li>
 *   <li>{@code static Call<?> listarEventos(CallbackEventos cb)}</li>
 *   <li>{@code class EventoDto} con {@code getIdEvento()}, {@code getTipo()}, {@code getTitulo()},
 *       {@code getDescripcion()}, {@code getFechaEvento()} y {@code isTieneChat()}.</li>
 * </ul>
 *
 * Mientras esa parte no exista, los PASOS 2 y 3 quedan como {@code TODO} y la
 * pestaña se queda en el estado vacío para que no se vea rota.
 */
public class Eventos extends Fragment {

    private RecyclerView lista;
    private ProgressBar progreso;
    private TextView vacio;
    private View error;
    private ItemsAdapter adaptador;

    /** Las tarjetas que pinta el RecyclerView. */
    private final List<ItemLista> eventos = new ArrayList<>();

    /**
     * La llamada en curso, para poder cancelarla si la pestaña se cierra.
     * Sin esto, una respuesta que llega tarde intenta pintar en vistas que ya no existen.
     */
    private Call<?> llamada;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_eventos, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        lista = view.findViewById(R.id.recycler_eventos);
        progreso = view.findViewById(R.id.progress_eventos);
        vacio = view.findViewById(R.id.txt_eventos_vacio);
        error = view.findViewById(R.id.layout_eventos_error);

        adaptador = new ItemsAdapter(eventos);
        lista.setAdapter(adaptador);

        view.findViewById(R.id.btn_reintentar).setOnClickListener(v -> cargarEventos());

        cargarEventos();
    }

    /**
     * Pide la lista al servidor y decide qué estado se muestra.
     *
     * <p>PASO 2 — Aquí va la llamada. Cuando {@code ApiVecindex.listarEventos}
     * exista (PASO 1), el cuerpo es este:</p>
     *
     * <pre>
     * llamada = ApiVecindex.listarEventos(new ApiVecindex.CallbackEventos() {
     *
     *     public void onExito(List&lt;ApiVecindex.EventoDto&gt; datos) {
     *         if (lista == null) return;              // la pestaña ya se cerró
     *         eventos.clear();
     *         for (ApiVecindex.EventoDto dto : datos) {
     *             eventos.add(convertir(dto));
     *         }
     *         adaptador.notifyDataSetChanged();
     *         mostrarLista(datos.isEmpty());
     *     }
     *
     *     public void onError(String mensaje) {
     *         if (lista == null) return;
     *         mostrarError();
     *         // Igual que en BuscarComunidad: si Sesion.haySesion() es false,
     *         // mandar a Acceso con irAActivityIzquierda.
     *     }
     * });
     * </pre>
     */
    private void cargarEventos() {
        mostrarCargando();

        // TODO (PASO 2): sustituir esta línea por la llamada del comentario de arriba.
        mostrarLista(true);
    }

    /*
     * PASO 3 — Falta el método que convierte lo que manda el servidor en una
     * tarjeta de la lista. Se escribe cuando exista EventoDto (PASO 1):
     *
     *   private Evento convertir(ApiVecindex.EventoDto dto) {
     *       return new Evento(dto.getTitulo(), dto.getTipo(), dto.getDescripcion(),
     *               fechaLegible(dto.getFechaEvento()), dto.isTieneChat(), this::abrirDetalle);
     *   }
     *
     * "alAbrir" es lo que hace que al tocar la tarjeta se abra el detalle,
     * igual que en Comunidad.
     *
     * fechaLegible recibe el ISO yyyy-MM-dd'T'HH:mm:ss y lo devuelve como se ve
     * en la tarjeta (por ejemplo 01/12/2026 18:00). Si la fecha viene nula o
     * mal formada, devuelve "" en vez de reventar.
     */

    /** Abre el detalle del evento en una hoja inferior. */
    private void abrirDetalle(Evento evento) {
        ListaEventos.newInstance(evento).show(getParentFragmentManager(), "detalle_evento");
    }

    /** Estado 1: girando, sin nada más a la vista. */
    private void mostrarCargando() {
        if (lista == null) {
            return;
        }
        lista.setVisibility(View.GONE);
        vacio.setVisibility(View.GONE);
        error.setVisibility(View.GONE);
        progreso.setVisibility(View.VISIBLE);
    }

    /** Estado 2 y 3: la lista, o el aviso de que todavía no hay eventos. */
    private void mostrarLista(boolean sinEventos) {
        if (lista == null) {
            return;
        }
        progreso.setVisibility(View.GONE);
        error.setVisibility(View.GONE);
        lista.setVisibility(sinEventos ? View.GONE : View.VISIBLE);
        vacio.setVisibility(sinEventos ? View.VISIBLE : View.GONE);
    }

    /** Estado 4: no se pudo cargar; queda el botón Reintentar. */
    private void mostrarError() {
        if (lista == null) {
            return;
        }
        progreso.setVisibility(View.GONE);
        lista.setVisibility(View.GONE);
        vacio.setVisibility(View.GONE);
        error.setVisibility(View.VISIBLE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();

        // Una respuesta que llega después de esto no debe tocar vistas muertas.
        if (llamada != null) {
            llamada.cancel();
            llamada = null;
        }

        lista.setAdapter(null);
        lista = null;
        progreso = null;
        vacio = null;
        error = null;
        adaptador = null;
    }
}
