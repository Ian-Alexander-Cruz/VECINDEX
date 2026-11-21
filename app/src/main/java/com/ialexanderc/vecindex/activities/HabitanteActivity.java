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
import com.ialexanderc.vecindex.fragmentos.habitante.InicioHab;
import com.ialexanderc.vecindex.fragmentos.habitante.InicioHabNC;
import com.ialexanderc.vecindex.fragmentos.habitante.NavegacionInferiorHabitanteConComunidad;
import com.ialexanderc.vecindex.fragmentos.habitante.NavegacionInferiorHabitanteSinComunidad;
import com.ialexanderc.vecindex.modelo.api.ApiVecindex;
import com.ialexanderc.vecindex.modelo.general.Comunidad;
import com.ialexanderc.vecindex.modelo.general.Usuario;
import com.ialexanderc.vecindex.modelo.utilidades.PaginasAdapter;
import com.ialexanderc.vecindex.modelo.utilidades.Sesion;
import com.ialexanderc.vecindex.modelo.utilidades.Transiciones;
import com.ialexanderc.vecindex.viewmodels.HabitanteViewModel;

import java.util.Arrays;

import retrofit2.Call;

public class HabitanteActivity extends AppCompatActivity {

    // Menú lateral: se guarda para poder refrescar su encabezado al volver de "Mi perfil".
    private NavigationView navegacion;

    // La petición del perfil, para cancelarla si se cierra la pantalla.
    private Call<?> llamadaPerfil;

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
        navegacion = findViewById(R.id.navegacion_view);
        navegacion.setNavigationItemSelectedListener(item -> {
            drawer.closeDrawer(GravityCompat.START);
            int id = item.getItemId();

            if (id == R.id.nav_cerrar_sesion) {
                cerrarSesion();
            }
            else if (id == R.id.nav_perfil)
                irAActivityDerecha(this, PerfilActivity.class, false);
            else if (id == R.id.nav_configuracion)
                irAActivityDerecha(this, ConfiguracionActivity.class, false);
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
     * Pregunta al servidor si el habitante ya pertenece a alguna comunidad.
     *
     * Se hace al abrir la Activity porque Sesion no guarda la comunidad en
     * SQLite: solo guarda el usuario y el token. Así el dato siempre está
     * actualizado aunque lo hayan aceptado desde otro lado.
     */
    private void cargarComunidad(HabitanteViewModel vm) {
        llamadaPerfil = ApiVecindex.obtenerPerfilHabitante(new ApiVecindex.CallbackPerfilHabitante() {

            @Override
            public void onExito(ApiVecindex.RespuestaPerfilHabitante datos) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }

                // Un habitante puede tener solicitudes en otros estados, así que
                // solo cuenta la membresía que ya está aceptada.
                ApiVecindex.Membresia aceptada = null;
                if (datos.getMembresias() != null) {
                    for (ApiVecindex.Membresia membresia : datos.getMembresias()) {
                        if ("NORMAL".equalsIgnoreCase(membresia.getEstado())) {
                            aceptada = membresia;
                            break;
                        }
                    }
                }

                // Se guarda también en el usuario de la sesión, para que las demás
                // pantallas sepan en qué comunidad está sin volver a preguntar.
                Usuario actual = Sesion.getUsuario();
                if (actual != null) {
                    actual.setComunidad(aceptada == null
                            ? null
                            : new Comunidad(aceptada.getIdComunidad(), aceptada.getNombre(),
                            null, null, null, null));
                }

                // Esto es lo que cambia las páginas y la barra inferior.
                vm.setConComunidad(aceptada != null);
            }

            @Override
            public void onError(String mensaje) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }

                // ApiVecindex cierra la sesión cuando el servidor responde 401.
                if (!Sesion.haySesion()) {
                    irAActivityIzquierda(HabitanteActivity.this, Acceso.class, true);
                    return;
                }

                // Cualquier otro fallo, por ejemplo quedarse sin internet, no
                // bloquea la app: se queda la pantalla "sin comunidad", que es
                // la que ya estaba puesta.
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