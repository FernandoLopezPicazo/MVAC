package com.example.mvactfg.tracking;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.location.Location;
import android.os.Binder;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;

import androidx.core.app.NotificationCompat;

import com.example.mvactfg.TrackingActivity;
import com.example.mvactfg.database.DatabaseHelper;
import com.example.mvactfg.misiones.GestorMisiones;
import com.example.mvactfg.model.Mision;
import com.example.mvactfg.model.PuntoInteres;
import com.example.mvactfg.model.SesionCaminata;
import com.example.mvactfg.util.LogicaNegocio;
import com.example.mvactfg.util.NivelCalculator;
import com.example.mvactfg.util.ElevationApiClient;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

import org.json.JSONObject;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class TrackingService extends Service implements SensorEventListener {

    private static final String CHANNEL_ID  = "mvac_tracking_channel";
    private static final int    NOTIF_ID    = 3001;
    private static final int    NOTIF_POI_ID = 3002;

    private final IBinder binder = new TrackingBinder();
    public class TrackingBinder extends Binder {
        public TrackingService getService() { return TrackingService.this; }
    }

    private final SesionCaminata sesion = new SesionCaminata();
    private boolean activa        = false;
    private double  pesoUsuario   = 70.0;
    private int     alturaUsuario = 0;
    private int     userId        = -1;

    // Solo sensor de pasos — barómetro eliminado
    private SensorManager sensorManager;
    private Sensor        sensorPasos;
    private int           pasosAlIniciar = -1;

    // GPS para recorrido + desnivel + POIs
    private FusedLocationProviderClient fusedClient;
    private LocationCallback            locationCallback;

    // POIs ya notificados en esta sesión
    private final Set<Integer> poisNotificados = new HashSet<>();

    // Misión POI activa
    private int misionPoiId   = -1;
    private int poiObjetivoId = -1;

    // Cronómetro
    private final Handler  handler      = new Handler(Looper.getMainLooper());
    private final Runnable tickRunnable = new Runnable() {
        @Override public void run() {
            if (!activa) return;
            sesion.tickSegundo(sesion.getPasos(), pesoUsuario);
            notificarListener();
            if (sesion.getTiempoSegundos() % 5 == 0) actualizarNotificacion();
            handler.postDelayed(this, 1000);
        }
    };

    public interface TrackingListener {
        void onActualizado(SesionCaminata sesion);
        void onPoiAlcanzado(PuntoInteres poi, boolean eraMision);
    }
    private TrackingListener listener;

    public void setListener(TrackingListener l)           { this.listener = l; }
    public SesionCaminata getSesion()                     { return sesion; }
    public boolean isActiva()                             { return activa; }
    public void setUserId(int id)                         { this.userId = id; }

    public void setDatosUsuario(double peso, int altura) {
        this.pesoUsuario   = peso > 0 ? peso : 70.0;
        this.alturaUsuario = altura;
        sesion.configurarZancada(altura);
    }

    @Override public void onCreate() {
        super.onCreate();
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        sensorPasos   = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);
        fusedClient   = LocationServices.getFusedLocationProviderClient(this);
        crearCanal();
    }

    @Override public IBinder onBind(Intent intent) { return binder; }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        startForeground(NOTIF_ID, construirNotif("Caminata en curso..."));
        return START_STICKY;
    }

    @Override public void onDestroy() { pararSesion(); super.onDestroy(); }

    // ── Control de sesión ─────────────────────────────────────────────────────

    public void iniciarSesion() {
        if (activa) return;
        activa = true;
        sesion.reset();
        sesion.configurarZancada(alturaUsuario);
        pasosAlIniciar = -1;
        poisNotificados.clear();
        cargarMisionPoi();

        if (sensorPasos != null)
            sensorManager.registerListener(this, sensorPasos, SensorManager.SENSOR_DELAY_NORMAL);

        ElevationApiClient.reset(); // resetear control de distancia para nueva caminata
        iniciarGps();
        handler.postDelayed(tickRunnable, 1000);
    }

    public void pararSesion() {
        if (!activa) return;
        activa = false;
        handler.removeCallbacks(tickRunnable);
        sensorManager.unregisterListener(this);
        detenerGps();
    }

    // ── Misión POI ────────────────────────────────────────────────────────────

    private void cargarMisionPoi() {
        if (userId == -1) return;
        String fecha  = GestorMisiones.getFechaHoy();
        String semana = GestorMisiones.getSemanaActual();
        List<Mision> misiones = DatabaseHelper.getInstance(this)
            .getMisionesHoy(userId, fecha, semana);
        for (Mision m : misiones) {
            if (Mision.TIPO_POI.equals(m.getTipo()) && !m.isCompletada()) {
                misionPoiId = m.getId();
                try {
                    JSONObject extra = new JSONObject(m.getDatosExtra());
                    poiObjetivoId = extra.getInt("poiId");
                } catch (Exception ignored) {}
                break;
            }
        }
    }

    // ── Sensor de pasos ───────────────────────────────────────────────────────

    @Override public void onSensorChanged(SensorEvent event) {
        if (!activa) return;
        if (event.sensor.getType() == Sensor.TYPE_STEP_COUNTER) {
            int total = (int) event.values[0];
            if (pasosAlIniciar == -1) pasosAlIniciar = total;
            sesion.actualizarPasos(total - pasosAlIniciar);
            notificarListener();
        }
    }

    @Override public void onAccuracyChanged(Sensor s, int a) {}

    // ── GPS: recorrido + desnivel + POIs ──────────────────────────────────────

    private void iniciarGps() {
        LocationRequest req = new LocationRequest.Builder(
                Priority.PRIORITY_HIGH_ACCURACY, 5_000L)
                .setMinUpdateDistanceMeters(5f)
                .build();

        locationCallback = new LocationCallback() {
            @Override public void onLocationResult(LocationResult result) {
                if (result == null || !activa) return;
                Location loc = result.getLastLocation();
                if (loc == null || loc.getAccuracy() > 50f) return;

                // Guardar punto para el mapa
                sesion.addPuntoGPS(new SesionCaminata.PuntoGPS(
                    loc.getLatitude(), loc.getLongitude(),
                    loc.hasAltitude() ? loc.getAltitude() : 0,
                    System.currentTimeMillis()));

                // Actualizar desnivel via Elevation API
                // Fallback automático a loc.getAltitude() si no hay red o API key
                final double pLat = loc.getLatitude();
                final double pLng = loc.getLongitude();
                final double altGps = loc.hasAltitude() ? loc.getAltitude() : 0;
                final float precGps;
                if (Build.VERSION.SDK_INT >= 26 && loc.hasVerticalAccuracy())
                    precGps = loc.getVerticalAccuracyMeters();
                else
                    precGps = 0f;

                String apiKey = obtenerApiKey();
                if (apiKey != null) {
                    ElevationApiClient.getElevacion(pLat, pLng, apiKey, elevacion -> {
                        // Comprobar que el servicio sigue activo Y sesion no es null
                        if (!activa || sesion == null) return;
                        try {
                            if (elevacion != null) {
                                sesion.actualizarAltitudGPS(elevacion, 1f);
                            } else {
                                // Fallback: GPS del dispositivo si falla la API
                                if (altGps != 0) sesion.actualizarAltitudGPS(altGps, precGps);
                            }
                            notificarListener();
                        } catch (Exception e) {
                            android.util.Log.e("TrackingService",
                                "Error en callback Elevation: " + e.getMessage());
                        }
                    });
                } else {
                    // Sin internet o clave api usa GPS directamente
                    if (altGps != 0) sesion.actualizarAltitudGPS(altGps, precGps);
                }

                // Comprobar POIs
                comprobarPOIs(loc.getLatitude(), loc.getLongitude());
            }
        };

        try {
            fusedClient.requestLocationUpdates(req, locationCallback, Looper.getMainLooper());
        } catch (SecurityException ignored) {}
    }

    private void detenerGps() {
        if (fusedClient != null && locationCallback != null)
            fusedClient.removeLocationUpdates(locationCallback);
    }

    // ── Detección de POIs ─────────────────────────────────────────────────────

    private void comprobarPOIs(double lat, double lng) {
        if (userId == -1) return;
        List<PuntoInteres> pois;
        try {
            pois = DatabaseHelper.getInstance(this).getTodosPOI();
        } catch (Exception e) { return; }

        for (PuntoInteres poi : pois) {
            if (poisNotificados.contains(poi.getId())) continue;

            float[] dist = new float[1];
            Location.distanceBetween(lat, lng, poi.getLatitud(), poi.getLongitud(), dist);

            if (dist[0] <= PuntoInteres.RADIO_METROS) {
                poisNotificados.add(poi.getId());
                boolean eraMision = (poi.getId() == poiObjetivoId);

                if (eraMision && misionPoiId != -1) {
                    DatabaseHelper db = DatabaseHelper.getInstance(this);
                    db.actualizarProgresoMision(misionPoiId, 1, Mision.ESTADO_COMPLETADA);
                    LogicaNegocio.procesarMisionCompletada(this, userId,
                        NivelCalculator.XP_MISION_DIFICIL);
                    db.sumarMonedas(userId, 30);
                }

                mostrarNotificacionPOI(poi);
                if (listener != null) listener.onPoiAlcanzado(poi, eraMision);
            }
        }
    }

    private void mostrarNotificacionPOI(PuntoInteres poi) {
        String titulo = poi.getEmoji() + " " + poi.getNombre();
        String texto  = poi.getDescripcion().length() > 80
            ? poi.getDescripcion().substring(0, 80) + "..."
            : poi.getDescripcion();

        Intent i = new Intent(this, TrackingActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent pi = PendingIntent.getActivity(this, poi.getId(), i,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Notification notif = new NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_mapmode)
            .setContentTitle(titulo)
            .setContentText(texto)
            .setStyle(new NotificationCompat.BigTextStyle().bigText(poi.getDescripcion()))
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build();

        ((NotificationManager) getSystemService(NOTIFICATION_SERVICE))
            .notify(NOTIF_POI_ID + poi.getId(), notif);
    }

    // Notificación foreground

    private void crearCanal() {
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (nm.getNotificationChannel(CHANNEL_ID) == null) {
            NotificationChannel ch = new NotificationChannel(
                CHANNEL_ID, "Tracking MVAC", NotificationManager.IMPORTANCE_LOW);
            nm.createNotificationChannel(ch);
        }
    }

    private Notification construirNotif(String texto) {
        Intent i = new Intent(this, TrackingActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent pi = PendingIntent.getActivity(this, 0, i,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        return new NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentTitle("MVAC — Caminata activa")
            .setContentText(texto)
            .setContentIntent(pi)
            .setOngoing(true)
            .build();
    }

    private void actualizarNotificacion() {
        int t = sesion.getTiempoSegundos();
        String txt = String.format(java.util.Locale.getDefault(),
            "%d pasos · %.2f km · %02d:%02d",
            sesion.getPasos(), sesion.getDistanciaKm(), t / 60, t % 60);
        ((NotificationManager) getSystemService(NOTIFICATION_SERVICE))
            .notify(NOTIF_ID, construirNotif(txt));
    }

    private void notificarListener() {
        if (listener != null) listener.onActualizado(sesion);
    }

    /** Lee la API key de Google Maps del AndroidManifest. */
    private String obtenerApiKey() {
        try {
            android.content.pm.ApplicationInfo ai = getPackageManager()
                .getApplicationInfo(getPackageName(),
                    android.content.pm.PackageManager.GET_META_DATA);
            if (ai == null || ai.metaData == null) {
                android.util.Log.w("TrackingService", "metaData null en AndroidManifest");
                return null;
            }
            String key = ai.metaData.getString("com.google.android.geo.API_KEY", "");
            if (key.isEmpty() || key.equals("YOUR_MAPS_API_KEY")) {
                android.util.Log.w("TrackingService", "API key no configurada en Manifest");
                return null;
            }
            android.util.Log.d("TrackingService", "API key obtenida correctamente");
            return key;
        } catch (Exception e) {
            android.util.Log.e("TrackingService", "Error leyendo API key: " + e.getMessage());
            return null;
        }
    }

}