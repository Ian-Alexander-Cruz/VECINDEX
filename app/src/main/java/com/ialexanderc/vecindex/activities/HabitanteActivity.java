package com.ialexanderc.vecindex.activities;

import static com.ialexanderc.vecindex.modelo.utilidades.XMLUtilities.irAActivityIzquierda;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.widget.ViewPager2;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.databinding.ActivityHabitanteBinding;
import com.ialexanderc.vecindex.databinding.FragmentNavHeaderLateralBinding;
import com.ialexanderc.vecindex.fragmentos.general.Ayuda;
import com.ialexanderc.vecindex.fragmentos.general.Chat;
import com.ialexanderc.vecindex.fragmentos.general.Eventos;
import com.ialexanderc.vecindex.fragmentos.general.Mapa;
import com.ialexanderc.vecindex.fragmentos.habitante.InicioHab;
import com.ialexanderc.vecindex.fragmentos.habitante.InicioHabNC;
import com.ialexanderc.vecindex.fragmentos.habitante.NavegacionInferiorHabitanteConComunidad;
import com.ialexanderc.vecindex.fragmentos.habitante.NavegacionInferiorHabitanteSinComunidad;
import com.ialexanderc.vecindex.modelo.habitante.Habitante;
import com.ialexanderc.vecindex.modelo.utilidades.PaginasAdapter;
import com.ialexanderc.vecindex.modelo.utilidades.Sesion;
import com.ialexanderc.vecindex.modelo.utilidades.Transiciones;
import com.ialexanderc.vecindex.viewmodels.HabitanteViewModel;

import java.util.Arrays;

public class HabitanteActivity extends AppCompatActivity {

    private static final int INDICE_MAPA = 2; // Inicio(0), Chat(1), Mapa(2), Eventos(3)

    private ActivityHabitanteBinding binding;
    private HabitanteViewModel vm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHabitanteBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        vm = new ViewModelProvider(this).get(HabitanteViewModel.class);
        if(vm.getHabitante().getValue() == null){
            vm.setHabitante(getIntent().getParcelableExtra("HABITANTE"));
        }
        binding.pager.setUserInputEnabled(true);   // el swipe cambia de página salvo en el mapa
        binding.pager.setPageTransformer(Transiciones.ESCALA);
        binding.pager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                vm.setPagina(position);
                // en el mapa el swipe se bloquea para que el mapa reciba los gestos, se sale con la barra inferior
                binding.pager.setUserInputEnabled(position != INDICE_MAPA);
            }
        });

        vm.getPagina().observe(this, p -> {
            if(p !=  null && binding.pager.getCurrentItem() != p){
                binding.pager.setCurrentItem(p, true);
            }
        });

        final Boolean[] comunidadAplicada = {null};

        OnBackPressedCallback volverALista = new OnBackPressedCallback(false) {
            @Override
            public void handleOnBackPressed() {
                if(binding.drawer.isDrawerOpen(GravityCompat.START)){
                    binding.drawer.closeDrawer(GravityCompat.START);
                    return;
                }
                vm.setMembresia(null);
                vm.setConComunidad(false);
            }
        };
        getOnBackPressedDispatcher().addCallback(this, volverALista);


        vm.getConComunidad().observe(this, c -> {

            if(c == null) return;
            volverALista.setEnabled(c);
            if (!c.equals(comunidadAplicada[0])) {
                comunidadAplicada[0] = c;

                binding.pager.setAdapter(new PaginasAdapter(this,
                        c
                            ?Arrays.asList(
                                    InicioHab::new,
                                    Chat::new,
                                    Mapa::new,
                                    Eventos::new
                            )
                                :Arrays.asList(
                                        InicioHabNC::new,
                                        Ayuda::new
                        )
                ));
                vm.setPagina(0);
                binding.pager.setCurrentItem(0, false);
            }

            Class<? extends Fragment> claseBarra = c ? NavegacionInferiorHabitanteConComunidad.class : NavegacionInferiorHabitanteSinComunidad.class;
            Fragment actual = getSupportFragmentManager().findFragmentById(R.id.navegacion_inferior);
            if(actual == null || actual.getClass() != claseBarra){
                getSupportFragmentManager().beginTransaction().setReorderingAllowed(true).replace(
                        R.id.navegacion_inferior,
                        claseBarra,
                        null
                ).commit();
            }
        });

        FragmentNavHeaderLateralBinding cabecera = FragmentNavHeaderLateralBinding.bind(binding.navegacionView.getHeaderView(0));

        vm.getHabitante().observe(this, h -> {
            if(h == null) return;
            cabecera.txtNombre.setText(h.getNombre());
            cabecera.txtCorreo.setText(h.getCorreo());
        });

        binding.navegacionView.setNavigationItemSelectedListener(item -> {
            binding.drawer.closeDrawer(GravityCompat.START);
            int id = item.getItemId();

            if(id == R.id.nav_cerrar_sesion){
                irAActivityIzquierda(this, Acceso.class, true);
                Sesion.cerrar(this);
            } else if (id == R.id.nav_configuracion) {
                irAActivityIzquierda(this, ConfiguracionActivity.class, false);
            }else if (id == R.id.nav_perfil){
                Habitante habitante = vm.getHabitante().getValue();
                if(habitante == null) return false;
                Intent intent = new Intent(this, PerfilActivity.class);
                intent.putExtra("USUARIO", habitante);
                startActivity(intent);
                overridePendingTransition(R.anim.deslizar_derecha_entrada, R.anim.deslizar_izquierda_salida);
            }
            return false;
        });

    }

    @Override
    protected void onResume() {
        super.onResume();
        Context contexto = getApplicationContext();
        new Thread(() -> {
            Habitante local = Habitante.obtenerLocal(contexto);
            runOnUiThread(() -> {
                if(local != null && !isFinishing() && !isDestroyed()) vm.setHabitante(local);
            });
        }).start();
    }
}