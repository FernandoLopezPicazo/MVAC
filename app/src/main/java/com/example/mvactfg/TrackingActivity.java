package com.example.mvactfg;

import android.Manifest;
import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.view.animation.Animation;
import android.view.animation.RotateAnimation;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.mvactfg.database.DatabaseHelper;
import com.example.mvactfg.misiones.CardinalTracker;
import com.example.mvactfg.misiones.GestorMisiones;
import com.example.mvactfg.model.Actividad;
import com.example.mvactfg.model.PuntoInteres;
import com.example.mvactfg.notificaciones.NotificacionMisiones;
import com.example.mvactfg.model.Mision;
import com.example.mvactfg.model.SesionCaminata;
import com.example.mvactfg.model.User;
import com.example.mvactfg.tracking.TrackingService;
import com.example.mvactfg.util.DialogoXP;
import com.example.mvactfg.util.LogicaNegocio;
import com.example.mvactfg.util.NavBarHelper;
import com.example.mvactfg.util.NivelCalculator;
import com.example.mvactfg.util.OrientacionSensor;
import com.google.android.material.button.MaterialButton;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TrackingActivity extends AppCompatActivity
        implements TrackingService.TrackingListener {

    // Vistas
    private TextView       txtCronometro, txtTrackPasos, txtTrackDistancia;
    private TextView       txtTrackVelocidad, txtTrackRitmo, txtTrackDesnivel, txtTrackCalorias;
    private ImageView      imagenBrujula;
    private TextView       txtDireccion;
    private MaterialButton btnIniciar, btnParar;

    // Servicio
    private TrackingService trackingService;
    private boolean         servicioVinculado = false;

    // Datos
    private DatabaseHelper dbHelper;
    private int            userId = -1;

    // Brújula
    private OrientacionSensor orientacionSensor;
    private float             azimuthAnterior = 0f;
    private float             azimuthParaCardinal = 0f; // último azimuth para el tick cardinal

    // Misión cardinal
    private CardinalTracker cardinalTracker;
    private int             pasosAnteriorCardinal = 0;
    private int             misionCardinalId      = -1;
    private boolean         progresoCardinalSucio = false; // true = hay cambios sin guardar

    // Tick del cardinal cada 2 segundos (no en cada callback del sensor)
    private final Handler  cardinalHandler  = new Handler(Looper.getMainLooper());
    private final Runnable cardinalRunnable = new Runnable() {
        @Override public void run() {
            tickCardinal();
            cardinalHandler.postDelayed(this, 2000);
        }
    };

    // Permisos
    private final ActivityResultLauncher<String[]> permLauncher =
        registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), perms -> {
            boolean act = Boolean.TRUE.equals(perms.get(Manifest.permission.ACTIVITY_RECOGNITION));
            if (act) arrancarServicio();
            else Toast.makeText(this,
                "Se necesita permiso de actividad física", Toast.LENGTH_LONG).show();
        });

    private final ServiceConnection conexion = new ServiceConnection() {
        @Override public void onServiceConnected(ComponentName name, IBinder binder) {
            trackingService = ((TrackingService.TrackingBinder) binder).getService();
            servicioVinculado = true;
            User u = dbHelper.getUserById(userId);
            trackingService.setUserId(userId);
            if (u != null) trackingService.setDatosUsuario(u.getPesoEfectivo(), u.getAltura());
            trackingService.setListener(TrackingActivity.this);
            if (trackingService.isActiva()) {
                btnIniciar.setEnabled(false);
                btnParar.setEnabled(true);
                actualizarUI(trackingService.getSesion());
            }
        }
        @Override public void onServiceDisconnected(ComponentName name) {
            servicioVinculado = false;
        }
    };

    // Ciclo de vida

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tracking);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(sb.left, sb.top, sb.right, sb.bottom);
            return insets;
        });

        dbHelper = DatabaseHelper.getInstance(this);
        SharedPreferences prefs = getSharedPreferences("mvac_session", MODE_PRIVATE);
        userId = prefs.getInt("user_id", -1);

        bindViews();
        NavBarHelper.setup(this, NavBarHelper.NAV_RECORRIDO);
        iniciarBrujula();
        iniciarCardinalTracker();

        btnIniciar.setOnClickListener(v -> pedirPermisosYArrancar());
        btnParar.setOnClickListener(v -> confirmarFinalizar());
    }

    @Override protected void onStart() {
        super.onStart();
        bindService(new Intent(this, TrackingService.class), conexion, BIND_AUTO_CREATE);
    }

    @Override protected void onResume() {
        super.onResume();
        orientacionSensor.iniciar();
        if (cardinalTracker != null) cardinalHandler.postDelayed(cardinalRunnable, 2000);
    }

    @Override protected void onPause() {
        super.onPause();
        orientacionSensor.parar();
        cardinalHandler.removeCallbacks(cardinalRunnable);
        // Guardar progreso pendiente al salir
        if (progresoCardinalSucio) persistirCardinal();
    }

    @Override protected void onStop() {
        super.onStop();
        if (servicioVinculado) {
            if (trackingService != null) trackingService.setListener(null);
            unbindService(conexion);
            servicioVinculado = false;
        }
    }

    // Inicialización

    private void bindViews() {
        txtCronometro     = findViewById(R.id.txtCronometro);
        txtTrackPasos     = findViewById(R.id.txtTrackPasos);
        txtTrackDistancia = findViewById(R.id.txtTrackDistancia);
        txtTrackVelocidad = findViewById(R.id.txtTrackVelocidad);
        txtTrackRitmo     = findViewById(R.id.txtTrackRitmo);
        txtTrackDesnivel  = findViewById(R.id.txtTrackDesnivel);
        txtTrackCalorias  = findViewById(R.id.txtTrackCalorias);
        imagenBrujula     = findViewById(R.id.imgBrujula);
        txtDireccion      = findViewById(R.id.txtDireccion);
        btnIniciar        = findViewById(R.id.btnIniciar);
        btnParar          = findViewById(R.id.btnParar);
    }

    /** Solo actualiza la aguja visual y guarda el azimuth*/
    private void iniciarBrujula() {
        orientacionSensor = new OrientacionSensor(this, azimuth -> {
            azimuthParaCardinal = azimuth;
            rotarBrujula(azimuth);
            String dir = OrientacionSensor.azimuthADireccion(azimuth);
            txtDireccion.setText(OrientacionSensor.nombreDireccion(dir));
        });
    }

    private void rotarBrujula(float azimuth) {
        if (imagenBrujula == null) return;
        RotateAnimation anim = new RotateAnimation(
            -azimuthAnterior, -azimuth,
            Animation.RELATIVE_TO_SELF, 0.5f,
            Animation.RELATIVE_TO_SELF, 0.5f);
        anim.setDuration(150);
        anim.setFillAfter(true);
        imagenBrujula.startAnimation(anim);
        azimuthAnterior = azimuth;
    }

    private void iniciarCardinalTracker() {
        try {
            String fecha  = GestorMisiones.getFechaHoy();
            String semana = GestorMisiones.getSemanaActual();
            List<Mision> misiones = dbHelper.getMisionesHoy(userId, fecha, semana);
            for (Mision m : misiones) {
                if (Mision.TIPO_CARDINAL.equals(m.getTipo()) && !m.isCompletada()) {
                    cardinalTracker  = new CardinalTracker(m.getDatosExtra());
                    misionCardinalId = m.getId();
                    break;
                }
            }
        } catch (Exception e) {
            android.util.Log.w("MVAC", "No se pudo cargar misión cardinal: " + e.getMessage());
        }
    }

    // Tick del cardinal

    private void tickCardinal() {
        if (cardinalTracker == null || trackingService == null
                || !trackingService.isActiva()) return;

        int pasosActuales = trackingService.getSesion().getPasos();
        int pasosNuevos   = Math.max(0, pasosActuales - pasosAnteriorCardinal);
        pasosAnteriorCardinal = pasosActuales;

        if (pasosNuevos == 0) return; // sin movimiento, nada que hacer

        boolean tramoCompletado = cardinalTracker.tick(pasosNuevos, azimuthParaCardinal);

        // Marcar como sucio para persistir en el próximo onPause o al finalizar
        progresoCardinalSucio = true;

        // Si se completó un tramo, persistir y notificar
        if (tramoCompletado) {
            persistirCardinal();
            // Notificación de tramo completado
            int completados = cardinalTracker.tramosCompletados();
            int total       = cardinalTracker.totalTramos();
            String siguienteDir = completados < total
                ? OrientacionSensor.nombreDireccion(cardinalTracker.getDirTramoActual())
                : "";
            NotificacionMisiones.mostrarTramoCardinalCompletado(
                this, completados, total, siguienteDir);
        }
    }

    private void persistirCardinal() {
        if (cardinalTracker == null || misionCardinalId == -1) return;
        boolean completadaAhora = cardinalTracker.misionCompletada();
        String estado = completadaAhora ? Mision.ESTADO_COMPLETADA : Mision.ESTADO_ACTIVA;

        // Recuperar la misión para saber si ya estaba completada antes
        String fecha  = GestorMisiones.getFechaHoy();
        String semana = GestorMisiones.getSemanaActual();
        java.util.List<Mision> misiones = dbHelper.getMisionesHoy(userId, fecha, semana);
        Mision misionCardinal = null;
        for (Mision m : misiones) {
            if (m.getId() == misionCardinalId) { misionCardinal = m; break; }
        }

        boolean yaEstabaCompletada = misionCardinal != null && misionCardinal.isCompletada();

        dbHelper.actualizarProgresoMisionConExtra(
            misionCardinalId,
            cardinalTracker.tramosCompletados(),
            estado,
            cardinalTracker.getDatosExtraActualizados());
        progresoCardinalSucio = false;

        // Dar XP y monedas solo la primera vez que se completa
        if (completadaAhora && !yaEstabaCompletada && misionCardinal != null) {
            LogicaNegocio.procesarMisionCompletada(this, userId, misionCardinal.getXpRecompensa());
            dbHelper.sumarMonedas(userId, 30); // semanal = 30 monedas
        }
    }

    // Permisos y arranque

    private void pedirPermisosYArrancar() {
        boolean act = ContextCompat.checkSelfPermission(this,
            Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED;
        boolean loc = ContextCompat.checkSelfPermission(this,
            Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        if (act && loc) arrancarServicio();
        else permLauncher.launch(new String[]{
            Manifest.permission.ACTIVITY_RECOGNITION,
            Manifest.permission.ACCESS_FINE_LOCATION});
    }

    private void arrancarServicio() {
        ContextCompat.startForegroundService(this, new Intent(this, TrackingService.class));
        if (servicioVinculado && trackingService != null) {
            try {
                trackingService.iniciarSesion();
                pasosAnteriorCardinal = 0;
                btnIniciar.setEnabled(false);
                btnParar.setEnabled(true);
            } catch (Exception e) {
                android.util.Log.e("MVAC", "Error al iniciar sesión: " + e.getMessage());
            }
        } else {
            // El servicio aún no está vinculado — reintentarlo cuando se vincule
            bindService(new Intent(this, TrackingService.class), new android.content.ServiceConnection() {
                @Override public void onServiceConnected(android.content.ComponentName name, android.os.IBinder binder) {
                    trackingService = ((TrackingService.TrackingBinder) binder).getService();
                    trackingService.setUserId(userId);
                    android.app.Application app = getApplication();
                    com.example.mvactfg.model.User u = dbHelper.getUserById(userId);
                    if (u != null) trackingService.setDatosUsuario(u.getPesoEfectivo(), u.getAltura());
                    trackingService.setListener(TrackingActivity.this);
                    trackingService.iniciarSesion();
                    pasosAnteriorCardinal = 0;
                    btnIniciar.setEnabled(false);
                    btnParar.setEnabled(true);
                }
                @Override public void onServiceDisconnected(android.content.ComponentName name) {}
            }, BIND_AUTO_CREATE);
        }
    }

    // Finalizar

    private void confirmarFinalizar() {
        new AlertDialog.Builder(this)
            .setTitle("Finalizar caminata")
            .setMessage("¿Quieres terminar la sesión y guardar los datos?")
            .setPositiveButton("Finalizar", (d, w) -> finalizarSesion())
            .setNegativeButton("Continuar", null)
            .show();
    }

    private void finalizarSesion() {
        if (!servicioVinculado || trackingService == null) return;

        // Último tick del cardinal
        tickCardinal();
        if (progresoCardinalSucio) persistirCardinal();
        cardinalHandler.removeCallbacks(cardinalRunnable);

        // Copia defensiva de puntos GPS antes de parar el servicio
        SesionCaminata sesion = trackingService.getSesion();
        List<SesionCaminata.PuntoGPS> puntosGps = new ArrayList<>(sesion.getRecorrido());

        trackingService.pararSesion();
        stopService(new Intent(this, TrackingService.class));

        String hoy = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        int numActividad = dbHelper.contarActividadesFecha(userId, hoy) + 1;
        String nombreActividad = "Actividad" + numActividad + "_" + hoy;
        String puntosJson = serializarGps(puntosGps);

        // Velocidad media = distancia / tiempo en horas
        double velocidadMediaReal = sesion.getTiempoSegundos() > 0
            ? sesion.getDistanciaKm() / (sesion.getTiempoSegundos() / 3600.0)
            : 0;

        Actividad actividad = new Actividad(
            userId, nombreActividad, hoy,
            sesion.getPasos(), sesion.getDistanciaKm(), sesion.getDesnivel(),
            velocidadMediaReal, sesion.getCalorias(),
            sesion.getTiempoSegundos(), puntosJson);
        dbHelper.guardarActividad(actividad);

        dbHelper.acumularResumenDiario(userId, hoy,
            sesion.getPasos(), sesion.getDistanciaKm(), sesion.getDesnivel(),
            sesion.getCalorias(), sesion.getTiempoSegundos(), sesion.getVelocidadMedia());

        List<Mision> misionesCompletadas =
            GestorMisiones.actualizarProgreso(this, userId, sesion);

        // Notificación agrupada si hay misiones completadas
        if (!misionesCompletadas.isEmpty()) {
            NotificacionMisiones.mostrarMisionesCompletadas(this, misionesCompletadas);
        }

        // XP de misiones ya fue dado en el momento de completarse (GestorMisiones/cardinal/POI)
        // Aquí solo procesamos el XP de la actividad física (calorías)
        NivelCalculator.ResultadoXP resultadoXP =
            LogicaNegocio.procesarFinActividad(this, userId, sesion.getCalorias());

        DialogoXP.mostrar(this, resultadoXP, () -> finish());
    }

    private String serializarGps(List<SesionCaminata.PuntoGPS> puntos) {
        JSONArray arr = new JSONArray();
        try {
            for (SesionCaminata.PuntoGPS p : puntos) {
                JSONObject obj = new JSONObject();
                obj.put("lat", p.lat); obj.put("lng", p.lng); obj.put("alt", p.alt);
                arr.put(obj);
            }
        } catch (Exception ignored) {}
        return arr.toString();
    }

    // Callback del servicio

    @Override
    public void onPoiAlcanzado(PuntoInteres poi, boolean eraMision) {
        // Mostrar popup en la UI con la info del POI
        runOnUiThread(() -> mostrarPopupPOI(poi, eraMision));
    }

    @Override public void onActualizado(SesionCaminata sesion) {
        runOnUiThread(() -> actualizarUI(sesion));
    }

    private void mostrarPopupPOI(PuntoInteres poi, boolean eraMision) {
        String titulo = poi.getEmoji() + " " + poi.getNombre();
        String tipo   = "Tipo: " + poi.getTipo().charAt(0)
            + poi.getTipo().substring(1).toLowerCase();
        String msg    = tipo + "\n\n" + poi.getDescripcion()
            + (eraMision ? "\n\n✅ ¡Misión completada!" : "");

        new AlertDialog.Builder(this)
            .setTitle(titulo)
            .setMessage(msg)
            .setPositiveButton("¡Genial!", null)
            .show();
    }

    private void actualizarUI(SesionCaminata s) {
        int t = s.getTiempoSegundos();
        int h = t / 3600, m = (t % 3600) / 60, sec = t % 60;
        txtCronometro.setText(h > 0
            ? String.format(Locale.getDefault(), "%d:%02d:%02d", h, m, sec)
            : String.format(Locale.getDefault(), "%02d:%02d", m, sec));

        txtTrackPasos.setText(String.valueOf(s.getPasos()));
        txtTrackDistancia.setText(String.format(Locale.getDefault(), "%.2f", s.getDistanciaKm()));
        txtTrackVelocidad.setText(String.format(Locale.getDefault(), "%.1f", s.getVelocidadActual()));
        txtTrackDesnivel.setText(String.format(Locale.getDefault(), "%.0f", s.getDesnivel()));
        txtTrackCalorias.setText(String.format(Locale.getDefault(), "%.0f", s.getCalorias()));

        double velMedia = s.getVelocidadMedia();
        txtTrackRitmo.setText(velMedia > 0.1
            ? String.format(Locale.getDefault(), "%.1f", velMedia) : "--");
    }
}
