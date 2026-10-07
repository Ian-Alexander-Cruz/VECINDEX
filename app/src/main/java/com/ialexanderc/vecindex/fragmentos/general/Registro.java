package com.ialexanderc.vecindex.fragmentos.general;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.ialexanderc.vecindex.R;

import java.util.HashSet;
import java.util.Set;

public class Registro extends Fragment {

    private static final String ARG_TIPO_USUARIO = "tipo_usuario";
    private static final String REGEX_NOMBRE = "^(?=.{1,30}$)[a-zA-ZáéíóúÁÉÍÓÚñÑüÜ]+(\\s[a-zA-ZáéíóúÁÉÍÓÚñÑüÜ]+)*$";
    private static final String REGEX_EMAIL = "^[a-zA-Z0-9]{1,60}@[a-zA-Z0-9-]+(\\.[a-zA-Z0-9-]+)*\\.[a-zA-Z]{2,}$";
    private static final String REGEX_CONTRA = "^(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9\\s])\\S{6,}$";
    private static final int COLOR_BOTON = Color.parseColor("#201C4E");

    private String tipoUsuario;
    private MaterialButton btnRegistro;
    private final Set<EditText> tocados = new HashSet<>();

    public Registro() {
    }

    public static Registro newInstance(String tipoUsuario) {
        Registro fragment = new Registro();
        Bundle args = new Bundle();
        args.putString(ARG_TIPO_USUARIO, tipoUsuario);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            tipoUsuario = getArguments().getString(ARG_TIPO_USUARIO);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_registro, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

    }

}
