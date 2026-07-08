package com.example.mvactfg;

import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.gridlayout.widget.GridLayout;

import com.example.mvactfg.database.DatabaseHelper;
import java.text.SimpleDateFormat;
import com.example.mvactfg.model.User;
import com.example.mvactfg.perfil.CatalogoDesbloqueable;
import com.example.mvactfg.perfil.ElementoTienda;
import com.example.mvactfg.util.NavBarHelper;
import com.google.android.material.button.MaterialButton;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class TiendaActivity extends AppCompatActivity {

    private TextView    txtMonedas;
    private GridLayout  gridMarcos, gridAvatares;

    private DatabaseHelper    dbHelper;
    private SharedPreferences prefs;
    private int      userId    = -1;
    private int      monedas   = 0;
    private Set<String> comprados = new HashSet<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tienda);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(sb.left, sb.top, sb.right, sb.bottom);
            return insets;
        });

        dbHelper  = DatabaseHelper.getInstance(this);
        prefs     = getSharedPreferences("mvac_session", MODE_PRIVATE);
        userId    = prefs.getInt("user_id", -1);
        // Cargar de BD (BCNF) y sincronizar con SharedPreferences
        comprados = new HashSet<>(prefs.getStringSet("tienda_comprados", new HashSet<>()));
        cargarCompradosDeBD();

        txtMonedas   = findViewById(R.id.txtMonedasTienda);
        gridMarcos   = findViewById(R.id.gridMarcosTienda);
        gridAvatares = findViewById(R.id.gridAvataresTienda);

        NavBarHelper.setup(this, NavBarHelper.NAV_TIENDA);
        cargarTienda();
    }

    @Override protected void onResume() { super.onResume(); cargarTienda(); }

    private void cargarTienda() {
        if (userId == -1) return;
        User u = dbHelper.getUserById(userId);
        if (u == null) return;
        monedas = u.getMonedas();
        txtMonedas.setText(String.valueOf(monedas));

        rellenarGrid(gridMarcos,   CatalogoDesbloqueable.getMarcosTienda());
        rellenarGrid(gridAvatares, CatalogoDesbloqueable.getAvataresTienda());
    }

    private void rellenarGrid(GridLayout grid, List<ElementoTienda> lista) {
        grid.removeAllViews();
        for (ElementoTienda e : lista) {
            grid.addView(crearCelda(e));
        }
    }

    /**
     * Cada celda es un cuadrado con:
     *  - Imagen del drawable (marco o avatar) centrada
     *  - Nombre debajo
     *  - Precio (o "Comprado") debajo del nombre
     *  - Botón comprar/equipar
     */
    private View crearCelda(ElementoTienda e) {
        boolean yaComprado  = comprados.contains(String.valueOf(e.getId()));
        boolean puedeComprar = monedas >= e.getPrecio();

        // Contenedor de la celda
        LinearLayout celda = new LinearLayout(this);
        celda.setOrientation(LinearLayout.VERTICAL);
        celda.setGravity(Gravity.CENTER);
        celda.setPadding(8, 8, 8, 8);
        celda.setBackgroundColor(yaComprado ? 0xFF1A2744 : 0xFF2A2A2A);

        GridLayout.LayoutParams params = new GridLayout.LayoutParams();
        params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        params.width      = 0;
        params.height     = GridLayout.LayoutParams.WRAP_CONTENT;
        params.setMargins(6, 6, 6, 6);
        celda.setLayoutParams(params);

        // Imagen del elemento
        ImageView imagen = new ImageView(this);
        LinearLayout.LayoutParams imgParams = new LinearLayout.LayoutParams(80, 80);
        imgParams.bottomMargin = 6;
        imagen.setLayoutParams(imgParams);
        imagen.setImageResource(e.getDrawableRes());
        imagen.setScaleType(ImageView.ScaleType.FIT_CENTER);
        // Si está bloqueado, aplicar alpha gris
        if (!yaComprado && !puedeComprar) imagen.setAlpha(0.4f);
        celda.addView(imagen);

        // Nombre
        TextView txtNombre = new TextView(this);
        txtNombre.setText(e.getNombre());
        txtNombre.setTextColor(yaComprado ? 0xFFFFFFFF : 0xFFAAAAAA);
        txtNombre.setTextSize(11);
        txtNombre.setTypeface(null, Typeface.BOLD);
        txtNombre.setGravity(Gravity.CENTER);
        txtNombre.setPadding(0, 0, 0, 4);
        celda.addView(txtNombre);

        // Precio o estado
        TextView txtPrecio = new TextView(this);
        if (yaComprado) {
            txtPrecio.setText("✓ Comprado");
            txtPrecio.setTextColor(0xFF43A047);
        } else if (e.getPrecio() < 0) {
            txtPrecio.setText("Por defecto");
            txtPrecio.setTextColor(0xFF888888);
        } else if (e.getPrecio() == 0) {
            txtPrecio.setText("GRATIS");
            txtPrecio.setTextColor(0xFF00897B);
        } else {
            txtPrecio.setText("🪙 " + e.getPrecio());
            txtPrecio.setTextColor(puedeComprar ? 0xFFFFB300 : 0xFF666666);
        }
        txtPrecio.setTextSize(11);
        txtPrecio.setGravity(Gravity.CENTER);
        txtPrecio.setPadding(0, 0, 0, 6);
        celda.addView(txtPrecio);

        // Botón
        MaterialButton btn = new MaterialButton(this);
        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 36);
        btn.setLayoutParams(btnParams);
        btn.setTextSize(11);
        btn.setPadding(4, 0, 4, 0);
        btn.setInsetTop(0); btn.setInsetBottom(0);

        if (yaComprado) {
            btn.setText("Equipar");
            btn.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(0xFF43A047));
            btn.setOnClickListener(v -> equipar(e));
        } else if (e.getPrecio() < 0) {
            // Desbloqueado por defecto — no se puede comprar, ya lo tiene
            btn.setText("Por defecto");
            btn.setEnabled(false);
            btn.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(0xFF555555));
        } else if (e.getPrecio() == 0) {
            // Gratis — obtener directamente sin confirmación
            btn.setText("¡Gratis!");
            btn.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(0xFF00897B));
            btn.setOnClickListener(v -> obtenerGratis(e));
        } else {
            btn.setText("Comprar");
            btn.setEnabled(puedeComprar);
            btn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                puedeComprar ? 0xFF1E88E5 : 0xFF333333));
            if (puedeComprar) btn.setOnClickListener(v -> confirmarCompra(e));
        }
        celda.addView(btn);

        return celda;
    }

    private void obtenerGratis(ElementoTienda e) {
        comprados.add(String.valueOf(e.getId()));
        prefs.edit().putStringSet("tienda_comprados", comprados).apply();
        marcarCompradoEnBD(e.getId(), e.getTipo());
        Toast.makeText(this, "¡" + e.getNombre() + " obtenido!", Toast.LENGTH_SHORT).show();
        cargarTienda();
    }

    private void confirmarCompra(ElementoTienda e) {
        new AlertDialog.Builder(this)
            .setTitle("Comprar " + e.getNombre())
            .setMessage("¿Gastar 🪙 " + e.getPrecio() + " monedas?")
            .setPositiveButton("Comprar", (d, w) -> comprar(e))
            .setNegativeButton("Cancelar", null)
            .show();
    }

    private void comprar(ElementoTienda e) {
        if (!dbHelper.gastarMonedas(userId, e.getPrecio())) {
            Toast.makeText(this, "No tienes suficientes monedas", Toast.LENGTH_SHORT).show();
            return;
        }
        comprados.add(String.valueOf(e.getId()));
        prefs.edit().putStringSet("tienda_comprados", comprados).apply();
        marcarCompradoEnBD(e.getId(), e.getTipo());
        Toast.makeText(this, "¡" + e.getNombre() + " comprado!", Toast.LENGTH_SHORT).show();
        cargarTienda();
    }

    private void equipar(ElementoTienda e) {
        String key = "MARCO".equals(e.getTipo()) ? "marco_activo" : "avatar_activo";
        prefs.edit().putInt(key, e.getId()).apply();
        Toast.makeText(this, e.getNombre() + " equipado", Toast.LENGTH_SHORT).show();
    }

    /** Carga los artículos comprados desde articulos_usuario (BCNF) */
    private void cargarCompradosDeBD() {
        try {
            android.database.Cursor c = dbHelper.getReadableDatabase().rawQuery(
                "SELECT articulo_id, tipo FROM articulos_usuario WHERE user_id=?",
                new String[]{String.valueOf(userId)});
            while (c != null && c.moveToNext()) {
                comprados.add(String.valueOf(c.getInt(0)));
            }
            if (c != null) c.close();
            // Sincronizar con SharedPreferences
            prefs.edit().putStringSet("tienda_comprados", comprados).apply();
        } catch (Exception e) {
            android.util.Log.w("TiendaActivity", "Error cargando artículos BD: " + e.getMessage());
        }
    }

    /** Marca un artículo como comprado en articulos_usuario (BCNF) */
    private void marcarCompradoEnBD(int articuloId, String tipo) {
        try {
            android.content.ContentValues v = new android.content.ContentValues();
            v.put("user_id", userId);
            v.put("articulo_id", articuloId);
            v.put("tipo", tipo);
            v.put("equipado", 0);
            v.put("fecha_obtencion",
                new SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(new java.util.Date()));
            dbHelper.getWritableDatabase().insertWithOnConflict(
                "articulos_usuario", null, v,
                android.database.sqlite.SQLiteDatabase.CONFLICT_IGNORE);
        } catch (Exception e) {
            android.util.Log.w("TiendaActivity", "Error guardando artículo BD: " + e.getMessage());
        }
    }

}