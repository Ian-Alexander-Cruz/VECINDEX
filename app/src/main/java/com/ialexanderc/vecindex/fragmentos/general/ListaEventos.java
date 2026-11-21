package com.ialexanderc.vecindex.fragmentos.general;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.modelo.general.Evento;

/**
 * Detalle de un evento: la hoja que se abre al tocar una tarjeta de la
 * pestaña Eventos.
 *
 * <p>No es una pantalla nueva: es el mismo {@code Evento} que ya trajo la
 * lista, mostrado completo. Por eso no se vuelve a pedir nada al servidor.</p>
 *
 * <p>Antes esta clase era un duplicado vacío de {@code Eventos}; ahora es el
 * detalle y usa {@code fragment_detalle_evento.xml}, que hasta hoy no inflaba
 * ninguna clase.</p>
 *
 * <h3>PASO 1 — De dónde sale el evento</h3>
 *
 * <p>{@link #newInstance(Evento)} guarda los textos en un {@code Bundle}:
 * un {@code Evento} no se puede pasar tal cual porque lleva un
 * {@code Consumer} (una función no viaja entre pantallas). Se copian solo
 * los datos que el detalle pinta.</p>
 *
 * <h3>PASO 2 — El chat del evento</h3>
 *
 * <p>La tabla {@code echat} todavía no tiene ruta ni pantalla, así que el
 * botón "Ir al chat" se ve apagado (ver {@code TODO} en {@link #onViewCreated}).
 * El día que exista, basta con quitar las dos líneas marcadas y abrir la
 * pantalla del chat con {@code idEvento}.</p>
 */
public class ListaEventos extends BottomSheetDialogFragment {

    private static final String ARG_TIPO = "tipo";
    private static final String ARG_TITULO = "titulo";
    private static final String ARG_FECHA = "fecha";
    private static final String ARG_DESCRIPCION = "descripcion";
    private static final String ARG_TIENE_CHAT = "tiene_chat";

    public ListaEventos() {
        super(R.layout.fragment_detalle_evento);
    }

    /**
     * Crea el detalle de un evento.
     *
     * <p>Se llama desde {@code Eventos} al tocar una tarjeta:
     * {@code ListaEventos.newInstance(evento).show(getParentFragmentManager(), "detalle_evento");}</p>
     */
    public static ListaEventos newInstance(Evento evento) {
        ListaEventos hoja = new ListaEventos();
        Bundle args = new Bundle();
        args.putString(ARG_TIPO, evento.getTipo());
        args.putString(ARG_TITULO, evento.getTitulo());
        args.putString(ARG_FECHA, evento.getFecha());
        args.putString(ARG_DESCRIPCION, evento.getDescripcion());
        args.putBoolean(ARG_TIENE_CHAT, evento.isTieneChat());
        hoja.setArguments(args);
        return hoja;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Bundle args = getArguments();
        if (args == null) {
            // No debería pasar: el detalle siempre se crea con newInstance.
            dismiss();
            return;
        }

        ((TextView) view.findViewById(R.id.txt_det_tipo))
                .setText(texto(args.getString(ARG_TIPO)));
        ((TextView) view.findViewById(R.id.txt_det_titulo))
                .setText(texto(args.getString(ARG_TITULO)));
        ((TextView) view.findViewById(R.id.txt_det_fecha))
                .setText(texto(args.getString(ARG_FECHA)));
        ((TextView) view.findViewById(R.id.txt_det_desc))
                .setText(texto(args.getString(ARG_DESCRIPCION)));

        View btnChat = view.findViewById(R.id.btn_ir_chat);
        // Un evento sin chat no muestra el botón: no tendría a dónde llevar.
        btnChat.setVisibility(args.getBoolean(ARG_TIENE_CHAT) ? View.VISIBLE : View.GONE);

        // TODO (PASO 2): el chat del evento (tabla echat) todavía no existe
        // del lado del servidor ni en la app. Mientras tanto el botón se ve,
        // pero apagado, para no prometer algo que no hace nada.
        // Cuando exista, borrar esta línea y poner aquí el click que abre el chat.
        btnChat.setEnabled(false);

        view.findViewById(R.id.btn_cerrar_detalle).setOnClickListener(v -> dismiss());
    }

    /** Un texto nunca debe quedar en "null" en pantalla. */
    private String texto(String valor) {
        return valor != null ? valor : "";
    }
}
