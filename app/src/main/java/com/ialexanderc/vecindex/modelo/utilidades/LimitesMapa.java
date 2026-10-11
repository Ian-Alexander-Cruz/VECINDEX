package com.ialexanderc.vecindex.modelo.utilidades;

import android.util.Log;

import androidx.annotation.Nullable;

import org.maplibre.android.geometry.LatLng;
import org.maplibre.android.geometry.LatLngBounds;
import org.maplibre.geojson.Feature;
import org.maplibre.geojson.FeatureCollection;
import org.maplibre.geojson.Geometry;
import org.maplibre.geojson.MultiPolygon;
import org.maplibre.geojson.Point;
import org.maplibre.geojson.Polygon;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class LimitesMapa {

    private static final List<Point> MUNDO = Arrays.asList(
            Point.fromLngLat(-180, -85), Point.fromLngLat(180, -85),
            Point.fromLngLat(180, 85), Point.fromLngLat(-180, 85),
            Point.fromLngLat(-180, -85));

    public final Feature mascara;
    public final LatLngBounds bounds;

    private LimitesMapa(Feature mascara, LatLngBounds bounds) {
        this.mascara = mascara;
        this.bounds = bounds;
    }

    @Nullable
    public static LimitesMapa desde(String geojson) {
        try {
            List<List<Point>> anillos = new ArrayList<>();
            anillos.add(MUNDO);
            LatLngBounds.Builder caja = new LatLngBounds.Builder();

            for (Polygon poligono : poligonos(geojson)) {
                List<Point> exterior = poligono.coordinates().get(0);
                anillos.add(exterior);
                for (Point p : exterior) {
                    caja.include(new LatLng(p.latitude(), p.longitude()));
                }
            }
            if (anillos.size() < 2) return null;

            return new LimitesMapa(Feature.fromGeometry(Polygon.fromLngLats(anillos)), caja.build());
        } catch (RuntimeException e) {
            Log.e("LimitesMapa", "GeoJSON inválido", e);
            return null;
        }
    }

    private static List<Polygon> poligonos(String geojson) {
        List<Polygon> resultado = new ArrayList<>();
        List<Feature> features = FeatureCollection.fromJson(geojson).features();
        if (features == null) return resultado;

        for (Feature f : features) {
            Geometry g = f.geometry();
            if (g instanceof Polygon) resultado.add((Polygon) g);
            else if (g instanceof MultiPolygon) resultado.addAll(((MultiPolygon) g).polygons());
        }
        return resultado;
    }
}