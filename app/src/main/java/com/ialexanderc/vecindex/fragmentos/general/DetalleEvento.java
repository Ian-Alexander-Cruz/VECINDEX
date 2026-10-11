package com.ialexanderc.vecindex.fragmentos.general;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.modelo.general.Evento;

public class DetalleEvento extends BottomSheetDialogFragment {

    public DetalleEvento() { super(R.layout.fragment_detalle_evento); }

    public static DetalleEvento nuevo(Evento e) {
        Bundle datos = new Bundle();
        datos.putString("titulo", e.getTitulo());
        datos.putString("tipo", e.getTipo());
        datos.putString("descripcion", e.getDescripcion());
        datos.putString("fecha", e.getFecha());
        datos.putBoolean("tieneChat", e.isTieneChat());
        DetalleEvento sheet = new DetalleEvento();
        sheet.setArguments(datos);
        return sheet;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Bundle datos = requireArguments();

        ((TextView) view.findViewById(R.id.txt_det_tipo)).setText(datos.getString("tipo"));
        ((TextView) view.findViewById(R.id.txt_det_titulo)).setText(datos.getString("titulo"));
        ((TextView) view.findViewById(R.id.txt_det_fecha)).setText(datos.getString("fecha"));
        ((TextView) view.findViewById(R.id.txt_det_desc)).setText(datos.getString("descripcion"));

        View boton = view.findViewById(R.id.btn_ir_chat);
        boton.setVisibility(datos.getBoolean("tieneChat") ? View.VISIBLE : View.GONE);
        boton.setOnClickListener(v -> abrirChat(datos));
    }

    private void abrirChat(Bundle datos) {
        Bundle chatDatos = new Bundle();
        chatDatos.putString("titulo", datos.getString("titulo"));
        chatDatos.putString("detalle", "Chat del evento · " + datos.getString("fecha"));
        Chat chat = new Chat();
        chat.setArguments(chatDatos);

        getParentFragmentManager().beginTransaction()
                .setReorderingAllowed(true)
                .setCustomAnimations(R.anim.deslizar_derecha_entrada, R.anim.deslizar_izquierda_salida,
                        R.anim.deslizar_izquierda_entrada, R.anim.deslizar_derecha_salida)
                .replace(R.id.contenedor_eventos, chat)
                .addToBackStack(null)
                .commit();
        dismiss();
    }
}