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
import com.ialexanderc.vecindex.fragmentos.representante.InicioRep;
import com.ialexanderc.vecindex.fragmentos.representante.InicioRepNC;
import com.ialexanderc.vecindex.fragmentos.representante.NavegacionInferioRepresentanteSinComunidad;
import com.ialexanderc.vecindex.fragmentos.representante.NavegacionInferiorRepresentanteConComunidades;
import com.ialexanderc.vecindex.modelo.utilidades.PaginasAdapter;
import com.ialexanderc.vecindex.modelo.utilidades.Transiciones;
import com.ialexanderc.vecindex.viewmodels.RepresentanteViewModel;

import java.util.Arrays;

public class RepresentanteActivity extends AppCompatActivity {

    private NavigationView navegacion;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_representante);

        RepresentanteViewModel vm = new ViewModelProvider(this).get(RepresentanteViewModel.class);
        ViewPager2 pager = findViewById(R.id.pagerR);

        pager.setUserInputEnabled(true);
        pager.setPageTransformer(Transiciones.ESCALA);

        pager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int posicion) {
                vm.setPagina(posicion);
            }
        });

        vm.getPagina().observe(this, posicion -> {
            if (posicion != null && pager.getCurrentItem() != posicion) {
                pager.setCurrentItem(posicion, true);
            }
        });

        final Boolean[] comunidadAplicada = {null};

        vm.getConComunidad().observe(this, con -> {
            if (con == null) return;

            if (!con.equals(comunidadAplicada[0])) {
                comunidadAplicada[0] = con;

                pager.setAdapter(new PaginasAdapter(
                        this,
                        con
                                ? Arrays.asList(
                                InicioRep::new,
                                Chat::new,
                                Mapa::new,
                                Eventos::new

                        )
                                : Arrays.asList(
                                InicioRepNC::new,
                                Ayuda::new
                        )
                ));

                vm.setPagina(0);
                pager.setCurrentItem(0, false);

                Class<? extends Fragment> claseBarra = con
                        ? NavegacionInferiorRepresentanteConComunidades.class
                        : NavegacionInferioRepresentanteSinComunidad.class;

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
            }
        });

        // Menú Lateral
        DrawerLayout drawer = findViewById(R.id.drawerRep);
        navegacion = findViewById(R.id.navegacion_view);

        navegacion.setNavigationItemSelectedListener(item -> {
            drawer.closeDrawer(GravityCompat.START);
            int id = item.getItemId();

            if (id == R.id.nav_cerrar_sesion) {
                cerrarSesion();
                return true;
            } else if (id == R.id.nav_perfil) {
                irAActivityDerecha(this, PerfilActivity.class, false);
                return true;
            } else if (id == R.id.nav_configuracion) {
                irAActivityDerecha(this, ConfiguracionActivity.class, false);
                return true;
            }
            return false;
        });

        cargarComunidad(vm);
    }

    private void cerrarSesion() {

    }

    private void irAlAcceso() {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        irAActivityIzquierda(this, Acceso.class, true);
    }

    private void cargarComunidad(RepresentanteViewModel vm) {

    }

    @Override
    protected void onResume() {
        super.onResume();
        if (navegacion != null) {
            pintarEncabezado(navegacion);
        }
    }

    private void pintarEncabezado(NavigationView menu) {

    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

    }
}