package com.ialexanderc.vecindex.fragmentos.representante;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SwitchCompat;
import androidx.fragment.app.DialogFragment;

import com.google.android.material.button.MaterialButton;
import com.ialexanderc.vecindex.R;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;

/**
 * Diálogo para crear un evento. Solo lo abre el representante, desde el
 * botón "+" de su barra inferior ({@code OpcionesDeSubida}).
 *
 * <p>El layout ({@code fragment_crear_evento.xml}) ya está completo: título,
 * tipo, descripción, fecha, switch de chat y botón Crear.</p>
 *
 * <h3>PASO 1 — Lo que tiene que existir del lado del servidor (tu compañero)</h3>
 *
 * <pre>
 * GET  /api/evento/tipos  -> 200 [ { "id_tipo_evento": 1, "nombre": "Evento de caridad" }, ... ]
 * POST /api/evento        -> 201 { "id_evento": 12, "titulo": "...", ... }   (el evento creado)
 *                           400/404/409 -> { "error": "..." }
 * </pre>
 *
 * <p>Reglas del servidor ({@code InIA/validaciones.md}): título obligatorio de
 * hasta <b>150</b> caracteres, {@code idTipoEvento} obligatorio, fecha válida y
 * descripción opcional de hasta <b>1000</b>.</p>
 *
 * <p>Dos cosas que hace el servidor y conviene saber: el evento se guarda en la
 * comunidad del representante, así que esa comunidad tiene que estar aprobada
 * (si no, responde 404 o 409); y {@code tiene_chat} todavía no se guarda en el
 * {@code POST}, por eso el switch de chat aún no tiene efecto.</p>
 *
 * <p>Y en {@code ApiVecindex}, copiando el patrón de {@code listarComunidades}:</p>
 * <ul>
 *   <li>{@code interface CallbackTiposEvento { void onExito(List<TipoEventoDto> tipos); void onError(String mensaje); }}</li>
 *   <li>{@code static Call<?> obtenerTiposEvento(CallbackTiposEvento cb)}</li>
 *   <li>{@code static Call<RespuestaMensaje> crearEvento(int idTipoEvento, String titulo,
 *       String descripcion, String fechaEvento, boolean tieneChat, CallbackSimple cb)}</li>
 *   <li>{@code class TipoEventoDto} con {@code getIdTipoEvento()} e {@code getNombre()}.</li>
 * </ul>
 *
 * <h3>PASO 4 — La fecha (ya resuelto)</h3>
 *
 * <p>No se escribe a mano: al tocar el campo se abre el calendario y luego el
 * reloj. Se guarda en {@link #fechaIso} como {@code yyyy-MM-dd'T'HH:mm:ss},
 * que es el formato que espera el API.</p>
 */
public class CrearEvento extends DialogFragment {

    /** Tope del título, igual que {@code InIA/validaciones.md}. */
    private static final int TITULO_MAX = 150;

    /** Tope de la descripción (opcional). */
    private static final int DESCRIPCION_MAX = 1000;

    private EditText campoTitulo;
    private EditText campoDescripcion;
    private EditText campoFecha;
    private Spinner campoTipo;
    private SwitchCompat switchChat;
    private MaterialButton botonCrear;

    /** La fecha que se manda al servidor, en ISO. Nula mientras no se elija. */
    private String fechaIso;

    /**
     * El id real de cada renglón del spinner, en el mismo orden.
     * El spinner muestra nombres, pero la base guarda {@code id_tipo_evento}.
     */
    private final List<Integer> idsTipo = new ArrayList<>();

    private Call<?> llamada;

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

        campoTitulo = view.findViewById(R.id.et_titulo_evento);
        campoDescripcion = view.findViewById(R.id.et_descripcion_evento);
        campoFecha = view.findViewById(R.id.et_fecha_evento);
        campoTipo = view.findViewById(R.id.spinner_tipo_evento);
        switchChat = view.findViewById(R.id.switch_tiene_chat);
        botonCrear = view.findViewById(R.id.btn_crear_evento);

        view.findViewById(R.id.btn_cerrar_dialog).setOnClickListener(v -> dismiss());

        // El campo de fecha no se escribe: se toca y se elige (PASO 4).
        campoFecha.setOnClickListener(v -> elegirFecha());

        botonCrear.setOnClickListener(v -> crearEvento());

