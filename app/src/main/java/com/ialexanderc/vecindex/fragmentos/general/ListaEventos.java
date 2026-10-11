package com.ialexanderc.vecindex.fragmentos.general;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.modelo.general.Evento;
import com.ialexanderc.vecindex.modelo.utilidades.ItemsAdapter;

import java.util.Arrays;

public class ListaEventos extends Fragment {

    public ListaEventos() { super(R.layout.fragment_eventos); }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ((RecyclerView) view.findViewById(R.id.recycler_eventos)).setAdapter(new ItemsAdapter(Arrays.asList(
                evento("Junta vecinal", "JUNTA",
                        "Revisaremos el avance de las peticiones y las prioridades del mes.",
                        "Sáb 17 oct · 10:00", true),
                evento("Jornada de limpieza", "FAENA",
                        "Limpieza del parque y los andadores. Lleven guantes y bolsas.",
                        "Dom 18 oct · 09:00", true),
                evento("Plática de protección civil", "PLÁTICA",
                        "Recomendaciones para casos de sismo y simulacro con los vecinos.",
                        "Mié 21 oct · 17:00", false),
                evento("Posada de la comunidad", "CONVIVENCIA",
                        "Cena y convivencia entre vecinos en el salón de usos múltiples.",
                        "Sáb 12 dic · 18:00", false))));
    }

    private Evento evento(String titulo, String tipo, String descripcion, String fecha, boolean tieneChat) {
        return new Evento(titulo, tipo, descripcion, fecha, tieneChat, this::mostrarDetalle);
    }

    private void mostrarDetalle(Evento e) {
        BottomSheetDialog hoja = new BottomSheetDialog(requireContext());
        hoja.setContentView(R.layout.fragment_detalle_evento);

        ((TextView) hoja.findViewById(R.id.txt_det_tipo)).setText(e.getTipo());
        ((TextView) hoja.findViewById(R.id.txt_det_titulo)).setText(e.getTitulo());
        ((TextView) hoja.findViewById(R.id.txt_det_fecha)).setText(e.getFecha());
        ((TextView) hoja.findViewById(R.id.txt_det_desc)).setText(e.getDescripcion());

        View boton = hoja.findViewById(R.id.btn_ir_chat);
        boton.setVisibility(e.isTieneChat() ? View.VISIBLE : View.GONE);
        boton.setOnClickListener(v -> {
            hoja.dismiss();
            abrirChat(e);
        });
        hoja.show();
    }

    private void abrirChat(Evento e) {
        Bundle datos = new Bundle();
        datos.putString("titulo", e.getTitulo());
        datos.putString("detalle", "Chat del evento · " + e.getFecha());
        Chat chat = new Chat();
        chat.setArguments(datos);

        getParentFragmentManager().beginTransaction()
                .setReorderingAllowed(true)
                .setCustomAnimations(R.anim.deslizar_derecha_entrada, R.anim.deslizar_izquierda_salida,
                        R.anim.deslizar_izquierda_entrada, R.anim.deslizar_derecha_salida)
                .replace(R.id.contenedor_eventos, chat)
                .addToBackStack(null)
                .commit();
    }
}