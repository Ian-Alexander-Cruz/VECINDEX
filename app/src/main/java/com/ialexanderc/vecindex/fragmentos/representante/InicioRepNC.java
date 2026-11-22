package com.ialexanderc.vecindex.fragmentos.representante;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.ialexanderc.vecindex.R;

/**
 * Pantalla que ve el representante cuando todavía no tiene comunidad.
 *
 * <p>La comunidad no se crea desde la app: se crea en la web y un
 * administrador la aprueba. Cuando eso ocurre, {@link
 * com.ialexanderc.vecindex.activities.RepresentanteActivity} vuelve a consultar
 * el perfil al abrirse y cambia a las pantallas con comunidad.</p>
 */
public class InicioRepNC extends Fragment {

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_inicio_rep_n_c, container, false);
    }
}
