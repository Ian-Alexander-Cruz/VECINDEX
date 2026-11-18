package com.ialexanderc.vecindex.activities;

import static com.ialexanderc.vecindex.modelo.utilidades.XMLUtilities.irAActivityDerecha;
import static com.ialexanderc.vecindex.modelo.utilidades.XMLUtilities.irAActivityIzquierda;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.navigation.NavigationView;
import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.fragmentos.general.Ayuda;
import com.ialexanderc.vecindex.fragmentos.general.Chat;
import com.ialexanderc.vecindex.fragmentos.general.Eventos;
import com.ialexanderc.vecindex.fragmentos.general.Mapa;
import com.ialexanderc.vecindex.fragmentos.habitante.InicioHab;
import com.ialexanderc.vecindex.fragmentos.habitante.InicioHabNC;
import com.ialexanderc.vecindex.fragmentos.habitante.NavegacionInferiorHabitanteConComunidad;
import com.ialexanderc.vecindex.fragmentos.habitante.NavegacionInferiorHabitanteSinComunidad;
import com.ialexanderc.vecindex.modelo.utilidades.PaginasAdapter;
import com.ialexanderc.vecindex.modelo.utilidades.Sesion;
import com.ialexanderc.vecindex.modelo.utilidades.Transiciones;
import com.ialexanderc.vecindex.viewmodels.HabitanteViewModel;

import java.util.Arrays;

public class HabitanteActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_habitante);
        HabitanteViewModel vm = new ViewModelProvider(this).get(HabitanteViewModel.class);
        ViewPager2 pager = findViewById(R.id.pager);
        pager.setUserInputEnabled(true);
        pager.setPageTransformer(Transiciones.ESCALA);
        pager.registerOnPageChangeCallback(
                new ViewPager2.OnPageChangeCallback() {
                    @Override
                    public void onPageSelected(int posicion) {
                        vm.setPagina(posicion);
                    }
                }
        );

        vm.getPagina().observe(this, posicion -> {
            if (posicion != null && pager.getCurrentItem() != posicion) {
                pager.setCurrentItem(posicion, true);
            }
        });

        // Actualizar las páginas y la barra según la comunidad
        final Boolean[] comunidadAplicada = {null};

        vm.getConComunidad().observe(this, con -> {
            if (con == null) return;
            if (!con.equals(comunidadAplicada[0])) {
                comunidadAplicada[0] = con;

                pager.setAdapter(new PaginasAdapter(
                        this,
                        con
                                ? Arrays.asList(
                                InicioHab::new,
                                Chat::new,
                                Mapa::new,
                                Eventos::new
                        )
                                : Arrays.asList(
                                InicioHabNC::new,
                                Ayuda::new
                        )
                ));
                vm.setPagina(0);
                pager.setCurrentItem(0, false);
            }

            Class<? extends Fragment> claseBarra = con
                    ? NavegacionInferiorHabitanteConComunidad.class
                    : NavegacionInferiorHabitanteSinComunidad.class;

            Fragment actual = getSupportFragmentManager()
                    .findFragmentById(R.id.navegacion_inferior);

            if (actual == null || actual.getClass() != claseBarra) {
                getSupportFragmentManager()
                        .beginTransaction()
                        .setReorderingAllowed(true)
                        .replace(
                                R.id.navegacion_inferior,
                                claseBarra,
                                null
                        )
                        .commit();
            }
        });

        // Menú lateral
        DrawerLayout drawer = findViewById(R.id.drawer);
        ((NavigationView) findViewById(R.id.navegacion_view)).setNavigationItemSelectedListener(item -> {
            drawer.closeDrawer(GravityCompat.START);
            int id = item.getItemId();

            if (id == R.id.nav_cerrar_sesion) {
                Sesion.cerrar();
                irAActivityIzquierda(this, Acceso.class, true);
            }
            else if (id == R.id.nav_perfil)
                irAActivityDerecha(this, PerfilActivity.class, false);
            else if (id == R.id.nav_configuracion)
                irAActivityDerecha(this, ConfiguracionActivity.class, false);
            return false;
        });
    }
}