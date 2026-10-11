package com.ialexanderc.vecindex.fragmentos.general;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.modelo.general.ChatResumen;
import com.ialexanderc.vecindex.modelo.utilidades.ItemsAdapter;

import java.util.Arrays;

public class Chat extends Fragment {

    public Chat() { super(R.layout.fragment_chats); }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ((RecyclerView) view.findViewById(R.id.recycler_chats)).setAdapter(new ItemsAdapter(Arrays.asList(
                chat("Chat de la comunidad", "GENERAL", "128 integrantes",
                        "Representante: Recuerden la junta de este sábado", "12:40"),
                chat("Junta vecinal", "EVENTO", "Evento · sáb 10:00", "Marta: ¿Llevamos sillas?", "Ayer"),
                chat("Jornada de limpieza", "EVENTO", "Evento · dom 09:00", "Carlos: Yo llevo bolsas", "Lun"))));
    }

    private ChatResumen chat(String titulo, String tipo, String detalle, String ultimo, String hora) {
        return new ChatResumen(titulo, tipo, ultimo, hora, () -> abrir(titulo, detalle));
    }

    private void abrir(String titulo, String detalle) {
        Bundle datos = new Bundle();
        datos.putString("titulo", titulo);
        datos.putString("detalle", detalle);
        Conversacion conversacion = new Conversacion();
        conversacion.setArguments(datos);

        getParentFragmentManager().beginTransaction()
                .setReorderingAllowed(true)
                .setCustomAnimations(R.anim.deslizar_derecha_entrada, R.anim.deslizar_izquierda_salida,
                        R.anim.deslizar_izquierda_entrada, R.anim.deslizar_derecha_salida)
                .replace(R.id.contenedor_chat, conversacion)
                .addToBackStack(null)
                .commit();
    }
}