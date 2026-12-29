package com.ialexanderc.vecindex.activities;

import static com.ialexanderc.vecindex.modelo.utilidades.XMLUtilities.irAActivityDerecha;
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
import com.ialexanderc.vecindex.databinding.ActivityRepresentanteBinding;
import com.ialexanderc.vecindex.databinding.FragmentNavHeaderLateralBinding;
import com.ialexanderc.vecindex.fragmentos.general.Ayuda;
import com.ialexanderc.vecindex.fragmentos.general.Eventos;
import com.ialexanderc.vecindex.fragmentos.representante.HabitantesRep;
import com.ialexanderc.vecindex.fragmentos.representante.InicioRep;
import com.ialexanderc.vecindex.fragmentos.representante.MapaRep;
import com.ialexanderc.vecindex.fragmentos.representante.InicioRepNC;
import com.ialexanderc.vecindex.fragmentos.representante.NavegacionInferioRepresentanteSinComunidad;
import com.ialexanderc.vecindex.fragmentos.representante.NavegacionInferiorRepresentanteConComunidades;
import com.ialexanderc.vecindex.modelo.representante.Representante;
import com.ialexanderc.vecindex.modelo.utilidades.PaginasAdapter;
import com.ialexanderc.vecindex.modelo.utilidades.Sesion;
import com.ialexanderc.vecindex.modelo.utilidades.Transiciones;
import com.ialexanderc.vecindex.viewmodels.RepresentanteViewModel;

import java.util.Arrays;

public class RepresentanteActivity extends AppCompatActivity {

    private ActivityRepresentanteBinding binding;
    private RepresentanteViewModel vm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRepresentanteBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        vm = new ViewModelProvider(this).get(RepresentanteViewModel.class);
        if (vm.getRepresentante().getValue() == null) {
            vm.setRepresentante(getIntent().getParcelableExtra("REPRESENTANTE"));
        }

        binding.pagerR.setUserInputEnabled(true);
        binding.pagerR.setPageTransformer(Transiciones.ESCALA);
        binding.pagerR.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int posicion) {
                binding.pagerR.setUserInputEnabled(!(Boolean.TRUE.equals(vm.getConComunidad().getValue()) && posicion == 2));
                vm.setPagina(posicion);
            }
        });

        vm.getPagina().observe(this, posicion -> {
            if (posicion != null && binding.pagerR.getCurrentItem() != posicion) {
                binding.pagerR.setCurrentItem(posicion, true);
            }
        });

        final Boolean[] comunidadAplicada = {null};

        OnBackPressedCallback volverALista = new OnBackPressedCallback(false) {
            @Override
            public void handleOnBackPressed() {
                if (binding.drawerRep.isDrawerOpen(GravityCompat.START)) {
                    binding.drawerRep.closeDrawer(GravityCompat.START);
                    return;
                }
                vm.setConComunidad(false);
            }
        };
        getOnBackPressedDispatcher().addCallback(this, volverALista);

        vm.getConComunidad().observe(this, con -> {
            if (con == null) return;
            volverALista.setEnabled(con);

            if (!con.equals(comunidadAplicada[0])) {
                comunidadAplicada[0] = con;

                binding.pagerR.setAdapter(new PaginasAdapter(
                        this,
                        con
                                ? Arrays.asList(
                                        InicioRep::new,
                                        HabitantesRep::new,
                                        MapaRep::new,
                                        Eventos::new
                                )
                                : Arrays.asList(
                                        InicioRepNC::new,
                                        Ayuda::new
                                )
                ));

                vm.setPagina(0);
                binding.pagerR.setCurrentItem(0, false);

                Class<? extends Fragment> claseBarra = con
                        ? NavegacionInferiorRepresentanteConComunidades.class
                        : NavegacionInferioRepresentanteSinComunidad.class;

                Fragment actual = getSupportFragmentManager().findFragmentById(R.id.navegacion_inferior);

                if (actual == null || actual.getClass() != claseBarra) {
                    getSupportFragmentManager()
                            .beginTransaction()
                            .setReorderingAllowed(true)
                            .replace(R.id.navegacion_inferior, claseBarra, null)
                            .commit();
                }
            }
        });

        FragmentNavHeaderLateralBinding cabecera = FragmentNavHeaderLateralBinding.bind(binding.navegacionView.getHeaderView(0));

        vm.getRepresentante().observe(this, r -> {
            if (r == null) return;
            cabecera.txtNombre.setText(r.getNombre());
            cabecera.txtCorreo.setText(r.getCorreo());
        });

        binding.navegacionView.setNavigationItemSelectedListener(item -> {
            binding.drawerRep.closeDrawer(GravityCompat.START);
            int id = item.getItemId();

            if (id == R.id.nav_cerrar_sesion) {
                irAActivityIzquierda(this, Acceso.class, true);
                Sesion.cerrar(this);
            } else if (id == R.id.nav_configuracion) {
                irAActivityDerecha(this, ConfiguracionActivity.class, false);
            } else if (id == R.id.nav_perfil) {
                Representante representante = vm.getRepresentante().getValue();
                if (representante == null) return false;
                Intent intent = new Intent(this, PerfilActivity.class);
                intent.putExtra("USUARIO", representante);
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
            Representante local = Representante.obtenerLocal(contexto);
            runOnUiThread(() -> {
                if (local != null && !isFinishing() && !isDestroyed()) vm.setRepresentante(local);
            });
        }).start();
    }
}
