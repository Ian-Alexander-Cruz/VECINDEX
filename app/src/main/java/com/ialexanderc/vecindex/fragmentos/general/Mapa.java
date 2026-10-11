package com.ialexanderc.vecindex.fragmentos.general;

import android.content.Context;
import android.graphics.Color;
import android.graphics.PointF;
import android.graphics.RectF;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.modelo.general.Peticion;

import org.maplibre.android.MapLibre;
import org.maplibre.android.camera.CameraPosition;
import org.maplibre.android.camera.CameraUpdate;
import org.maplibre.android.camera.CameraUpdateFactory;
import org.maplibre.android.geometry.LatLng;
import org.maplibre.android.geometry.LatLngBounds;
import org.maplibre.android.maps.MapLibreMap;
import org.maplibre.android.maps.MapView;
import org.maplibre.android.maps.Style;
import org.maplibre.android.style.expressions.Expression;
import org.maplibre.android.style.layers.CircleLayer;
import org.maplibre.android.style.layers.FillLayer;
import org.maplibre.android.style.layers.LineLayer;
import org.maplibre.android.style.layers.PropertyFactory;
import org.maplibre.android.style.sources.GeoJsonSource;
import org.maplibre.geojson.Feature;
import org.maplibre.geojson.FeatureCollection;
import org.maplibre.geojson.Geometry;
import org.maplibre.geojson.MultiPolygon;
import org.maplibre.geojson.Point;
import org.maplibre.geojson.Polygon;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

public class Mapa extends Fragment {

    private static final String TAG = "Mapa";
    private static final String PUNTOS = "peticiones-puntos";
    private static final LatLng CENTRO = new LatLng(19.487, -99.181);
    private static final double ZOOM = 12.5;
    private static final String COLOR_FONDO = "#2B286D";
    private static final int COLOR_EN_REVISION = Color.parseColor("#FFB300");

    private MapView mapView;
    private MapLibreMap mapa;
    private View tarjeta;
    private LatLngBounds limites;
    private List<Peticion> peticiones = peticionesDePrueba();

    public Mapa() { super(R.layout.fragment_mapa); }

    private static List<Peticion> peticionesDePrueba() {
        return Arrays.asList(
                new Peticion("Bache grande en Av. Reforma", "Bacheo", "En revisión", 14, 19.4880, -99.1835),
                new Peticion("Falla en el alumbrado de la calle 3", "Alumbrado", "Pendiente", 9, 19.4858, -99.1868),
                new Peticion("Fuga de agua en andador 2", "Agua", "Pendiente", 31, 19.4872, -99.1852),
                new Peticion("Juegos infantiles dañados", "Espacios comunes", "Resuelta", 5, 19.4891, -99.1873));
    }

    public void setPeticiones(List<Peticion> nuevas) {
        peticiones = new ArrayList<>(nuevas);
        pintar();
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        MapLibre.getInstance(context.getApplicationContext());
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        tarjeta = view.findViewById(R.id.card_peticion);
        view.findViewById(R.id.btn_map_centrar).setOnClickListener(v -> centrar(true));

        mapView = view.findViewById(R.id.mapView);
        mapView.setOnTouchListener((v, e) -> {
            int accion = e.getActionMasked();
            v.getParent().requestDisallowInterceptTouchEvent(
                    accion != MotionEvent.ACTION_UP && accion != MotionEvent.ACTION_CANCEL);
            return false;
        });
        mapView.onCreate(savedInstanceState);
        mapView.getMapAsync(m -> {
            mapa = m;
            mapa.setMaxZoomPreference(18);
            mapa.getUiSettings().setRotateGesturesEnabled(false);
            mapa.getUiSettings().setTiltGesturesEnabled(false);
            mapa.getUiSettings().setCompassEnabled(false);
            mapa.setCameraPosition(new CameraPosition.Builder().target(CENTRO).zoom(ZOOM).build());
            mapa.setStyle(new Style.Builder().fromJson(leer("estilo_mapa.json")), this::alCargarEstilo);
        });
    }