        // PASO 2: llenar el spinner con los tipos reales del servidor.
        cargarTipos();
    }

    /**
     * PASO 2 — El spinner tiene que mandar el <b>id</b> del tipo, no su nombre.
     *
     * <p>Hoy el layout trae {@code android:entries="@array/tipos_evento"}, que
     * son 16 nombres escritos a mano: sirven para ver el diseño, pero el
     * servidor espera {@code id_tipo_evento}. Cuando exista
     * {@code ApiVecindex.obtenerTiposEvento} (PASO 1):</p>
     *
     * <pre>
     * llamada = ApiVecindex.obtenerTiposEvento(new ApiVecindex.CallbackTiposEvento() {
     *
     *     public void onExito(List&lt;ApiVecindex.TipoEventoDto&gt; tipos) {
     *         if (campoTipo == null) return;
     *         idsTipo.clear();
     *         List&lt;String&gt; nombres = new ArrayList&lt;&gt;();
     *         for (ApiVecindex.TipoEventoDto dto : tipos) {
     *             idsTipo.add(dto.getIdTipoEvento());
     *             nombres.add(dto.getNombre());
     *         }
     *         ArrayAdapter&lt;String&gt; adaptador = new ArrayAdapter&lt;&gt;(requireContext(),
     *                 android.R.layout.simple_spinner_item, nombres);
     *         adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
     *         campoTipo.setAdapter(adaptador);
     *     }
     *
     *     public void onError(String mensaje) {
     *         // Sin tipos no se puede crear: se avisa y se deja el botón apagado.
     *     }
     * });
     * </pre>
     *
     * <p>Mientras tanto, {@code idsTipo} queda vacío y el botón Crear no debe
     * usarse: por eso el PASO 3 revisa que haya un id válido.</p>
     */
    private void cargarTipos() {
        // TODO (PASO 2): sustituir este comentario por la llamada de arriba.
    }

    /** PASO 4 — Calendario y reloj; al final se guarda la fecha en ISO. */
    private void elegirFecha() {
        Calendar hoy = Calendar.getInstance();
        DatePickerDialog calendario = new DatePickerDialog(requireContext(),
                (v, anio, mes, dia) -> elegirHora(anio, mes, dia),
                hoy.get(Calendar.YEAR), hoy.get(Calendar.MONTH), hoy.get(Calendar.DAY_OF_MONTH));
        // Un evento en el pasado no tiene sentido.
        calendario.getDatePicker().setMinDate(System.currentTimeMillis());
        calendario.show();
    }

    private void elegirHora(int anio, int mes, int dia) {
        Calendar ahora = Calendar.getInstance();
        TimePickerDialog reloj = new TimePickerDialog(requireContext(),
                (v, hora, minuto) -> ponerFecha(anio, mes, dia, hora, minuto),
                ahora.get(Calendar.HOUR_OF_DAY), ahora.get(Calendar.MINUTE), true);
        reloj.show();
    }

    private void ponerFecha(int anio, int mes, int dia, int hora, int minuto) {
        Calendar elegido = Calendar.getInstance();
        elegido.set(anio, mes, dia, hora, minuto, 0);
        elegido.set(Calendar.MILLISECOND, 0);

        fechaIso = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
                .format(elegido.getTime());

        campoFecha.setText(new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                .format(elegido.getTime()));
        campoFecha.setError(null);
    }

    /**
     * PASO 3 — Leer los campos y validarlos antes de mandar nada.
     *
     * <p>Las reglas son las de {@code InIA/validaciones.md} y los textos ya
     * están en los dos idiomas:</p>
     *
     * <pre>
     * String titulo = campoTitulo.getText().toString().trim();
     * String descripcion = campoDescripcion.getText().toString().trim();
     *
     * if (titulo.isEmpty() || titulo.length() &gt; TITULO_MAX)
     *     -&gt; campoTitulo.setError(getString(R.string.error_evento_titulo, TITULO_MAX));
     *
     * int posicion = campoTipo.getSelectedItemPosition();
     * if (posicion &lt; 0 || posicion &gt;= idsTipo.size())
     *     -&gt; Toast con R.string.error_evento_tipo;
     *
     * if (fechaIso == null)
     *     -&gt; campoFecha.setError(getString(R.string.error_evento_fecha));
     *
     * if (descripcion.length() &gt; DESCRIPCION_MAX)
     *     -&gt; campoDescripcion.setError(getString(R.string.error_evento_descripcion, DESCRIPCION_MAX));
     * </pre>
     *
     * <p>Ojo: el layout ya limita el título a 150 y la descripción a 1000 con
     * {@code android:maxLength}, así que esos dos casos casi no pueden pasar;
     * se revisan igual porque el texto puede llegar por otras vías.</p>
     *
     * <p>PASO 5 — Si todo pasa, mandar el evento:</p>
     *
     * <pre>
     * botonCrear.setEnabled(false);   // doble toque = dos eventos
     * llamada = ApiVecindex.crearEvento(idsTipo.get(posicion), titulo, descripcion,
     *         fechaIso, switchChat.isChecked(), new ApiVecindex.CallbackSimple() {
     *
     *     public void onExito(String mensaje) {
     *         if (campoFecha == null) return;
     *         Toast.makeText(requireContext(), R.string.aviso_evento_creado, Toast.LENGTH_SHORT).show();
     *         dismiss();          // la lista se refresca al volver a la pestaña
     *     }
     *
     *     public void onError(String mensaje) {
     *         if (campoFecha == null) return;
     *         botonCrear.setEnabled(true);
     *         Toast.makeText(requireContext(), mensaje, Toast.LENGTH_LONG).show();
     *     }
     * });
     * </pre>
     *
     * <p>El mensaje de error se muestra tal cual porque el servidor ya lo
     * manda en español y fijo (§2.1 de {@code AGENTS.md}).</p>
     */
    private void crearEvento() {
        // TODO (PASOS 3 y 5): validar, armar EventoRequest y llamar a crearEvento.
        // Mientras falten los PASOS 3 y 5 este botón no hace nada a propósito:
        // es preferible a mostrar un mensaje que no corresponde a ningún error real.
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();

        // Una respuesta tardía no debe tocar vistas muertas.
        if (llamada != null) {
            llamada.cancel();
            llamada = null;
        }

        campoTitulo = null;
        campoDescripcion = null;
        campoFecha = null;
        campoTipo = null;
        switchChat = null;
        botonCrear = null;
    }
}
