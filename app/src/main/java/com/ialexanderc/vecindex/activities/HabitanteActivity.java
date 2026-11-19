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
import com.ialexanderc.vecindex.modelo.general.Usuario;
import com.ialexanderc.vecindex.modelo.utilidades.PaginasAdapter;
import com.ialexanderc.vecindex.modelo.utilidades.Sesion;
import com.ialexanderc.vecindex.modelo.utilidades.Transiciones;
import com.ialexanderc.vecindex.viewmodels.HabitanteViewModel;

import java.util.Arrays;

public class HabitanteActivity extends AppCompatActivity {

    // Menú lateral: se guarda para poder refrescar su encabezado al volver de "Mi perfil".
    private NavigationView navegacion;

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
                Sesion.cerrar();
                irAActivityIzquierda(this, Acceso.class, true);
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
     * INSTRUCCIONES (miércoles 18) — CON COMUNIDAD REAL (HABITANTE)
     * ==================================================================
     * Hoy conComunidad arranca siempre en false y solo cambiaba con el
     * botón falso de "unirse con código". Eso ya se quitó.
     *
     * Este método debe averiguar, al abrir la Activity, si el habitante
     * ya pertenece a una comunidad. Así el valor sobrevive a cerrar y
     * abrir la app (Sesion no guarda la comunidad en SQLite).
     *
     * El endpoint YA EXISTE y responde 401 sin token:
     *   GET /api/habitante/perfil
     * Devuelve, entre otras cosas:
     *   "membresias": [ { "id_comunidad", "nombre", "estado", ... } ]
     *
     * Lo que ya está resuelto:
     *   - El observador de vm.getConComunidad() cambia las páginas y la
     *     barra inferior. No hay que tocar nada de eso.
     *
     * Lo que falta: los PASOS 1 a 4.
     * ==================================================================
     */
    private void cargarComunidad(HabitanteViewModel vm) {
        /*
         * PASO 1 — Dependencia del compañero.
         *
         * El compañero va a agregar a ApiVecindex:
         *   Call<?> obtenerPerfilHabitante(CallbackPerfil cb)
         * con un DTO anidado que incluya:
         *   List<Membresia> membresias;
         *   class Membresia { int id_comunidad; String nombre; String estado; }
         *
         * TODO: confirmar con el compañero el nombre exacto del callback
         * y de los getters antes de escribir el PASO 2.
         */

        /*
         * PASO 2 — Pedir el perfil.
         *
         * Ejemplo (NO descomentar hasta que el método exista):
         *
         * ApiVecindex.obtenerPerfilHabitante(new ApiVecindex.CallbackPerfil() {
         *     @Override public void onExito(ApiVecindex.RespuestaPerfilHabitante datos) {
         *         boolean pertenece = false;
         *         if (datos != null && datos.getMembresias() != null) {
         *             for (ApiVecindex.Membresia m : datos.getMembresias()) {
         *                 if ("NORMAL".equalsIgnoreCase(m.getEstado())) {
         *                     pertenece = true;
         *                     break;
         *                 }
         *             }
         *         }
         *         vm.setConComunidad(pertenece);
         *     }
         *     @Override public void onError(String mensaje) {
         *         // PASO 4
         *     }
         * });
         *
         * TODO: implementar cuando exista obtenerPerfilHabitante().
         */

        /*
         * PASO 3 — Llenar también el modelo Usuario.
         *
         * Usuario ya tiene comunidad y getComunidad()/setComunidad(),
         * pero hoy nadie los llena. Cuando llegue la comunidad del perfil,
         * guárdala en el usuario de la sesión:
         *
         *   Usuario actual = Sesion.getUsuario();
         *   if (actual != null) actual.setComunidad(comunidad);
         *
         * (El campo no se guarda en SQLite, por eso se vuelve a pedir cada
         * vez que se abre la Activity. Es correcto.)
         *
         * TODO: implementar junto con el PASO 2.
         */

        /*
         * PASO 4 — Si falla la llamada.
         *
         * - No cambies conComunidad: déjalo en false para que la pantalla
         *   "sin comunidad" siga funcionando.
         * - No muestres un diálogo que bloquee la app por un fallo de red.
         * - ApiVecindex ya cierra la sesión cuando el API responde 401;
         *   si el mensaje es el de sesión vencida, manda al usuario a
         *   Acceso con irAActivityIzquierda(this, Acceso.class, true).
         *
         * TODO: implementar el manejo del error.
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