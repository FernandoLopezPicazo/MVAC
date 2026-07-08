package com.example.mvactfg;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.gridlayout.widget.GridLayout;

import com.example.mvactfg.database.DatabaseHelper;
import com.example.mvactfg.model.Mision;
import com.example.mvactfg.model.User;
import com.example.mvactfg.perfil.CatalogoDesbloqueable;
import com.example.mvactfg.perfil.ElementoDesbloqueable;
import com.example.mvactfg.perfil.ElementoTienda;
import com.example.mvactfg.util.NavBarHelper;
import com.example.mvactfg.util.NivelCalculator;
import com.google.android.material.button.MaterialButton;

import java.io.File;
import java.io.FileOutputStream;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class PerfilActivity extends AppCompatActivity {

    // Vistas cabecera
    private ImageView  imgAvatar, imgMarco;
    private TextView   txtInicialAvatar, txtNombrePerfil, txtCiudadPerfil;
    private MaterialButton btnEditarPerfil, btnCompartirPerfil;

    //  Nivel y XP
    private TextView    txtNivelPerfil, txtXPTotal, txtXPRestante;
    private android.widget.ProgressBar progressXPPerfil;

    // Estadísticas
    private TextView txtTotalPasos, txtTotalKm, txtTotalCalorias;
    private TextView txtTotalDesnivel, txtTotalActividades, txtTotalTiempo;

    //  Misiones
    private TextView txtMisionesDiarias, txtMisionesSemanales, txtMisionesTotal;

    // Grids
    private GridLayout gridMarcos, gridAvatares;

    //  Datos
    private DatabaseHelper    dbHelper;
    private SharedPreferences prefs;
    private int    userId       = -1;
    private int    marcoActivo  = 201;
    private int    avatarActivo = 101;
    private int    nivelUsuario = 1;
    private Set<String> comprados = new HashSet<>();

    private final ActivityResultLauncher<Intent> editarLauncher =
        registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
            result -> cargarTodo());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_perfil);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(sb.left, sb.top, sb.right, sb.bottom);
            return insets;
        });

        dbHelper  = DatabaseHelper.getInstance(this);
        prefs     = getSharedPreferences("mvac_session", MODE_PRIVATE);
        userId    = prefs.getInt("user_id", -1);
        marcoActivo  = prefs.getInt("marco_activo", 201);
        avatarActivo = prefs.getInt("avatar_activo", 101);
        comprados = new HashSet<>(prefs.getStringSet("tienda_comprados", new HashSet<>()));

        bindViews();
        NavBarHelper.setup(this, NavBarHelper.NAV_PERFIL);
        cargarTodo();

        btnEditarPerfil.setOnClickListener(v -> {
            Intent intent = new Intent(this, EditarPerfilActivity.class);
            intent.putExtra("user_id", userId);
            editarLauncher.launch(intent);
        });
        btnCompartirPerfil.setOnClickListener(v -> compartirPerfil());
    }

    @Override protected void onResume() {
        super.onResume();
        comprados    = new HashSet<>(prefs.getStringSet("tienda_comprados", new HashSet<>()));
        marcoActivo  = prefs.getInt("marco_activo", 201);
        avatarActivo = prefs.getInt("avatar_activo", 101);
        cargarTodo();
    }

    // Bind

    private void bindViews() {
        imgAvatar            = findViewById(R.id.fondoAvatar);
        imgMarco             = findViewById(R.id.vistaMarco);
        txtInicialAvatar     = findViewById(R.id.txtInicialAvatar);
        txtNombrePerfil      = findViewById(R.id.txtNombrePerfil);
        txtCiudadPerfil      = findViewById(R.id.txtCiudadPerfil);
        btnEditarPerfil      = findViewById(R.id.btnEditarPerfil);
        btnCompartirPerfil   = findViewById(R.id.btnCompartirPerfil);
        txtNivelPerfil       = findViewById(R.id.txtNivelPerfil);
        txtXPTotal           = findViewById(R.id.txtXPTotal);
        txtXPRestante        = findViewById(R.id.txtXPRestante);
        progressXPPerfil     = findViewById(R.id.progressXPPerfil);
        txtTotalPasos        = findViewById(R.id.txtTotalPasos);
        txtTotalKm           = findViewById(R.id.txtTotalKm);
        txtTotalCalorias     = findViewById(R.id.txtTotalCalorias);
        txtTotalDesnivel     = findViewById(R.id.txtTotalDesnivel);
        txtTotalActividades  = findViewById(R.id.txtTotalActividades);
        txtTotalTiempo       = findViewById(R.id.txtTotalTiempo);
        txtMisionesDiarias   = findViewById(R.id.txtMisionesDiarias);
        txtMisionesSemanales = findViewById(R.id.txtMisionesSemanales);
        txtMisionesTotal     = findViewById(R.id.txtMisionesTotal);
        gridMarcos           = findViewById(R.id.gridMarcos);
        gridAvatares         = findViewById(R.id.gridAvatares);
    }

    // Carga

    private void cargarTodo() {
        if (userId == -1) return;
        User u = dbHelper.getUserById(userId);
        if (u == null) return;
        nivelUsuario = u.getLevel();

        cargarCabecera(u);
        cargarNivelXP(u);
        cargarEstadisticas();
        cargarMisiones();
        cargarGridMarcos();
        cargarGridAvatares();
    }

    // Cabecera: avatar + marco

    private void cargarCabecera(User u) {
        String nombre = (u.getNombre() != null && !u.getNombre().isEmpty())
            ? u.getNombre() : u.getUsername();
        txtNombrePerfil.setText(nombre);
        txtCiudadPerfil.setText((u.getCiudad() != null && !u.getCiudad().isEmpty())
            ? u.getCiudad() : "Sin ciudad");

        //  Avatar
        ElementoTienda avatarTienda = buscarEnTienda(
            CatalogoDesbloqueable.getAvataresTienda(), avatarActivo);

        if (avatarTienda != null) {
            // Avatar PNG de tienda — ya viene con su propio círculo, no aplicar máscara
            txtInicialAvatar.setVisibility(View.GONE);
            imgAvatar.setImageResource(avatarTienda.getDrawableRes());
            imgAvatar.setScaleType(ImageView.ScaleType.FIT_CENTER);
            imgAvatar.setBackground(null);
        } else {
            // Avatar de nivel → círculo de color + inicial
            txtInicialAvatar.setVisibility(View.VISIBLE);
            txtInicialAvatar.setText(nombre.substring(0, 1).toUpperCase());
            imgAvatar.setImageDrawable(null);
            ElementoDesbloqueable av = buscarEnNivel(
                CatalogoDesbloqueable.getAvatares(), avatarActivo);
            GradientDrawable gd = new GradientDrawable();
            gd.setShape(GradientDrawable.OVAL);
            gd.setColor(av != null ? av.getColorFondo() : 0xFF1E88E5);
            imgAvatar.setBackground(gd);
        }

        // Marco
        ElementoTienda marcoTienda = buscarEnTienda(
            CatalogoDesbloqueable.getMarcosTienda(), marcoActivo);

        if (marcoTienda != null) {
            // Aplicar configuración específica del marco
            ConfigMarco cfg = getConfigMarco(marcoActivo);

            // Ajustar tamaño del marco
            android.view.ViewGroup.LayoutParams mpMarco = imgMarco.getLayoutParams();
            mpMarco.width  = dpToPx(cfg.marcoDp);
            mpMarco.height = dpToPx(cfg.marcoDp);
            imgMarco.setLayoutParams(mpMarco);

            // Ajustar tamaño y posición del avatar
            android.widget.FrameLayout.LayoutParams mpAvatar =
                (android.widget.FrameLayout.LayoutParams) imgAvatar.getLayoutParams();
            mpAvatar.width  = dpToPx(cfg.avatarDp);
            mpAvatar.height = dpToPx(cfg.avatarDp);
            mpAvatar.topMargin   = dpToPx(cfg.topDp);
            mpAvatar.leftMargin  = dpToPx(cfg.startDp);
            mpAvatar.gravity = android.view.Gravity.CENTER;
            imgAvatar.setLayoutParams(mpAvatar);

            // Mismo ajuste para la inicial
            android.widget.FrameLayout.LayoutParams mpInicial =
                (android.widget.FrameLayout.LayoutParams) txtInicialAvatar.getLayoutParams();
            mpInicial.width  = dpToPx(cfg.avatarDp);
            mpInicial.height = dpToPx(cfg.avatarDp);
            mpInicial.topMargin  = dpToPx(cfg.topDp);
            mpInicial.leftMargin = dpToPx(cfg.startDp);
            mpInicial.gravity = android.view.Gravity.CENTER;
            txtInicialAvatar.setLayoutParams(mpInicial);

            imgMarco.setImageResource(marcoTienda.getDrawableRes());
            imgMarco.setScaleType(ImageView.ScaleType.FIT_CENTER);
            imgMarco.setBackground(null);
        } else {
            // Marco de nivel → borde de color
            imgMarco.setImageDrawable(null);
            ElementoDesbloqueable mc = buscarEnNivel(
                CatalogoDesbloqueable.getMarcos(), marcoActivo);
            GradientDrawable gd = new GradientDrawable();
            gd.setShape(GradientDrawable.OVAL);
            gd.setStroke(8, mc != null ? mc.getColorBorde() : 0xFF9E9E9E);
            gd.setColor(Color.TRANSPARENT);
            imgMarco.setBackground(gd);
        }
    }

    // Nivel y XP

    private void cargarNivelXP(User u) {
        int nivel   = u.getLevel();
        int xpTotal = u.getExperiencePoints();
        txtNivelPerfil.setText("Nivel " + nivel);
        txtXPTotal.setText(formatNum(xpTotal) + " XP");
        progressXPPerfil.setProgress(NivelCalculator.porcentajeProgreso(xpTotal, nivel));

        if (nivel >= NivelCalculator.NIVEL_MAX) {
            txtXPRestante.setText("¡Nivel máximo alcanzado!");
        } else {
            int xpSig    = NivelCalculator.xpParaAlcanzarNivel(nivel);
            int restante = xpSig - xpTotal;
            txtXPRestante.setText(formatNum(restante) + " XP para nivel " + (nivel + 1));
        }
    }

    private void cargarEstadisticas() {
        DatabaseHelper.EstadisticasTotales e = dbHelper.getEstadisticasTotales(userId);
        txtTotalPasos.setText(formatNum((int) e.pasosTotal));
        txtTotalKm.setText(String.format(Locale.getDefault(), "%.1f km", e.distanciaKmTotal));
        txtTotalCalorias.setText(String.format(Locale.getDefault(), "%.0f kcal", e.caloriasTotal));
        txtTotalDesnivel.setText(String.format(Locale.getDefault(), "%.0f m", e.desnivelTotal));
        txtTotalActividades.setText(String.valueOf(e.actividadesTotal));
        int h = e.tiempoSegundosTotal / 3600;
        int m = (e.tiempoSegundosTotal % 3600) / 60;
        txtTotalTiempo.setText(h + "h " + m + "m");
    }

    private void cargarMisiones() {
        int diarias   = dbHelper.contarMisionesCompletadasPorFrecuencia(userId, Mision.FRECUENCIA_DIARIA);
        int semanales = dbHelper.contarMisionesCompletadasPorFrecuencia(userId, Mision.FRECUENCIA_SEMANAL);
        txtMisionesDiarias.setText(String.valueOf(diarias));
        txtMisionesSemanales.setText(String.valueOf(semanales));
        txtMisionesTotal.setText(String.valueOf(diarias + semanales));
    }

    // Grids

    private void cargarGridMarcos() {
        gridMarcos.removeAllViews();

        // Marcos de tienda comprados
        for (ElementoTienda e : CatalogoDesbloqueable.getMarcosTienda()) {
            if (comprados.contains(String.valueOf(e.getId()))) {
                gridMarcos.addView(crearCeldaTienda(e, e.getId() == marcoActivo));
            }
        }
        // Marcos de nivel desbloqueados
        for (ElementoDesbloqueable e : CatalogoDesbloqueable.getMarcos()) {
            if (e.estaDesbloqueado(nivelUsuario)) {
                gridMarcos.addView(crearCeldaNivel(e, e.getId() == marcoActivo));
            }
        }
    }

    private void cargarGridAvatares() {
        gridAvatares.removeAllViews();

        // Avatares de tienda comprados
        for (ElementoTienda e : CatalogoDesbloqueable.getAvataresTienda()) {
            if (comprados.contains(String.valueOf(e.getId()))) {
                gridAvatares.addView(crearCeldaTienda(e, e.getId() == avatarActivo));
            }
        }
        // Avatares de nivel desbloqueados
        for (ElementoDesbloqueable e : CatalogoDesbloqueable.getAvatares()) {
            if (e.estaDesbloqueado(nivelUsuario)) {
                gridAvatares.addView(crearCeldaNivel(e, e.getId() == avatarActivo));
            }
        }
    }

    // Celdas del grid

    private View crearCeldaTienda(ElementoTienda e, boolean equipado) {
        android.widget.LinearLayout celda = new android.widget.LinearLayout(this);
        celda.setOrientation(android.widget.LinearLayout.VERTICAL);
        celda.setGravity(Gravity.CENTER);
        celda.setPadding(8, 8, 8, 8);
        celda.setBackgroundColor(equipado ? 0xFF1A3A5C : 0xFF2A2A2A);

        GridLayout.LayoutParams params = new GridLayout.LayoutParams();
        params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        params.width  = 0;
        params.height = GridLayout.LayoutParams.WRAP_CONTENT;
        params.setMargins(4, 4, 4, 4);
        celda.setLayoutParams(params);

        // Imagen PNG
        ImageView img = new ImageView(this);
        android.widget.LinearLayout.LayoutParams ip =
            new android.widget.LinearLayout.LayoutParams(72, 72);
        ip.bottomMargin = 4;
        img.setLayoutParams(ip);
        img.setImageResource(e.getDrawableRes());
        img.setScaleType(ImageView.ScaleType.FIT_CENTER);
        celda.addView(img);

        // Nombre
        TextView txt = new TextView(this);
        txt.setText(e.getNombre());
        txt.setTextColor(equipado ? 0xFF1E88E5 : 0xFFFFFFFF);
        txt.setTextSize(9);
        txt.setGravity(Gravity.CENTER);
        if (equipado) txt.setTypeface(null, android.graphics.Typeface.BOLD);
        celda.addView(txt);

        if (equipado) {
            TextView badge = new TextView(this);
            badge.setText("✓ Equipado");
            badge.setTextColor(0xFF1E88E5);
            badge.setTextSize(8);
            badge.setGravity(Gravity.CENTER);
            celda.addView(badge);
        }

        celda.setOnClickListener(v -> equiparTienda(e));
        return celda;
    }

    private View crearCeldaNivel(ElementoDesbloqueable e, boolean equipado) {
        android.widget.LinearLayout celda = new android.widget.LinearLayout(this);
        celda.setOrientation(android.widget.LinearLayout.VERTICAL);
        celda.setGravity(Gravity.CENTER);
        celda.setPadding(8, 8, 8, 8);
        celda.setBackgroundColor(equipado ? 0xFF1A3A5C : 0xFF2A2A2A);

        GridLayout.LayoutParams params = new GridLayout.LayoutParams();
        params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        params.width  = 0;
        params.height = GridLayout.LayoutParams.WRAP_CONTENT;
        params.setMargins(4, 4, 4, 4);
        celda.setLayoutParams(params);

        // Círculo de color
        View circulo = new View(this);
        android.widget.LinearLayout.LayoutParams cp =
            new android.widget.LinearLayout.LayoutParams(56, 56);
        cp.bottomMargin = 4;
        circulo.setLayoutParams(cp);
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.OVAL);
        gd.setColor(e.getColorFondo());
        gd.setStroke(equipado ? 6 : 3, equipado ? 0xFF1E88E5 : e.getColorBorde());
        circulo.setBackground(gd);
        celda.addView(circulo);

        TextView txt = new TextView(this);
        txt.setText(e.getNombre());
        txt.setTextColor(equipado ? 0xFF1E88E5 : 0xFFFFFFFF);
        txt.setTextSize(9);
        txt.setGravity(Gravity.CENTER);
        celda.addView(txt);

        if (equipado) {
            TextView badge = new TextView(this);
            badge.setText("✓ Equipado");
            badge.setTextColor(0xFF1E88E5);
            badge.setTextSize(8);
            badge.setGravity(Gravity.CENTER);
            celda.addView(badge);
        }

        celda.setOnClickListener(v -> equiparNivel(e));
        return celda;
    }

    // Equipar

    private void equiparTienda(ElementoTienda e) {
        String key = ElementoDesbloqueable.TIPO_MARCO.equals(e.getTipo())
            ? "marco_activo" : "avatar_activo";
        if (ElementoDesbloqueable.TIPO_MARCO.equals(e.getTipo())) marcoActivo = e.getId();
        else avatarActivo = e.getId();
        prefs.edit().putInt(key, e.getId()).apply();
        Toast.makeText(this, e.getNombre() + " equipado", Toast.LENGTH_SHORT).show();
        cargarCabecera(dbHelper.getUserById(userId));
        cargarGridMarcos();
        cargarGridAvatares();
    }

    private void equiparNivel(ElementoDesbloqueable e) {
        String key = ElementoDesbloqueable.TIPO_MARCO.equals(e.getTipo())
            ? "marco_activo" : "avatar_activo";
        if (ElementoDesbloqueable.TIPO_MARCO.equals(e.getTipo())) marcoActivo = e.getId();
        else avatarActivo = e.getId();
        prefs.edit().putInt(key, e.getId()).apply();
        Toast.makeText(this, e.getNombre() + " equipado", Toast.LENGTH_SHORT).show();
        cargarCabecera(dbHelper.getUserById(userId));
        cargarGridMarcos();
        cargarGridAvatares();
    }

    // Compartir

    private void compartirPerfil() {
        View rootView = getWindow().getDecorView().getRootView();
        rootView.setDrawingCacheEnabled(true);
        rootView.buildDrawingCache();
        Bitmap captura = rootView.getDrawingCache();
        if (captura == null) {
            Toast.makeText(this, "Error al capturar", Toast.LENGTH_SHORT).show();
            return;
        }
        Bitmap bitmap = Bitmap.createBitmap(captura);
        rootView.setDrawingCacheEnabled(false);
        try {
            File file = new File(getCacheDir(), "perfil_mvac.png");
            FileOutputStream fos = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, fos);
            fos.flush(); fos.close();

            Uri uri = FileProvider.getUriForFile(this,
                getPackageName() + ".fileprovider", file);
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("image/png");
            intent.putExtra(Intent.EXTRA_STREAM, uri);
            intent.putExtra(Intent.EXTRA_TEXT, "¡Mira mi perfil en MVAC! Nivel " + nivelUsuario + " 🏃");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(intent, "Compartir perfil"));
        } catch (Exception ex) {
            Toast.makeText(this, "Error al compartir", Toast.LENGTH_SHORT).show();
        }
    }

    // Configuración por marco

    /** Parámetros de posición/tamaño específicos de cada marco */
    private static class ConfigMarco {
        final int marcoDp, avatarDp, topDp, startDp;
        ConfigMarco(int m, int a, int t, int s) {
            marcoDp=m; avatarDp=a; topDp=t; startDp=s;
        }
    }

    private ConfigMarco getConfigMarco(int marcoId) {
        switch (marcoId) {
            case 201: return new ConfigMarco(220,  89,   8,   2); // Gatita
            case 202: return new ConfigMarco(220, 110, -13,   0); // Rana
            case 203: return new ConfigMarco(220, 108, -15,   0); // Ángel
            case 204: return new ConfigMarco(220, 100,   8,   4); // Zorro
            case 205: return new ConfigMarco(220, 111,  -9,  -2); // Azul
            case 206: return new ConfigMarco(220,  94,  15,  16); // Bruja
            case 207: return new ConfigMarco(220, 114,   6,   0); // Estrella
            case 208: return new ConfigMarco(220,  78,  33,   0); // Reina
            case 209: return new ConfigMarco(220,  90,  14,  -2); // Unicornio
            case 210: return new ConfigMarco(220,  90,   0,   0); // Conejo
            case 211: return new ConfigMarco(220,  68,   0,   2); // Corona
            case 212: return new ConfigMarco(220,  78,  11, -11); // Mago
            case 213: return new ConfigMarco(220,  72, -11,  -1); // Mariposa
            case 214: return new ConfigMarco(220,  69,  -8,  -3); // Misterio
            case 215: return new ConfigMarco(220,  89, -13, -14); // Arcoíris
            default:  return new ConfigMarco(220, 100,   0,   0);
        }
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    // Helpers

    private ElementoTienda buscarEnTienda(List<ElementoTienda> lista, int id) {
        for (ElementoTienda e : lista) if (e.getId() == id) return e;
        return null;
    }

    private ElementoDesbloqueable buscarEnNivel(List<ElementoDesbloqueable> lista, int id) {
        for (ElementoDesbloqueable e : lista) if (e.getId() == id) return e;
        return null;
    }

    private String formatNum(int n) {
        return String.format(Locale.getDefault(), "%,d", n).replace(',', '.');
    }
}