    private void alCargarEstilo(Style style) {
        cargarAlcaldia(style);
        cargarPeticiones(style);
        mapa.addOnMapClickListener(this::alTocar);

        if (limites != null) {
            mapa.setLatLngBoundsForCameraTarget(limites);
            mapa.moveCamera(CameraUpdateFactory.newLatLngBounds(limites, margen()));
            mapa.setMinZoomPreference(Math.max(0, mapa.getCameraPosition().zoom - 0.5));
        }
        pintar();
        centrar(false);
    }

    private void cargarAlcaldia(Style style) {
        try {
            String geojson = leer("azcapotzalco.json");

            List<List<Point>> anillos = new ArrayList<>();
            anillos.add(Arrays.asList(
                    Point.fromLngLat(-180, -85), Point.fromLngLat(180, -85),
                    Point.fromLngLat(180, 85), Point.fromLngLat(-180, 85),
                    Point.fromLngLat(-180, -85)));
            LatLngBounds.Builder caja = new LatLngBounds.Builder();

            for (Feature f : FeatureCollection.fromJson(geojson).features()) {
                Geometry g = f.geometry();
                List<Polygon> poligonos = g instanceof MultiPolygon
                        ? ((MultiPolygon) g).polygons()
                        : Collections.singletonList((Polygon) g);
                for (Polygon poligono : poligonos) {
                    List<Point> contorno = poligono.coordinates().get(0);
                    anillos.add(contorno);
                    for (Point p : contorno) caja.include(new LatLng(p.latitude(), p.longitude()));
                }
            }
            limites = caja.build();

            style.addSource(new GeoJsonSource("mascara", Feature.fromGeometry(Polygon.fromLngLats(anillos))));
            style.addLayer(new FillLayer("mascara", "mascara").withProperties(
                    PropertyFactory.fillColor(COLOR_FONDO),
                    PropertyFactory.fillOpacity(1f),
                    PropertyFactory.fillAntialias(false)));

            style.addSource(new GeoJsonSource("alcaldia", geojson));
            style.addLayer(new FillLayer("alcaldia-tinte", "alcaldia").withProperties(
                    PropertyFactory.fillColor("#2F3062"),
                    PropertyFactory.fillOpacity(0.45f),
                    PropertyFactory.fillAntialias(false)));
            style.addLayer(new FillLayer("alcaldia-relleno", "alcaldia").withProperties(
                    PropertyFactory.fillColor("#6C63FF"),
                    PropertyFactory.fillOpacity(0.12f)));
            style.addLayer(new LineLayer("alcaldia-limite", "alcaldia").withProperties(
                    PropertyFactory.lineColor("#8B80FF"),
                    PropertyFactory.lineWidth(3f),
                    PropertyFactory.lineOpacity(0.95f)));
        } catch (RuntimeException e) {
            Log.e(TAG, "No se pudo cargar la alcaldía", e);
        }
    }

    private void cargarPeticiones(Style style) {
        Expression color = Expression.match(
                Expression.get("estatus"),
                Expression.color(ContextCompat.getColor(requireContext(), R.color.rosa)),
                Expression.stop("En revisión", Expression.color(COLOR_EN_REVISION)),
                Expression.stop("Resuelta", Expression.color(ContextCompat.getColor(requireContext(), R.color.terciario))));

        style.addSource(new GeoJsonSource("peticiones", FeatureCollection.fromFeatures(new ArrayList<>())));

        style.addLayer(new CircleLayer("peticiones-halo", "peticiones").withProperties(
                PropertyFactory.circleColor(color),
                PropertyFactory.circleRadius(Expression.interpolate(Expression.linear(),
                        Expression.get("apoyos"), Expression.stop(0, 16f), Expression.stop(50, 30f))),
                PropertyFactory.circleOpacity(0.25f),
                PropertyFactory.circleBlur(0.6f)));

        style.addLayer(new CircleLayer(PUNTOS, "peticiones").withProperties(
                PropertyFactory.circleColor(color),
                PropertyFactory.circleRadius(Expression.interpolate(Expression.linear(),
                        Expression.get("apoyos"), Expression.stop(0, 8f), Expression.stop(50, 18f))),
                PropertyFactory.circleStrokeColor(Color.WHITE),
                PropertyFactory.circleStrokeWidth(2f)));
    }

