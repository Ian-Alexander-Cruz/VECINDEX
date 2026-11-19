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
import com.ialexanderc.vecindex.modelo.general.Usuario;
import com.ialexanderc.vecindex.modelo.utilidades.PaginasAdapter;
import com.ialexanderc.vecindex.modelo.utilidades.Sesion;
import com.ialexanderc.vecindex.modelo.utilidades.Transiciones;
import com.ialexanderc.vecindex.viewmodels.RepresentanteViewModel;

import java.util.Arrays;

public class RepresentanteActivity extends AppCompatActivity {

    // Menú lateral: se guarda para poder refrescar su encabezado al volver de "Mi perfil".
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
                Sesion.cerrar();
                irAActivityIzquierda(this, Acceso.class, true);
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
     * INSTRUCCIONES (miércoles 18) — CON COMUNIDAD REAL (REPRESENTANTE)
     * ==================================================================
     * Hoy conComunidad arranca siempre en false y solo cambiaba con el
     * botón falso de "unirse con código". Eso ya se quitó.
     *
     * Este método debe averiguar, al abrir la Activity, si el
     * representante ya creó su comunidad. Así el valor sobrevive a
     * cerrar y abrir la app (Sesion no guarda la comunidad en SQLite).
     *
     * El endpoint YA EXISTE y responde 401 sin token:
     *   GET /api/representante/perfil
     * Devuelve, entre otras cosas:
     *   "comunidad": null   o   { "id_comunidad", "nombre", ... }
     *
     * Lo que ya está resuelto:
     *   - El observador de vm.getConComunidad() cambia las páginas y la
     *     barra inferior. No hay que tocar nada de eso.
     *
     * Lo que falta: los PASOS 1 a 4.
     * ==================================================================
     */
    private void cargarComunidad(RepresentanteViewModel vm) {
        /*
         * PASO 1 — Dependencia del compañero.
         *
         * El compañero va a agregar a ApiVecindex:
         *   Call<?> obtenerPerfilRepresentante(CallbackPerfil cb)
         * con un DTO anidado que incluya:
         *   ComunidadDto comunidad;
         *
         * TODO: confirmar con el compañero el nombre exacto del callback
         * y de los getters antes de escribir el PASO 2.
         */

        /*
         * PASO 2 — Pedir el perfil.
         *
         * Ejemplo (NO descomentar hasta que el método exista):
         *
         * ApiVecindex.obtenerPerfilRepresentante(new ApiVecindex.CallbackPerfil() {
         *     @Override public void onExito(ApiVecindex.RespuestaPerfilRepresentante datos) {
         *         boolean tiene = datos != null && datos.getComunidad() != null;
         *         vm.setConComunidad(tiene);
         *     }
         *     @Override public void onError(String mensaje) {
         *         // PASO 4
         *     }
         * });
         *
         * TODO: implementar cuando exista obtenerPerfilRepresentante().
         */

        /*
         * PASO 3 — Llenar también el modelo Usuario.
         *
         * Usuario ya tiene comunidad y getComunidad()/setComunidad(),
         * pero hoy nadie los llena:
         *
         *   Usuario actual = Sesion.getUsuario();
         *   if (actual != null) actual.setComunidad(comunidad);
         *
         * TODO: implementar junto con el PASO 2.
         */

        /*
         * PASO 4 — Si falla la llamada.
         *
         * - No cambies conComunidad: déjalo en false para que la pantalla
         *   "sin comunidad" (con el botón Crear comunidad) siga funcionando.
         * - No bloquees la app por un fallo de red.
         * - ApiVecindex ya cierra la sesión cuando el API responde 401;
         *   si el mensaje es el de sesión vencida, manda al usuario a
         *   Acceso con irAActivityIzquierda(this, Acceso.class, true).
         *
         * TODO: implementar el manejo del error.
         */

        /*
         * NOTA — Cuando se cree la comunidad desde CrearComunidad, NO hay
         * que volver a llamar a este método: CrearComunidad ya hace
         * vm.setConComunidad(true) usando el mismo ViewModel de la Activity.
         */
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
}