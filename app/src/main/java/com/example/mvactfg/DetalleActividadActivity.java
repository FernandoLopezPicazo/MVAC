package com.example.mvactfg;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.mvactfg.database.DatabaseHelper;
import com.example.mvactfg.model.Actividad;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.PolylineOptions;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DetalleActividadActivity extends AppCompatActivity implements OnMapReadyCallback {

    private Actividad actividad;
    private List<LatLng> puntosGps = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle_actividad);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(sb.left, sb.top, sb.right, sb.bottom);
            return insets;
        });

        int id = getIntent().getIntExtra("actividad_id", -1);
        actividad = DatabaseHelper.getInstance(this).getActividadById(id);
        if (actividad == null) { finish(); return; }

        // Parsear puntos antes de que el mapa esté listo
        puntosGps = parsearPuntosGps(actividad.getPuntosGps());

        rellenarDatos();
        configurarMapa();
    }

    private void rellenarDatos() {
        ((TextView) findViewById(R.id.txtDetalleNombre)).setText(actividad.getNombre());
        ((TextView) findViewById(R.id.txtDetalleFecha)).setText(actividad.getFecha());
        ((TextView) findViewById(R.id.txtDetallePasos)).setText(String.valueOf(actividad.getPasos()));
        ((TextView) findViewById(R.id.txtDetalleDistancia))
            .setText(String.format(Locale.getDefault(), "%.2f", actividad.getDistanciaKm()));
        ((TextView) findViewById(R.id.txtDetalleDesnivel))
            .setText(String.format(Locale.getDefault(), "%.0f", actividad.getDesnivel()));
        ((TextView) findViewById(R.id.txtDetalleCalorias))
            .setText(String.format(Locale.getDefault(), "%.0f", actividad.getCalorias()));
        ((TextView) findViewById(R.id.txtDetalleVelocidad))
            .setText(String.format(Locale.getDefault(), "%.1f", actividad.getVelocidadMedia()));

        int t = actividad.getTiempoSegundos();
        int h = t / 3600, m = (t % 3600) / 60, s = t % 60;
        ((TextView) findViewById(R.id.txtDetalleTiempo)).setText(h > 0
            ? String.format(Locale.getDefault(), "%d:%02d:%02d", h, m, s)
            : String.format(Locale.getDefault(), "%02d:%02d", m, s));
    }

    private void configurarMapa() {
        View contenedorMapa = findViewById(R.id.contenedorMapa);
        TextView txtSinGps  = findViewById(R.id.txtSinGps);

        if (puntosGps.isEmpty()) {
            // Ocultar mapa y mostrar mensaje
            contenedorMapa.setVisibility(View.GONE);
            txtSinGps.setVisibility(View.VISIBLE);
            return;
        }

        contenedorMapa.setVisibility(View.VISIBLE);
        txtSinGps.setVisibility(View.GONE);

        SupportMapFragment mapFragment = (SupportMapFragment)
                getSupportFragmentManager().findFragmentById(R.id.mapaRecorrido);
        if (mapFragment != null) mapFragment.getMapAsync(this);
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        if (puntosGps.isEmpty()) return;

        // Polilínea azul MVAC
        googleMap.addPolyline(new PolylineOptions()
                .addAll(puntosGps)
                .color(0xFF1E88E5)
                .width(10f));

        // Marcadores inicio y fin
        googleMap.addMarker(new MarkerOptions()
                .position(puntosGps.get(0)).title("Inicio"));
        googleMap.addMarker(new MarkerOptions()
                .position(puntosGps.get(puntosGps.size() - 1)).title("Fin"));

        // Construir bounds con todos los puntos
        LatLngBounds.Builder boundsBuilder = new LatLngBounds.Builder();
        for (LatLng p : puntosGps) boundsBuilder.include(p);
        final LatLngBounds bounds = boundsBuilder.build();

        // Esperar a que el mapa esté completamente renderizado antes de mover la cámara
        // Esto evita el fallo silencioso de newLatLngBounds cuando el layout no está listo
        googleMap.setOnMapLoadedCallback(() -> {
            try {
                googleMap.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, 80));
            } catch (Exception e) {
                // Fallback: centrar en el punto medio con zoom fijo
                googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(
                        puntosGps.get(puntosGps.size() / 2), 15f));
            }
        });
    }

    private List<LatLng> parsearPuntosGps(String json) {
        List<LatLng> puntos = new ArrayList<>();
        if (json == null || json.isEmpty()) return puntos;
        try {
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                puntos.add(new LatLng(o.getDouble("lat"), o.getDouble("lng")));
            }
        } catch (Exception ignored) {}
        return puntos;
    }
}
