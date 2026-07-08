package com.example.mvactfg;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.mvactfg.database.DatabaseHelper;
import com.example.mvactfg.misiones.GestorMisiones;
import com.example.mvactfg.WrappedDialog;
import com.example.mvactfg.notificaciones.GestorRecordatorios;
import com.example.mvactfg.model.Actividad;
import com.example.mvactfg.model.ResumenDiario;
import com.example.mvactfg.model.User;
import com.example.mvactfg.notificaciones.NotificacionPerfilScheduler;
import com.example.mvactfg.util.NavBarHelper;
import com.example.mvactfg.util.NivelCalculator;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PantallaPrincipal extends AppCompatActivity {

    // Cabecera
    private TextView     txtBienvenido, txtFecha, txtNivel, txtXP;
    private ProgressBar  progressXP;
    private ImageButton  btnAjustes;

    //  Resumen del día
    private TextView txtPasos, txtDistancia, txtDesnivel;
    private TextView txtCalorias, txtVelocidad, txtTiempo;

    // Botón caminata
    private MaterialButton btnIniciarCaminata;

    //  Historial reciente
    private LinearLayout contenedorActividades;
    private TextView     txtSinActividadesHoy, txtVerTodas;

    //  Datos
    private DatabaseHelper dbHelper;
    private int userId = -1;

    //  Launchers
    private final ActivityResultLauncher<Intent> editarPerfilLauncher =
        registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            cargarDatosUsuario();
            cargarResumenHoy();
            cargarActividadesRecientes();
        });

    private final ActivityResultLauncher<String> permNotifLauncher =
        registerForActivityResult(new ActivityResultContracts.RequestPermission(),
            granted -> { if (granted) programarNotificacionSiNecesario(); });

    // Ciclo de vida

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_pantalla_principal);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(sb.left, sb.top, sb.right, sb.bottom);
            return insets;
        });

        dbHelper = DatabaseHelper.getInstance(this);
        SharedPreferences prefs = getSharedPreferences("mvac_session", MODE_PRIVATE);
        userId = prefs.getInt("user_id", getIntent().getIntExtra("user_id", -1));

        bindViews();
        cargarDatosUsuario();
        cargarResumenHoy();
        cargarActividadesRecientes();
        NavBarHelper.setup(this, NavBarHelper.NAV_INICIO);
        GestorMisiones.asegurarMisionesHoy(this, userId);

        // Comprobar si hay que mostrar el Wrapped
        comprobarYMostrarWrapped();

        // Restaurar recordatorio si estaba activado (por si el dispositivo se reinició)
        int[] cfgRec = dbHelper.getConfigRecordatorio(userId);
        if (cfgRec[0] == 1) {
            GestorRecordatorios.programar(this, cfgRec[1], cfgRec[2]);
        }

        // Asegurar elementos gratuitos y desbloqueados por defecto
        android.content.SharedPreferences tiendaPrefs =
            getSharedPreferences("mvac_session", MODE_PRIVATE);
        java.util.Set<String> comprados = new java.util.HashSet<>(
            tiendaPrefs.getStringSet("tienda_comprados", new java.util.HashSet<>()));
        boolean cambios = false;
        // Avatar gratis
        if (!comprados.contains("101")) { comprados.add("101"); cambios = true; }
        // Marco Estrella — desbloqueado por defecto
        if (!comprados.contains("207")) { comprados.add("207"); cambios = true; }
        // Marco Mariposa — precio 0
        if (!comprados.contains("213")) { comprados.add("213"); cambios = true; }
        if (cambios) tiendaPrefs.edit().putStringSet("tienda_comprados", comprados).apply();
        pedirPermisoNotificaciones();

        btnIniciarCaminata.setOnClickListener(v ->
            startActivity(new Intent(this, TrackingActivity.class)));

        btnAjustes.setOnClickListener(v -> mostrarMenuAjustes());

        txtVerTodas.setOnClickListener(v ->
            startActivity(new Intent(this, HistorialActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarDatosUsuario();
        cargarResumenHoy();
        cargarActividadesRecientes();
    }

    // Bind de vistas

    private void bindViews() {
        txtBienvenido         = findViewById(R.id.txtBienvenido);
        txtFecha              = findViewById(R.id.txtFecha);
        txtNivel              = findViewById(R.id.txtNivel);
        txtXP                 = findViewById(R.id.txtXP);
        progressXP            = findViewById(R.id.progressXP);
        btnAjustes            = findViewById(R.id.btnAjustes);
        txtPasos              = findViewById(R.id.txtPasos);
        txtDistancia          = findViewById(R.id.txtDistancia);
        txtDesnivel           = findViewById(R.id.txtDesnivel);
        txtCalorias           = findViewById(R.id.txtCalorias);
        txtVelocidad          = findViewById(R.id.txtVelocidad);
        txtTiempo             = findViewById(R.id.txtTiempo);
        btnIniciarCaminata    = findViewById(R.id.btnIniciarCaminata);
        contenedorActividades = findViewById(R.id.contenedorActividades);
        txtSinActividadesHoy  = findViewById(R.id.txtSinActividadesHoy);
        txtVerTodas           = findViewById(R.id.txtVerTodas);
    }

    // Carga de datos

    private void cargarDatosUsuario() {
        if (userId == -1) return;
        User u = dbHelper.getUserById(userId);
        if (u == null) return;

        txtBienvenido.setText("¡Hola, " + u.getNombre() + "!");
        txtNivel.setText("Nv. " + u.getLevel());

        int xpTotal = u.getExperiencePoints();
        int nivel   = u.getLevel();
        txtXP.setText(xpTotal + " XP · 🪙 " + u.getMonedas());
        if (progressXP != null)
            progressXP.setProgress(NivelCalculator.porcentajeProgreso(xpTotal, nivel));

        SimpleDateFormat sdf = new SimpleDateFormat("EEEE, d 'de' MMMM", new Locale("es", "ES"));
        String fecha = sdf.format(new Date());
        txtFecha.setText(fecha.substring(0, 1).toUpperCase() + fecha.substring(1));
    }

    private void cargarResumenHoy() {
        if (userId == -1) return;
        String hoy = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        ResumenDiario r = dbHelper.getResumenHoy(userId, hoy);
        if (r != null) {
            txtPasos.setText(String.valueOf(r.getPasos()));
            txtDistancia.setText(String.format(Locale.getDefault(), "%.2f", r.getDistanciaKm()));
            txtDesnivel.setText(String.format(Locale.getDefault(), "%.0f", r.getDesnivel()));
            txtCalorias.setText(String.format(Locale.getDefault(), "%.0f", r.getCalorias()));
            txtVelocidad.setText(String.format(Locale.getDefault(), "%.1f", r.getVelocidadMedia()));
            txtTiempo.setText(formatearTiempo(r.getTiempoSegundos()));
        } else {
            txtPasos.setText("0");       txtDistancia.setText("0.00");
            txtDesnivel.setText("0");    txtCalorias.setText("0");
            txtVelocidad.setText("0.0"); txtTiempo.setText("00:00");
        }
    }

    private void cargarActividadesRecientes() {
        if (userId == -1 || contenedorActividades == null) return;
        contenedorActividades.removeAllViews();
        List<Actividad> recientes = dbHelper.getActividadesRecientes(userId, 3);
        if (recientes.isEmpty()) {
            txtSinActividadesHoy.setVisibility(View.VISIBLE);
            return;
        }
        txtSinActividadesHoy.setVisibility(View.GONE);
        LayoutInflater inflater = LayoutInflater.from(this);
        for (Actividad a : recientes) {
            View item = inflater.inflate(R.layout.item_actividad, contenedorActividades, false);
            ((TextView) item.findViewById(R.id.txtNombreActividad)).setText(a.getNombre());
            ((TextView) item.findViewById(R.id.txtFechaActividad)).setText(a.getFecha());
            ((TextView) item.findViewById(R.id.txtItemPasos)).setText(String.valueOf(a.getPasos()));
            ((TextView) item.findViewById(R.id.txtItemDistancia))
                .setText(String.format(Locale.getDefault(), "%.2f", a.getDistanciaKm()));
            ((TextView) item.findViewById(R.id.txtItemCalorias))
                .setText(String.format(Locale.getDefault(), "%.0f", a.getCalorias()));
            int t = a.getTiempoSegundos();
            ((TextView) item.findViewById(R.id.txtItemTiempo))
                .setText(String.format(Locale.getDefault(), "%02d:%02d", t / 60, t % 60));
            item.setOnClickListener(v -> {
                Intent intent = new Intent(this, DetalleActividadActivity.class);
                intent.putExtra("actividad_id", a.getId());
                startActivity(intent);
            });
            contenedorActividades.addView(item);
        }
    }

    // Utilidades

    private String formatearTiempo(int seg) {
        int h = seg / 3600, m = (seg % 3600) / 60, s = seg % 60;
        return h > 0
            ? String.format(Locale.getDefault(), "%d:%02d:%02d", h, m, s)
            : String.format(Locale.getDefault(), "%02d:%02d", m, s);
    }

    private void mostrarMenuAjustes() {
        PopupMenu popup = new PopupMenu(this, btnAjustes);
        popup.getMenuInflater().inflate(R.menu.menu_ajustes, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.menu_editar_perfil) {
                Intent intent = new Intent(this, EditarPerfilActivity.class);
                intent.putExtra("user_id", userId);
                editarPerfilLauncher.launch(intent);
                return true;
            }
            return false;
        });
        popup.show();
    }

    private void pedirPermisoNotificaciones() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                permNotifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
                return;
            }
        }
        programarNotificacionSiNecesario();
    }

    private void programarNotificacionSiNecesario() {
        if (userId == -1) return;
        User u = dbHelper.getUserById(userId);
        if (u != null && u.perfilIncompleto())
            NotificacionPerfilScheduler.programar(this);
    }

    // Wrapped

    private void comprobarYMostrarWrapped() {
        try {
            android.content.SharedPreferences prefs =
                getSharedPreferences("mvac_wrapped", MODE_PRIVATE);

            java.util.Calendar cal = java.util.Calendar.getInstance();
            int diaMes = cal.get(java.util.Calendar.DAY_OF_MONTH);
            int mes    = cal.get(java.util.Calendar.MONTH) + 1;
            int anio   = cal.get(java.util.Calendar.YEAR);

            // 1 de enero → Wrapped anual (tiene prioridad)
            if (diaMes == 1 && mes == 1) {
                String keyAnual = "wrapped_anual_" + (anio - 1);
                if (!prefs.getBoolean(keyAnual, false)) {
                    prefs.edit().putBoolean(keyAnual, true).apply();
                    // Delay 1500ms: da tiempo a que la Activity cargue completamente
                    new android.os.Handler(android.os.Looper.getMainLooper())
                        .postDelayed(() -> {
                            if (!isFinishing() && !isDestroyed())
                                WrappedDialog.mostrarAnual(this, dbHelper, userId);
                        }, 1500);
                    return;
                }
            }

            // 1 de cada mes → Wrapped mensual del mes anterior
            if (diaMes == 1) {
                int mesPasado  = mes == 1 ? 12 : mes - 1;
                int anioPasado = mes == 1 ? anio - 1 : anio;
                String keyMensual = "wrapped_mensual_" + anioPasado + "_" + mesPasado;
                if (!prefs.getBoolean(keyMensual, false)) {
                    prefs.edit().putBoolean(keyMensual, true).apply();
                    new android.os.Handler(android.os.Looper.getMainLooper())
                        .postDelayed(() -> {
                            if (!isFinishing() && !isDestroyed())
                                WrappedDialog.mostrarMensual(this, dbHelper, userId);
                        }, 1500);
                }
            }
        } catch (Exception e) {
            android.util.Log.e("PantallaPrincipal", "Error en Wrapped: " + e.getMessage());
        }
    }

}