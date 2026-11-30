package com.ialexanderc.vecindex.fragmentos.habitante;

import static com.ialexanderc.vecindex.modelo.utilidades.XMLUtilities.irAActivityIzquierda;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.PointF;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.activities.Acceso;
import com.ialexanderc.vecindex.databinding.FragmentMapaHabBinding;
import com.ialexanderc.vecindex.databinding.PanelPeticionMapaBinding;
import com.ialexanderc.vecindex.fragmentos.api.ApiVecindex;
import com.ialexanderc.vecindex.modelo.general.Comunidad;
import com.ialexanderc.vecindex.modelo.general.Evidencia;
import com.ialexanderc.vecindex.modelo.general.Peticion;
import com.ialexanderc.vecindex.modelo.habitante.Membresia;
import com.ialexanderc.vecindex.modelo.utilidades.Sesion;
import com.ialexanderc.vecindex.modelo.utilidades.VecindexApp;
import com.ialexanderc.vecindex.modelo.utilidades.inicioHab.ItemsInicioHab;
import com.ialexanderc.vecindex.viewmodels.HabitanteViewModel;

import org.maplibre.android.camera.CameraUpdateFactory;
import org.maplibre.android.geometry.LatLng;
import org.maplibre.android.geometry.LatLngBounds;
import org.maplibre.android.maps.MapLibreMap;
import org.maplibre.android.maps.Style;
import org.maplibre.android.style.expressions.Expression;
import org.maplibre.android.style.layers.CircleLayer;
import org.maplibre.android.style.layers.FillLayer;
import org.maplibre.android.style.layers.LineLayer;
import org.maplibre.android.style.layers.PropertyFactory;
import org.maplibre.android.style.sources.GeoJsonSource;
import org.maplibre.geojson.Feature;
import org.maplibre.geojson.FeatureCollection;
import org.maplibre.geojson.Point;
import org.maplibre.geojson.Polygon;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MapaHab extends Fragment {
    private static final String ESTILO = "https://tiles.openfreemap.org/styles/liberty";
    private static final String FUENTE_PETICIONES = "peticiones";
    private static final String CAPA_PETICIONES = "peticiones-punto";

    private FragmentMapaHabBinding binding;
    private HabitanteViewModel vm;
    private MapLibreMap mapa;
    private Style estilo;
    private int idComunidad;
    private final List<Peticion> peticiones = new ArrayList<>();
    private Peticion seleccionada;
    private boolean ocupado;
    private boolean sesionCerrada;
    private final List<List<Point>> unidad = new ArrayList<>();
    private boolean unidadLista;
    private String sinMapa;
    private boolean incompatible;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        if(VecindexApp.mapaCompatible(requireContext())){
            try {
                binding = FragmentMapaHabBinding.inflate(inflater, container, false);
                binding.mapView.onCreate(savedInstanceState);
                return binding.getRoot();
            } catch (RuntimeException | UnsatisfiedLinkError e) {
                binding = null;
            }
        }
        incompatible = true;
        return new View(requireContext());
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        vm = new ViewModelProvider(requireActivity()).get(HabitanteViewModel.class);
        if(binding == null) return;
        binding.panel.btnCerrar.setOnClickListener(v -> ocultarDetalle());
        binding.panel.btnAccion.setOnClickListener(v -> accion());
        binding.txtModo.setOnClickListener(v -> vm.setSeleccionarPunto(false));
        vm.getSeleccionarPunto().observe(getViewLifecycleOwner(), activo -> modo(Boolean.TRUE.equals(activo)));
        getChildFragmentManager().setFragmentResultListener("peticion_creada", getViewLifecycleOwner(), (clave, datos) -> cargarPeticiones());
        Membresia membresia = vm.getMembresia().getValue();
        if(membresia == null) return;
        idComunidad = membresia.getId_comunidad();
        binding.mapView.getMapAsync(m -> {
            mapa = m;
            mapa.addOnMapClickListener(this::tocar);
            mapa.setStyle(ESTILO, s -> {
                if(binding == null) return;
                estilo = s;
                estilo.addSource(new GeoJsonSource(FUENTE_PETICIONES, FeatureCollection.fromFeatures(new ArrayList<>())));
                estilo.addLayer(new CircleLayer(CAPA_PETICIONES, FUENTE_PETICIONES).withProperties(
                        PropertyFactory.circleRadius(9f),
                        PropertyFactory.circleColor(colorPorEstatus()),
                        PropertyFactory.circleStrokeWidth(2f),
                        PropertyFactory.circleStrokeColor(Color.WHITE)));
                cargarLocal();
                cargarMapa();
            });
        });
    }

    private Expression colorPorEstatus(){
        return Expression.match(Expression.toNumber(Expression.get("id_estatus")), Expression.color(Color.WHITE),
                Expression.stop(1, Expression.color(color(R.color.estatus_pendiente))),
                Expression.stop(2, Expression.color(color(R.color.estatus_revision))),
                Expression.stop(3, Expression.color(color(R.color.estatus_proceso))),
                Expression.stop(4, Expression.color(color(R.color.estatus_atendida))));
    }

    private int color(int id){
        return ContextCompat.getColor(requireContext(), id);
    }

    private void cargarLocal(){
        Context contexto = requireContext().getApplicationContext();
        new Thread(() -> {
            List<Peticion> locales = Peticion.obtenerLocales(contexto, idComunidad);
            Activity actividad = getActivity();
            if(actividad == null) return;
            actividad.runOnUiThread(() -> {
                if(!isAdded() || binding == null) return;
                peticiones.clear();
                peticiones.addAll(locales);
                actualizarPines();
                cargarPeticiones();
            });
        }).start();
    }

    private void cargarMapa(){
        Comunidad.obtenerMapa(Sesion.getToken(requireContext()), idComunidad, new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if(!isAdded() || binding == null) return;
                JsonObject cuerpo = response.body();
                if(response.isSuccessful() && cuerpo != null && cuerpo.has("geojson") && !cuerpo.get("geojson").isJsonNull()){
                    String url = cuerpo.get("geojson").getAsString();
                    new Thread(() -> {
                        String geojson = ApiVecindex.descargarTexto(url);
                        Activity actividad = getActivity();
                        if(actividad == null) return;
                        actividad.runOnUiThread(() -> {
                            if(!isAdded() || binding == null || estilo == null) return;
                            dibujarUnidad(geojson);
                        });
                    }).start();
                    return;
                }
                String error = ApiVecindex.leerError(response);
                sinMapa = error != null ? error : getString(R.string.error_generico);
                aviso(sinMapa);
                revisarSesion(response.code());
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable throwable) {
                if(!isAdded() || binding == null) return;
                aviso(getString(R.string.aviso_sin_conexion_lectura));
            }
        });
    }

    private void dibujarUnidad(String geojson){
        LatLngBounds limites;
        List<List<Point>> huecos = new ArrayList<>();
        try {
            JsonElement datos = JsonParser.parseString(geojson);
            limites = limites(datos);
            anillos(datos, huecos);
            unidad.clear();
            unidad.addAll(huecos);
            unidadLista = true;
            estilo.addSource(new GeoJsonSource("unidad", geojson));
        } catch (RuntimeException e) {
            aviso(getString(R.string.error_mapa_unidad));
            return;
        }
        estilo.addLayerBelow(new FillLayer("unidad-relleno", "unidad").withProperties(
                PropertyFactory.fillColor(color(R.color.estatus_proceso)),
                PropertyFactory.fillOpacity(0.12f)), CAPA_PETICIONES);
        estilo.addLayerBelow(new LineLayer("unidad-borde", "unidad").withProperties(
                PropertyFactory.lineColor(color(R.color.estatus_proceso)),
                PropertyFactory.lineWidth(2.5f)), CAPA_PETICIONES);
        if(!huecos.isEmpty()){
            List<List<Point>> fuera = new ArrayList<>();
            List<Point> mundo = new ArrayList<>();
            mundo.add(Point.fromLngLat(-180, -85));
            mundo.add(Point.fromLngLat(180, -85));
            mundo.add(Point.fromLngLat(180, 85));
            mundo.add(Point.fromLngLat(-180, 85));
            mundo.add(Point.fromLngLat(-180, -85));
            fuera.add(mundo);
            fuera.addAll(huecos);
            estilo.addSource(new GeoJsonSource("fuera", Polygon.fromLngLats(fuera)));
            estilo.addLayerBelow(new FillLayer("fuera", "fuera").withProperties(
                    PropertyFactory.fillColor(color(R.color.principal)),
                    PropertyFactory.fillOpacity(1f)), "unidad-borde");
        }
        if(limites == null) return;
        mapa.setLatLngBoundsForCameraTarget(limites);
        binding.mapView.post(() -> {
            if(mapa == null) return;
            mapa.moveCamera(CameraUpdateFactory.newLatLngBounds(limites, 50));
            mapa.setMinZoomPreference(mapa.getCameraPosition().zoom);
        });
    }

    private void modo(boolean activo){
        if(binding == null) return;
        if(activo && sinMapa != null){
            Toast.makeText(requireContext(), sinMapa, Toast.LENGTH_LONG).show();
            vm.setSeleccionarPunto(false);
            return;
        }
        binding.txtModo.setVisibility(activo ? View.VISIBLE : View.GONE);
        if(activo) ocultarDetalle();
    }

    private boolean dentroDeUnidad(LatLng punto){
        for(List<Point> anillo : unidad){
            if(dentro(punto.getLongitude(), punto.getLatitude(), anillo)) return true;
        }
        return false;
    }

    private boolean dentro(double x, double y, List<Point> anillo){
        boolean dentro = false;
        for(int i = 0, j = anillo.size() - 1; i < anillo.size(); j = i++){
            double xi = anillo.get(i).longitude(), yi = anillo.get(i).latitude();
            double xj = anillo.get(j).longitude(), yj = anillo.get(j).latitude();
            if((yi > y) != (yj > y) && x < (xj - xi) * (y - yi) / (yj - yi) + xi) dentro = !dentro;
        }
        return dentro;
    }

    private void anillos(JsonElement elemento, List<List<Point>> lista){
        if(elemento == null || !elemento.isJsonObject()) return;
        JsonObject objeto = elemento.getAsJsonObject();
        String tipo = objeto.has("type") ? objeto.get("type").getAsString() : "";
        if(tipo.equals("FeatureCollection") && objeto.has("features")){
            for(JsonElement hijo : objeto.getAsJsonArray("features")) anillos(hijo, lista);
        } else if(tipo.equals("Feature")){
            anillos(objeto.get("geometry"), lista);
        } else if(tipo.equals("GeometryCollection") && objeto.has("geometries")){
            for(JsonElement hijo : objeto.getAsJsonArray("geometries")) anillos(hijo, lista);
        } else if(tipo.equals("Polygon")){
            lista.add(puntos(objeto.getAsJsonArray("coordinates").get(0).getAsJsonArray()));
        } else if(tipo.equals("MultiPolygon")){
            for(JsonElement poligono : objeto.getAsJsonArray("coordinates")){
                lista.add(puntos(poligono.getAsJsonArray().get(0).getAsJsonArray()));
            }
        }
    }

    private List<Point> puntos(JsonArray anillo){
        List<Point> puntos = new ArrayList<>();
        for(JsonElement punto : anillo){
            JsonArray par = punto.getAsJsonArray();
            puntos.add(Point.fromLngLat(par.get(0).getAsDouble(), par.get(1).getAsDouble()));
        }
        return puntos;
    }

    private LatLngBounds limites(JsonElement geojson){
        List<LatLng> puntos = new ArrayList<>();
        recorrer(geojson, puntos);
        if(puntos.size() < 2) return null;
        return new LatLngBounds.Builder().includes(puntos).build();
    }

    private void recorrer(JsonElement elemento, List<LatLng> puntos){
        if(elemento == null || elemento.isJsonNull()) return;
        if(elemento.isJsonObject()){
            JsonObject objeto = elemento.getAsJsonObject();
            recorrer(objeto.get("features"), puntos);
            recorrer(objeto.get("geometry"), puntos);
            recorrer(objeto.get("geometries"), puntos);
            recorrer(objeto.get("coordinates"), puntos);
        } else if(elemento.isJsonArray()){
            JsonArray arreglo = elemento.getAsJsonArray();
            if(arreglo.size() >= 2 && arreglo.get(0).isJsonPrimitive()){
                puntos.add(new LatLng(arreglo.get(1).getAsDouble(), arreglo.get(0).getAsDouble()));
                return;
            }
            for(JsonElement hijo : arreglo) recorrer(hijo, puntos);
        }
    }

    private void cargarPeticiones(){
        Context contexto = requireContext().getApplicationContext();
        Peticion.listar(Sesion.getToken(contexto), idComunidad, new Callback<List<Peticion>>() {
            @Override
            public void onResponse(Call<List<Peticion>> call, Response<List<Peticion>> response) {
                if(!isAdded() || binding == null) return;
                if(response.isSuccessful() && response.body() != null){
                    List<Peticion> nuevas = response.body();
                    peticiones.clear();
                    peticiones.addAll(nuevas);
                    actualizarPines();
                    ocultarDetalle();
                    new Thread(() -> Peticion.reemplazarLocales(contexto, idComunidad, nuevas)).start();
                    return;
                }
                error(response);
            }

            @Override
            public void onFailure(Call<List<Peticion>> call, Throwable throwable) {
                if(!isAdded() || binding == null) return;
                Toast.makeText(contexto, R.string.aviso_sin_conexion_lectura, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void actualizarPines(){
        if(estilo == null) return;
        GeoJsonSource fuente = estilo.getSourceAs(FUENTE_PETICIONES);
        if(fuente == null) return;
        List<Feature> puntos = new ArrayList<>();
        for(Peticion peticion : peticiones){
            if(!peticion.tieneUbicacion()) continue;
            Feature punto = Feature.fromGeometry(Point.fromLngLat(peticion.getLongitud(), peticion.getLatitud()));
            punto.addNumberProperty("id_peticion", peticion.getId_peticion());
            punto.addNumberProperty("id_estatus", peticion.getId_estatus());
            puntos.add(punto);
        }
        fuente.setGeoJson(FeatureCollection.fromFeatures(puntos));
    }

    private boolean tocar(LatLng punto){
        if(mapa == null || binding == null) return false;
        if(Boolean.TRUE.equals(vm.getSeleccionarPunto().getValue())){
            if(!unidadLista) return true;
            if(!unidad.isEmpty() && !dentroDeUnidad(punto)){
                Toast.makeText(requireContext(), R.string.punto_fuera_unidad, Toast.LENGTH_SHORT).show();
                return true;
            }
            vm.setSeleccionarPunto(false);
            CrearPeticionConMapa.nueva(idComunidad, punto.getLatitude(), punto.getLongitude())
                    .show(getChildFragmentManager(), "CrearPeticionConMapa");
            return true;
        }
        PointF pantalla = mapa.getProjection().toScreenLocation(punto);
        List<Feature> tocados = mapa.queryRenderedFeatures(pantalla, CAPA_PETICIONES);
        if(tocados.isEmpty()){
            ocultarDetalle();
            return false;
        }
        Number id = tocados.get(0).getNumberProperty("id_peticion");
        if(id == null) return false;
        for(Peticion peticion : peticiones){
            if(peticion.getId_peticion() == id.intValue()){
                mostrarDetalle(peticion);
                return true;
            }
        }
        return false;
    }

    private void mostrarDetalle(Peticion peticion){
        seleccionada = peticion;
        PanelPeticionMapaBinding panel = binding.panel;
        panel.txtTipo.setText(peticion.getTipo_problema());
        panel.txtEstatus.setText(peticion.getEstatus());
        panel.txtTitulo.setText(peticion.getTitulo());
        poner(panel.txtDescripcion, 0, peticion.getDescripcion());
        poner(panel.txtUbicacion, R.string.peticion_ubicacion, peticion.getUbicacion());
        poner(panel.txtReferencia, R.string.peticion_referencia, peticion.getDetalle_ubicacion());
        poner(panel.txtFecha, R.string.peticion_creada, ItemsInicioHab.fechaCorta(peticion.getFecha_creacion()));
        panel.txtApoyos.setText(getResources().getQuantityString(R.plurals.peticion_apoyos, peticion.getTotal_apoyos(), peticion.getTotal_apoyos()));
        if(peticion.isEs_mia()){
            panel.btnAccion.setEnabled(true);
            panel.btnAccion.setText(R.string.eliminar_peticion);
        } else if(peticion.isAtendida()){
            panel.btnAccion.setEnabled(false);
            panel.btnAccion.setText(R.string.peticion_atendida);
        } else {
            panel.btnAccion.setEnabled(true);
            panel.btnAccion.setText(peticion.isMi_apoyo() ? R.string.quitar_apoyo : R.string.apoyar);
        }
        mostrarFoto(peticion);
        panel.getRoot().setVisibility(View.VISIBLE);
    }

    private void poner(TextView vista, int formato, String valor){
        boolean vacio = valor == null || valor.trim().isEmpty();
        vista.setVisibility(vacio ? View.GONE : View.VISIBLE);
        if(!vacio) vista.setText(formato == 0 ? valor : getString(formato, valor));
    }

    private void mostrarFoto(Peticion peticion){
        binding.panel.imgEvidencia.setVisibility(View.GONE);
        List<Evidencia> evidencias = peticion.getEvidencias();
        if(evidencias == null || evidencias.isEmpty() || evidencias.get(0).getFoto() == null) return;
        String url = evidencias.get(0).getFoto();
        new Thread(() -> {
            Bitmap imagen = ApiVecindex.descargarImagen(url, 2);
            Activity actividad = getActivity();
            if(actividad == null || imagen == null) return;
            actividad.runOnUiThread(() -> {
                if(binding == null || seleccionada != peticion) return;
                binding.panel.imgEvidencia.setImageBitmap(imagen);
                binding.panel.imgEvidencia.setVisibility(View.VISIBLE);
            });
        }).start();
    }

    private void ocultarDetalle(){
        seleccionada = null;
        if(binding != null) binding.panel.getRoot().setVisibility(View.GONE);
    }

    private void accion(){
        if(seleccionada == null || ocupado) return;
        Peticion peticion = seleccionada;
        if(peticion.isEs_mia()){
            new MaterialAlertDialogBuilder(requireContext())
                    .setMessage(getString(R.string.eliminar_peticion_confirmar, peticion.getTitulo()))
                    .setNegativeButton(R.string.cancelar, null)
                    .setPositiveButton(R.string.eliminar, (dialogo, boton) -> eliminar(peticion))
                    .show();
            return;
        }
        apoyar(peticion);
    }

    private void apoyar(Peticion peticion){
        ocupado = true;
        Context contexto = requireContext().getApplicationContext();
        Callback<Peticion> callback = new Callback<Peticion>() {
            @Override
            public void onResponse(Call<Peticion> call, Response<Peticion> response) {
                ocupado = false;
                if(!isAdded() || binding == null) return;
                if(response.isSuccessful() && response.body() != null){
                    Peticion actualizada = response.body();
                    int indice = peticiones.indexOf(peticion);
                    if(indice >= 0) peticiones.set(indice, actualizada);
                    actualizarPines();
                    if(seleccionada == peticion) mostrarDetalle(actualizada);
                    new Thread(() -> actualizada.guardarLocal(contexto)).start();
                    return;
                }
                error(response);
            }

            @Override
            public void onFailure(Call<Peticion> call, Throwable throwable) {
                ocupado = false;
                if(!isAdded() || binding == null) return;
                Toast.makeText(contexto, R.string.error_conectar_reintentar, Toast.LENGTH_SHORT).show();
            }
        };
        String token = Sesion.getToken(contexto);
        if(peticion.isMi_apoyo()) peticion.quitarApoyo(token, callback);
        else peticion.apoyar(token, callback);
    }

    private void eliminar(Peticion peticion){
        ocupado = true;
        Context contexto = requireContext().getApplicationContext();
        peticion.eliminar(Sesion.getToken(contexto), new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                ocupado = false;
                if(!isAdded() || binding == null) return;
                if(response.isSuccessful()){
                    peticiones.remove(peticion);
                    actualizarPines();
                    ocultarDetalle();
                    Toast.makeText(contexto, R.string.peticion_eliminada, Toast.LENGTH_SHORT).show();
                    new Thread(() -> peticion.borrarLocal(contexto)).start();
                    return;
                }
                error(response);
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable throwable) {
                ocupado = false;
                if(!isAdded() || binding == null) return;
                Toast.makeText(contexto, R.string.error_conectar_reintentar, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void error(Response<?> response){
        String error = ApiVecindex.leerError(response);
        Toast.makeText(requireContext(), error != null ? error : getString(R.string.error_generico), Toast.LENGTH_LONG).show();
        revisarSesion(response.code());
    }

    private void revisarSesion(int codigo){
        if(sesionCerrada) return;
        if(codigo == 401){
            sesionCerrada = true;
            Sesion.cerrar(requireContext());
            irAActivityIzquierda(requireActivity(), Acceso.class, true);
        } else if(codigo == 403){
            vm.setConComunidad(false);
        }
    }

    private void aviso(String texto){
        binding.txtAviso.setText(texto);
        binding.txtAviso.setVisibility(View.VISIBLE);
    }

    @Override
    public void onStart() {
        super.onStart();
        if(binding != null) binding.mapView.onStart();
    }

    @Override
    public void onResume() {
        super.onResume();
        if(incompatible){
            Toast.makeText(requireContext(), R.string.mapa_incompatible, Toast.LENGTH_LONG).show();
            requireView().post(() -> vm.setConComunidad(false));
            return;
        }
        if(binding != null) binding.mapView.onResume();
    }

    @Override
    public void onPause() {
        if(binding != null) binding.mapView.onPause();
        super.onPause();
    }

    @Override
    public void onStop() {
        if(binding != null) binding.mapView.onStop();
        super.onStop();
    }

    @Override
    public void onLowMemory() {
        super.onLowMemory();
        if(binding != null) binding.mapView.onLowMemory();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if(binding != null) binding.mapView.onSaveInstanceState(outState);
    }

    @Override
    public void onDestroyView() {
        if(binding != null) binding.mapView.onDestroy();
        mapa = null;
        estilo = null;
        binding = null;
        super.onDestroyView();
    }
}