    private void pintar() {
        if (mapa == null || mapa.getStyle() == null) return;

        List<Feature> puntos = new ArrayList<>();
        for (int i = 0; i < peticiones.size(); i++) {
            Peticion p = peticiones.get(i);
            if (!p.tieneUbicacion()) continue;

            Feature f = Feature.fromGeometry(Point.fromLngLat(p.getLongitud(), p.getLatitud()));
            f.addStringProperty("estatus", p.getEstatus());
            f.addNumberProperty("apoyos", p.getApoyos());
            f.addNumberProperty("indice", i);
            puntos.add(f);
        }
        mapa.getStyle().getSourceAs("peticiones");
        GeoJsonSource fuente = mapa.getStyle().getSourceAs("peticiones");
        if (fuente != null) fuente.setGeoJson(FeatureCollection.fromFeatures(puntos));

        ((TextView) requireView().findViewById(R.id.txt_map_conteo))
                .setText(puntos.size() + (puntos.size() == 1 ? " petición" : " peticiones"));
    }

    private void centrar(boolean animar) {
        if (mapa == null) return;

        LatLngBounds.Builder caja = new LatLngBounds.Builder();
        LatLng unico = null;
        int total = 0;
        for (Peticion p : peticiones) {
            if (!p.tieneUbicacion()) continue;
            unico = new LatLng(p.getLatitud(), p.getLongitud());
            caja.include(unico);
            total++;
        }

        CameraUpdate destino;
        if (total == 0) {
            destino = limites != null
                    ? CameraUpdateFactory.newLatLngBounds(limites, margen())
                    : CameraUpdateFactory.newLatLngZoom(CENTRO, ZOOM);
        } else if (total == 1) {
            destino = CameraUpdateFactory.newLatLngZoom(unico, 16);
        } else {
            destino = CameraUpdateFactory.newLatLngBounds(caja.build(), margen() * 2);
        }

        if (animar) mapa.animateCamera(destino, 600, null);
        else mapa.moveCamera(destino);
    }

    private boolean alTocar(@NonNull LatLng punto) {
        PointF px = mapa.getProjection().toScreenLocation(punto);
        float m = 14 * getResources().getDisplayMetrics().density;
        List<Feature> tocados = mapa.queryRenderedFeatures(
                new RectF(px.x - m, px.y - m, px.x + m, px.y + m), PUNTOS);

        if (tocados.isEmpty()) {
            tarjeta.setVisibility(View.GONE);
            return false;
        }

        Peticion p = peticiones.get(tocados.get(0).getNumberProperty("indice").intValue());
        ((TextView) tarjeta.findViewById(R.id.txt_map_tipo)).setText(p.getTipo().toUpperCase());
        ((TextView) tarjeta.findViewById(R.id.txt_map_estatus)).setText(p.getEstatus());
        ((TextView) tarjeta.findViewById(R.id.txt_map_titulo)).setText(p.getTitulo());
        ((TextView) tarjeta.findViewById(R.id.txt_map_apoyos)).setText(p.getApoyos() + " apoyos");
        tarjeta.setVisibility(View.VISIBLE);

        mapa.animateCamera(CameraUpdateFactory.newLatLng(new LatLng(p.getLatitud(), p.getLongitud())), 400);
        return true;
    }

    private int margen() {
        return (int) (48 * getResources().getDisplayMetrics().density);
    }

    private String leer(String archivo) {
        try (InputStream entrada = requireContext().getAssets().open(archivo);
             Scanner lector = new Scanner(entrada, "UTF-8").useDelimiter("\\A")) {
            return lector.hasNext() ? lector.next() : "";
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override public void onStart() { super.onStart(); if (mapView != null) mapView.onStart(); }
    @Override public void onResume() { super.onResume(); if (mapView != null) mapView.onResume(); }
    @Override public void onPause() { if (mapView != null) mapView.onPause(); super.onPause(); }
    @Override public void onStop() { if (mapView != null) mapView.onStop(); super.onStop(); }
    @Override public void onLowMemory() { super.onLowMemory(); if (mapView != null) mapView.onLowMemory(); }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (mapView != null) mapView.onSaveInstanceState(outState);
    }

    @Override
    public void onDestroyView() {
        if (mapView != null) mapView.onDestroy();
        mapView = null;
        mapa = null;
        tarjeta = null;
        super.onDestroyView();
    }
}