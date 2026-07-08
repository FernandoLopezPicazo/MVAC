package com.example.mvactfg.util;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Cliente para la Google Maps Elevation API.
 *
 * Consulta la elevación real de un punto geográfico en el servidor de Google.
 * ~1-2 metros
 *
 * Misma API key que Maps SDK si activas "Elevation API"
 *
 * Se optimiza para no pedir elevación en cada punto GPS sino solo cuando
 * el usuario se ha movido más de MIN_DISTANCIA_METROS respecto al último
 * punto consultado, reduciendo las peticiones a ~50 por caminata de 30min.
 */
public class ElevationApiClient {

    private static final String TAG     = "ElevationApiClient";
    private static final String URL_BASE =
        "https://maps.googleapis.com/maps/api/elevation/json?locations=%.6f,%.6f&key=%s";

    // Solo consultar si el usuario se movió más de 10 metros desde la última consulta
    private static final float MIN_DISTANCIA_METROS = 10f;

    // Pool de 1 hilo — evita peticiones simultáneas que saturarían la red
    private static final ExecutorService executor = Executors.newSingleThreadExecutor();

    // Lazy: se crea en el momento de uso, no al cargar la clase
    private static Handler getMainHandler() {
        return new Handler(Looper.getMainLooper());
    }

    // Último punto consultado (para calcular si ha movido suficiente)
    private static double ultimaLatConsultada = Double.NaN;
    private static double ultimaLngConsultada = Double.NaN;

    public interface ElevacionCallback {
        /** Llamado en el hilo principal. elevacionMetros es null si hubo error. */
        void onResultado(Double elevacionMetros);
    }

    /**
     * Solicita la elevación de (lat, lng) solo si el usuario se movió
     * más de MIN_DISTANCIA_METROS desde la última consulta.
     *
     * lat      Latitud del punto
     * lng      Longitud del punto
     * apiKey   Clave de la API de Google Maps (la del Manifest)
     * callback Resultado en el hilo principal
     */
    public static void getElevacion(double lat, double lng,
                                    String apiKey,
                                    ElevacionCallback callback) {

        // Comprobar si ha movido lo suficiente para una nueva petición
        if (!Double.isNaN(ultimaLatConsultada)) {
            float[] resultado = new float[1];
            android.location.Location.distanceBetween(
                ultimaLatConsultada, ultimaLngConsultada, lat, lng, resultado);
            if (resultado[0] < MIN_DISTANCIA_METROS) {
                // No se ha movido suficiente, no hacer petición, el callback no se llama
                return;
            }
        }

        // Actualizar última posición consultada
        ultimaLatConsultada = lat;
        ultimaLngConsultada = lng;

        executor.execute(() -> {
            Double elevacion = null;
            try {
                String urlStr = String.format(Locale.US, URL_BASE, lat, lng, "***KEY***");
                Log.d(TAG, "Consultando elevación en: " + urlStr);
                urlStr = String.format(Locale.US, URL_BASE, lat, lng, apiKey);
                HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(6000);
                conn.setReadTimeout(6000);

                int code = conn.getResponseCode();
                if (code == 200) {
                    BufferedReader br = new BufferedReader(
                        new InputStreamReader(conn.getInputStream()));
                    StringBuilder sb = new StringBuilder();
                    String linea;
                    while ((linea = br.readLine()) != null) sb.append(linea);
                    br.close();

                    JSONObject json    = new JSONObject(sb.toString());
                    String     status  = json.optString("status", "ERROR");

                    if ("OK".equals(status)) {
                        JSONArray results = json.getJSONArray("results");
                        if (results.length() > 0) {
                            elevacion = results.getJSONObject(0).getDouble("elevation");
                            Log.d(TAG, String.format(Locale.US,
                                "Elevación (%.5f, %.5f) = %.2fm", lat, lng, elevacion));
                        }
                    } else {
                        Log.w(TAG, "Elevation API status: " + status);
                    }
                } else {
                    Log.w(TAG, "HTTP " + code + " consultando Elevation API");
                }
                conn.disconnect();

            } catch (Exception e) {
                Log.e(TAG, "Error Elevation API: " + e.getMessage());
            }

            final Double res = elevacion;
            getMainHandler().post(() -> callback.onResultado(res));
        });
    }

    /** Resetea el control de distancia (llamar al iniciar cada nueva caminata). */
    public static void reset() {
        ultimaLatConsultada = Double.NaN;
        ultimaLngConsultada = Double.NaN;
    }
}
