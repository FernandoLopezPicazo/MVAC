package com.example.mvactfg.admin;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mvactfg.R;
import com.example.mvactfg.database.DatabaseHelper;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AdminEventoActivity extends AppCompatActivity {

    private static final String[] TIPOS = {"ASCENSO", "RECORRIDO", "CARDINAL"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_evento);

        Spinner sp = findViewById(R.id.spinnerTipoEvento);
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<String>(this,
            android.R.layout.simple_spinner_item, TIPOS) {
            @Override
            public android.view.View getView(int pos, android.view.View cv, android.view.ViewGroup p) {
                android.view.View v = super.getView(pos, cv, p);
                ((android.widget.TextView) v).setTextColor(0xFFFFFFFF);
                ((android.widget.TextView) v).setTextSize(15);
                return v;
            }
            @Override
            public android.view.View getDropDownView(int pos, android.view.View cv, android.view.ViewGroup p) {
                android.view.View v = super.getDropDownView(pos, cv, p);
                ((android.widget.TextView) v).setTextColor(0xFFFFFFFF);
                ((android.widget.TextView) v).setBackgroundColor(0xFF2A2A2A);
                ((android.widget.TextView) v).setPadding(24, 20, 24, 20);
                return v;
            }
        };
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sp.setAdapter(spinnerAdapter);

        findViewById(R.id.btnAdminAtras).setOnClickListener(v -> finish());
        findViewById(R.id.btnCrearEvento).setOnClickListener(v -> crearEvento());
    }

    private void crearEvento() {
        TextInputEditText etTitulo   = findViewById(R.id.etEventoTitulo);
        TextInputEditText etObjetivo = findViewById(R.id.etEventoObjetivo);
        TextInputEditText etXP       = findViewById(R.id.etEventoXP);
        Spinner           sp         = findViewById(R.id.spinnerTipoEvento);
        TextView          txtEstado  = findViewById(R.id.txtEventoEstado);

        TextInputEditText etDesc = findViewById(R.id.etEventoDescripcion);
        String titulo  = etTitulo.getText()  != null ? etTitulo.getText().toString().trim()   : "";
        String desc    = etDesc.getText()    != null ? etDesc.getText().toString().trim()     : "";
        String objStr  = etObjetivo.getText() != null ? etObjetivo.getText().toString().trim() : "";
        String xpStr   = etXP.getText()      != null ? etXP.getText().toString().trim()       : "";

        if (titulo.isEmpty() || desc.isEmpty() || objStr.isEmpty() || xpStr.isEmpty()) {
            Toast.makeText(this, "Rellena todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        double objetivo;
        int    xp;
        try {
            objetivo = Double.parseDouble(objStr);
            xp       = Integer.parseInt(xpStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Objetivo y XP deben ser números", Toast.LENGTH_SHORT).show();
            return;
        }

        String tipo  = TIPOS[sp.getSelectedItemPosition()];
        String fecha = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        DatabaseHelper db  = DatabaseHelper.getInstance(this);
        SQLiteDatabase wdb = db.getWritableDatabase();

        Cursor c = db.getReadableDatabase().rawQuery(
            "SELECT id FROM usuarios WHERE username != 'admin'", null);

        int total = 0;
        while (c != null && c.moveToNext()) {
            int userId = c.getInt(0);
            try {
                ContentValues mv = new ContentValues();
                mv.put("user_id",       userId);
                mv.put("tipo",          tipo);
                mv.put("titulo",        titulo);
                mv.put("descripcion",   desc);
                mv.put("frecuencia",    "ESPECIAL");
                mv.put("estado",        "ACTIVA");
                mv.put("fecha",         fecha);
                mv.put("semana",        "EVENTO_" + fecha);
                mv.put("xp_recompensa", xp);
                mv.put("progreso",      0);
                long misionId = wdb.insert("misiones_bcnf", null, mv);

                if (misionId > 0) {
                    ContentValues hv = new ContentValues();
                    hv.put("mision_id", misionId);
                    if ("ASCENSO".equals(tipo)) {
                        hv.put("metros_objetivo", objetivo);
                        wdb.insertWithOnConflict("mis_ascenso", null, hv, SQLiteDatabase.CONFLICT_IGNORE);
                    } else if ("RECORRIDO".equals(tipo)) {
                        hv.put("pasos_objetivo", (int) objetivo);
                        hv.put("velocidad_min",  0.0);
                        wdb.insertWithOnConflict("mis_recorrido", null, hv, SQLiteDatabase.CONFLICT_IGNORE);
                    } else if ("CARDINAL".equals(tipo)) {
                        wdb.insertWithOnConflict("mis_cardinal", null, hv, SQLiteDatabase.CONFLICT_IGNORE);
                        // Generar 4 tramos N/E/S/O con los pasos indicados en objetivo
                        String[] dirs = {"NORTE", "ESTE", "SUR", "OESTE"};
                        for (int t = 0; t < dirs.length; t++) {
                            ContentValues vt = new ContentValues();
                            vt.put("cardinal_id",   misionId);
                            vt.put("orden",         t + 1);
                            vt.put("direccion",     dirs[t]);
                            vt.put("pasos_objetivo", (int) objetivo);
                            wdb.insertWithOnConflict("mis_cardinal_tramos", null, vt, SQLiteDatabase.CONFLICT_IGNORE);
                        }
                    }
                    total++;
                }
            } catch (Exception e) {
                android.util.Log.e("AdminEvento", "Error usuario " + userId + ": " + e.getMessage());
            }
        }
        if (c != null) c.close();

        txtEstado.setText("✅ Misión \"" + titulo + "\" asignada a " + total + " usuarios");
        txtEstado.setTextColor(0xFF43A047);
        etTitulo.setText(""); etDesc.setText(""); etObjetivo.setText(""); etXP.setText("");
        Toast.makeText(this, "Evento asignado a " + total + " usuarios", Toast.LENGTH_LONG).show();
    }
}
