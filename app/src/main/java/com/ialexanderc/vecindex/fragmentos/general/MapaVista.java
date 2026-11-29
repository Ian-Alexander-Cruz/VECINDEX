package com.ialexanderc.vecindex.fragmentos.general;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;


import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.databinding.FragmentMapaVistaBinding;
import com.ialexanderc.vecindex.fragmentos.habitante.CrearPeticionConMapa;
import com.ialexanderc.vecindex.modelo.general.Peticion;
import com.ialexanderc.vecindex.modelo.habitante.Representante;
import com.ialexanderc.vecindex.modelo.utilidades.Peticiones.PeticionesAdapter;
import com.ialexanderc.vecindex.viewmodels.HabitanteViewModel;

import org.jetbrains.annotations.NotNull;
import org.maplibre.android.annotations.Marker;
import org.maplibre.android.annotations.MarkerOptions;
import org.maplibre.android.MapLibre;
import org.maplibre.android.camera.CameraPosition;
import org.maplibre.android.geometry.LatLng;
import org.maplibre.android.geometry.LatLngBounds;
import org.maplibre.android.maps.MapLibreMap;
import org.maplibre.android.maps.MapLibreMapOptions;
import org.maplibre.android.maps.MapView;
import org.maplibre.android.maps.OnMapReadyCallback;
import org.maplibre.android.style.layers.FillLayer;
import org.maplibre.android.style.layers.LineLayer;
import org.maplibre.android.style.layers.PropertyFactory;
import org.maplibre.android.style.sources.GeoJsonSource;
import org.maplibre.geojson.Feature;
import org.maplibre.geojson.GeoJson;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class MapaVista extends Fragment implements OnMapReadyCallback{
    FragmentMapaVistaBinding binding;
    private MapLibreMap mapa;
    private final Map<Marker, Peticion> peticionesPorMarcador = new HashMap<>();
    public MapaVista() { super(R.layout.fragment_mapa_vista); }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentMapaVistaBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // el marcador se agrega solo cuando el dialogo confirma que la peticion se creo
        getParentFragmentManager().setFragmentResultListener("peticion_creada", this, (clave, datos) -> {
            if (mapa == null) return;
            Peticion peticion = datos.getParcelable("peticion");
            if (peticion == null) return;

            LatLng punto = new LatLng(peticion.getLatitud(), peticion.getLongitud());
            Marker marcador = mapa.addMarker(new MarkerOptions().position(punto));
            peticionesPorMarcador.put(marcador, peticion);
        });

        binding.mapView.onCreate(savedInstanceState);
        binding.mapView.getMapAsync( this);
    }

    @Override
    public void onMapReady(@NotNull MapLibreMap mapLibreMap){

        mapa = mapLibreMap;

        // toque en el mapa: solo abre el dialogo de peticion cuando viene desde "Crear peticion"
        HabitanteViewModel vm = new ViewModelProvider(requireActivity()).get(HabitanteViewModel.class);
        mapa.addOnMapClickListener(punto -> {
            if (!Boolean.TRUE.equals(vm.getSeleccionarPunto().getValue())) return false;
            vm.setSeleccionarPunto(false);

            CrearPeticionConMapa dialogo = new CrearPeticionConMapa();
            Bundle args = new Bundle();
            args.putDouble("latitud", punto.getLatitude());
            args.putDouble("longitud", punto.getLongitude());
            dialogo.setArguments(args);
            dialogo.show(getParentFragmentManager(), "CrearPeticionConMapa");
            return true;
        });

        // al tocar un marcador se muestra el detalle de su peticion
        mapa.setOnMarkerClickListener(marcador -> {
            Peticion peticion = peticionesPorMarcador.get(marcador);
            if (peticion == null) return false;

            new AlertDialog.Builder(requireContext())
                    .setTitle(peticion.getTitulo())
                    .setMessage("Descripción: " + peticion.getDescripcion()
                            + "\n\nDirección: " + peticion.getUbicacion()
                            + "\n\nDetalles: " + peticion.getDetalleUbicacion())
                    .setPositiveButton("Cerrar", null)
                    .show();
            return true;
        });

        mapa.setStyle("https://tiles.openfreemap.org/styles/liberty", style -> {
            String jsonGeoJson = "{ \\\"type\\\":\\\"Feature\\\", \\\"properties\\\":{}, \"\n" +
                    "            + \"\\\"geometry\\\":{ \\\"type\\\":\\\"Polygon\\\", \\\"coordinates\\\":[[ \"\n" +
                    "            + \"[-77.05,-12.05],[-77.04,-12.05],[-77.04,-12.04],\"\n" +
                    "            + \"[-77.05,-12.04],[-77.05,-12.05] ]] } }";     //Aqui va el GeoJson que dio el admin
            Feature zona = Feature.fromJson("{\"type\":\"Feature\",\"properties\":{},\"geometry\":{\"type\":\"Polygon\",\"coordinates\":[[[-77.05,-12.05],[-77.04,-12.05],[-77.04,-12.04],[-77.05,-12.04],[-77.05,-12.05]]]}}");
            style.addSource(new GeoJsonSource("zona", zona));

            style.addLayer(new FillLayer("relleno", "zona")
                    .withProperties(
                            PropertyFactory.fillColor(Color.parseColor("#2B286D")),
                            PropertyFactory.fillOpacity(0.4f)));

            style.addLayer(new LineLayer("borde", "zona")
                    .withProperties(
                            PropertyFactory.lineColor(Color.RED),
                            PropertyFactory.lineWidth(2f)));

        });
        mapa.setCameraPosition(new CameraPosition.Builder()
                .target(new LatLng(-12.0464, -77.0428))   // Lima (de ejemplo); luego será la zona de la comunidad
                .zoom(12)
                .build());

        // Recuadro a partir de los vértices del GeoJSON (en lat/lon)
        LatLngBounds.Builder constructor = new LatLngBounds.Builder();
        constructor.include(new LatLng(-12.05, -77.05));
        constructor.include(new LatLng(-12.05, -77.04));
        constructor.include(new LatLng(-12.04, -77.04));
        constructor.include(new LatLng(-12.04, -77.05));
        LatLngBounds limites = constructor.build();

        // El mapa no se puede mover fuera del recuadro
        mapa.setLatLngBoundsForCameraTarget(limites);

        // Ajustar la cámara al recuadro cuando el MapView ya tenga tamaño
        binding.mapView.post(() -> {
            CameraPosition cam = mapa.getCameraForLatLngBounds(limites, new int[]{64, 64, 64, 64});
            if (cam != null) mapa.setCameraPosition(cam);
        });

    }
    @Override public void onStart()  { super.onStart();  binding.mapView.onStart(); }
    @Override public void onResume() { super.onResume(); binding.mapView.onResume(); }
    @Override public void onPause()  { super.onPause();  binding.mapView.onPause(); }
    @Override public void onStop()   { super.onStop();   binding.mapView.onStop(); }
    @Override public void onSaveInstanceState(@NonNull Bundle out) {
        super.onSaveInstanceState(out);
        binding.mapView.onSaveInstanceState(out);
    }
    @Override public void onDestroy()   { super.onDestroy();   binding.mapView.onDestroy(); }
    @Override public void onLowMemory() { super.onLowMemory(); binding.mapView.onLowMemory(); }



}