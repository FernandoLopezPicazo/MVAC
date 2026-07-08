package com.example.mvactfg;

import android.content.res.ColorStateList;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.mvactfg.database.DatabaseHelper;
import com.example.mvactfg.misiones.GestorMisiones;
import com.example.mvactfg.model.Mision;
import com.example.mvactfg.util.NavBarHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MisionesActivity extends AppCompatActivity {

    private LinearLayout contenedorDiarias, contenedorSemanales;
    private TextView txtFechaMisiones, txtDiasRestantes;
    private DatabaseHelper dbHelper;
    private int userId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_misiones);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(sb.left, sb.top, sb.right, sb.bottom);
            return insets;
        });

        dbHelper = DatabaseHelper.getInstance(this);
        SharedPreferences prefs = getSharedPreferences("mvac_session", MODE_PRIVATE);
        userId = prefs.getInt("user_id", -1);

        txtFechaMisiones  = findViewById(R.id.txtFechaMisiones);
        txtDiasRestantes  = findViewById(R.id.txtDiasRestantes);
        contenedorDiarias   = findViewById(R.id.contenedorDiarias);
        contenedorSemanales = findViewById(R.id.contenedorSemanales);

        txtFechaMisiones.setText(new SimpleDateFormat("EEEE, d MMM",
            new Locale("es", "ES")).format(new Date()));

        Calendar cal = Calendar.getInstance();
        int diasRestantes = Calendar.SATURDAY - cal.get(Calendar.DAY_OF_WEEK) + 1;
        if (diasRestantes < 0) diasRestantes = 0;
        txtDiasRestantes.setText(diasRestantes == 1
            ? "Último día" : diasRestantes + " días restantes");

        NavBarHelper.setup(this, NavBarHelper.NAV_MISIONES);
        cargarMisiones();
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarMisiones();
    }

    //Carga y separación de misiones

    private void cargarMisiones() {
        if (userId == -1) return;

        GestorMisiones.asegurarMisionesHoy(this, userId);

        String fecha  = GestorMisiones.getFechaHoy();
        String semana = GestorMisiones.getSemanaActual();
        List<Mision> todas = dbHelper.getMisionesHoy(userId, fecha, semana);

        List<Mision> diarias   = new ArrayList<>();
        List<Mision> semanales = new ArrayList<>();
        for (Mision m : todas) {
            if (Mision.FRECUENCIA_DIARIA.equals(m.getFrecuencia())) diarias.add(m);
            else semanales.add(m);
        }

        rellenarContenedor(contenedorDiarias,   diarias);
        rellenarContenedor(contenedorSemanales, semanales);
    }

    //Rellena un contenedor con ítems inflados manualmente

    private void rellenarContenedor(LinearLayout contenedor, List<Mision> misiones) {
        contenedor.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);

        //Slot de misiones
        for (int i = 0; i < misiones.size(); i++) {
            Mision m    = misiones.get(i);
            View item   = inflater.inflate(R.layout.item_mision, contenedor, false);

            // Separador — visible desde el segundo ítem
            item.findViewById(R.id.separador)
                .setVisibility(i == 0 ? View.GONE : View.VISIBLE);

            // Icono
            ImageView icon = item.findViewById(R.id.iconMision);
            icon.setImageResource(iconoPorTipo(m.getTipo()));
            icon.setImageTintList(ColorStateList.valueOf(
                m.isCompletada() ? 0xFF43A047 : 0xFFAAAAAA));

            // Textos
            ((TextView) item.findViewById(R.id.txtMisionTitulo)).setText(m.getTitulo());
            ((TextView) item.findViewById(R.id.txtMisionDescripcion)).setText(m.getDescripcion());
            ((TextView) item.findViewById(R.id.txtMisionXP))
                .setText("+" + m.getXpRecompensa() + " XP");

            // Progreso
            ProgressBar pb  = item.findViewById(R.id.progressMision);
            TextView txtPct = item.findViewById(R.id.txtMisionPorcentaje);
            TextView txtPrg = item.findViewById(R.id.txtMisionProgreso);
            TextView txtOk  = item.findViewById(R.id.txtMisionCompletada);

            if (com.example.mvactfg.model.Mision.ESTADO_CADUCADA.equals(m.getEstado())) {
                // Misión caducada — no debería aparecer pero por si acaso
                pb.setProgress(m.getPorcentaje());
                pb.setProgressTintList(ColorStateList.valueOf(0xFF555555));
                txtPct.setText("Caducada");
                txtPrg.setText(textoProgreso(m));
                txtPrg.setVisibility(View.VISIBLE);
                txtOk.setVisibility(View.GONE);
                icon.setImageTintList(ColorStateList.valueOf(0xFF555555));
            } else if (m.isCompletada()) {
                pb.setProgress(100);
                pb.setProgressTintList(ColorStateList.valueOf(0xFF43A047));
                txtPct.setText("100%");
                txtPrg.setVisibility(View.GONE);
                txtOk.setVisibility(View.VISIBLE);
            } else {
                int pct = m.getPorcentaje();
                pb.setProgress(pct);
                pb.setProgressTintList(ColorStateList.valueOf(0xFF1E88E5));
                txtPct.setText(pct + "%");
                txtPrg.setText(textoProgreso(m));
                txtPrg.setVisibility(View.VISIBLE);
                txtOk.setVisibility(View.GONE);
            }

            contenedor.addView(item);
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private int iconoPorTipo(String tipo) {
        switch (tipo) {
            case Mision.TIPO_PASOS:     return android.R.drawable.ic_menu_directions;
            case Mision.TIPO_DESNIVEL:  return android.R.drawable.ic_menu_upload;
            case Mision.TIPO_VELOCIDAD: return android.R.drawable.ic_media_ff;
            case Mision.TIPO_CARDINAL:  return android.R.drawable.ic_menu_compass;
            case Mision.TIPO_POI:       return android.R.drawable.ic_menu_mapmode;
            default:                    return android.R.drawable.ic_menu_agenda;
        }
    }

    private String textoProgreso(Mision m) {
        switch (m.getTipo()) {
            case Mision.TIPO_PASOS:
                return (int) m.getProgresoActual() + " / " + (int) m.getObjetivo() + " pasos";
            case Mision.TIPO_DESNIVEL:
                return String.format(Locale.getDefault(),
                    "%.0f / %.0f m", m.getProgresoActual(), m.getObjetivo());
            case Mision.TIPO_VELOCIDAD:
                return String.format(Locale.getDefault(),
                    "%.2f / %.2f km", m.getProgresoActual(), m.getObjetivo());
            case Mision.TIPO_CARDINAL:
                return (int) m.getProgresoActual() + " / " + (int) m.getObjetivo() + " tramos";
            case Mision.TIPO_POI:
                return m.getProgresoActual() >= 1 ? "Lugar visitado" : "Pendiente de visitar";
            default:
                return "";
        }
    }
}
