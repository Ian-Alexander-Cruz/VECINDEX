package com.ialexanderc.vecindex.activities;

import static com.ialexanderc.vecindex.modelo.utilidades.XMLUtilities.irAActivityDerecha;
import static com.ialexanderc.vecindex.modelo.utilidades.XMLUtilities.irAActivityIzquierda;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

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
import com.ialexanderc.vecindex.modelo.api.ApiVecindex;
import com.ialexanderc.vecindex.modelo.general.Comunidad;
import com.ialexanderc.vecindex.modelo.general.Usuario;
import com.ialexanderc.vecindex.modelo.utilidades.PaginasAdapter;
import com.ialexanderc.vecindex.modelo.utilidades.Sesion;
import com.ialexanderc.vecindex.modelo.utilidades.Transiciones;
import com.ialexanderc.vecindex.viewmodels.RepresentanteViewModel;

import java.util.Arrays;

import retrofit2.Call;

public class RepresentanteActivity extends AppCompatActivity {

    // Menú lateral: se guarda para poder refrescar su encabezado al volver de "Mi perfil".
    private NavigationView navegacion;

    // La petición del perfil, para cancelarla si se cierra la pantalla.
    private Call<?> llamadaPerfil;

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

        // Comunidad real: se pregunta al servidor al abrir la pantalla.
        cargarComunidad(vm);
    }

    /**
     * Revoca la sesión en el servidor y regresa al acceso.
     *
     * Si no hay internet, la copia local se borra de todas formas: el usuario
     * pidió salir y no debe quedarse dentro de la app.
     */
    private void cerrarSesion() {
        ApiVecindex.cerrarSesion(new ApiVecindex.CallbackSimple() {
            @Override
            public void onExito(String mensaje) {
                irAlAcceso();
            }

            @Override
            public void onError(String mensaje) {
                Sesion.cerrar();
                irAlAcceso();
            }
        });
    }

    private void irAlAcceso() {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        irAActivityIzquierda(this, Acceso.class, true);
    }

    /**
     * Pregunta al servidor si el representante ya creó su comunidad.
     *
     * Se hace al abrir la Activity porque Sesion no guarda la comunidad en
     * SQLite. Cuando la comunidad se crea desde el diálogo CrearComunidad no
     * hace falta volver a llamar aquí: ese diálogo avisa al mismo ViewModel.
     */
    private void cargarComunidad(RepresentanteViewModel vm) {
        llamadaPerfil = ApiVecindex.obtenerPerfilRepresentante(new ApiVecindex.CallbackPerfilRepresentante() {

            @Override
            public void onExito(ApiVecindex.RespuestaPerfilRepresentante datos) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }

                // El API manda la comunidad en null cuando todavía no tiene una.
                ApiVecindex.ComunidadDto dto = datos.getComunidad();

                Usuario actual = Sesion.getUsuario();
                if (actual != null) {
                    actual.setComunidad(dto == null
                            ? null
                            : new Comunidad(dto.getIdComunidad(), dto.getNombre(),
                            dto.getDescripcion(), null, dto.getUbicacion(), null));
                }

                vm.setConComunidad(dto != null);
            }

            @Override
            public void onError(String mensaje) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }

                // ApiVecindex cierra la sesión cuando el servidor responde 401.
                if (!Sesion.haySesion()) {
                    irAActivityIzquierda(RepresentanteActivity.this, Acceso.class, true);
                    return;
                }

                // Sin internet se queda la pantalla "sin comunidad", que es la
                // que trae el botón de crear. La app sigue usable.
            }
        });
    }

    // Se ejecuta cada vez que la pantalla vuelve al frente, por ejemplo al salir de "Mi perfil".
    // Sirve para refrescar el encabezado si el usuario cambió su nombre o correo.
    @Override
    protected void onResume() {
        super.onResume();
        if (navegacion != null) {
            pintarEncabezado(navegacion);
        }
    }

    /**
     * Llena el encabezado del menú lateral con el usuario que tiene la sesión.
     * Antes eran textos fijos ("Usuario Vecino" / "vecino@vecindex.com").
     */
    private void pintarEncabezado(NavigationView menu) {
        Usuario usuario = Sesion.getUsuario();
        if (usuario == null) {
            return;
        }
        View encabezado = menu.getHeaderView(0);
        TextView nombre = encabezado.findViewById(R.id.txt_nombre);
        TextView correo = encabezado.findViewById(R.id.txt_correo);
        if (nombre != null) {
            nombre.setText(usuario.getNombre());
        }
        if (correo != null) {
            correo.setText(usuario.getCorreo());
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        // Si se cierra la pantalla con la petición en camino, se cancela para
        // que la respuesta no intente tocar una Activity que ya no existe.
        if (llamadaPerfil != null) {
            llamadaPerfil.cancel();
            llamadaPerfil = null;
        }
    }
}