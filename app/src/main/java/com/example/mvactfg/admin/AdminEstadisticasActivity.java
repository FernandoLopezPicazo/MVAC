package com.example.mvactfg.admin;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mvactfg.R;
import com.example.mvactfg.database.DatabaseHelper;

import java.util.Locale;

public class AdminEstadisticasActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_estadisticas);
        findViewById(R.id.btnAdminAtras).setOnClickListener(v -> finish());
        cargarEstadisticas();
    }

    private void cargarEstadisticas() {
        DatabaseHelper db = DatabaseHelper.getInstance(this);

        Cursor cU = db.getReadableDatabase().rawQuery(
            "SELECT COUNT(*) FROM usuarios WHERE username != 'admin'", null);
        long totalUsuarios = 0;
        if (cU != null && cU.moveToFirst()) { totalUsuarios = cU.getLong(0); cU.close(); }

        Cursor cA = db.getReadableDatabase().rawQuery(
            "SELECT COUNT(*), COALESCE(SUM(pasos),0), COALESCE(SUM(distancia_km),0), " +
            "COALESCE(SUM(calorias),0) FROM actividades_bcnf", null);
        long totalActs = 0, totalPasos = 0;
        double totalKm = 0, totalCalorias = 0;
        if (cA != null && cA.moveToFirst()) {
            totalActs     = cA.getLong(0);
            totalPasos    = cA.getLong(1);
            totalKm       = cA.getDouble(2);
            totalCalorias = cA.getDouble(3);
            cA.close();
        }

        Cursor cM = db.getReadableDatabase().rawQuery(
            "SELECT COUNT(*) FROM misiones_bcnf WHERE estado='COMPLETADA'", null);
        long totalMisiones = 0;
        if (cM != null && cM.moveToFirst()) { totalMisiones = cM.getLong(0); cM.close(); }

        ((TextView) findViewById(R.id.txtStatUsuarios)).setText(String.valueOf(totalUsuarios));
        ((TextView) findViewById(R.id.txtStatActividades)).setText(String.valueOf(totalActs));
        ((TextView) findViewById(R.id.txtStatPasos)).setText(
            String.format(Locale.getDefault(), "%,d", totalPasos).replace(',', '.'));
        ((TextView) findViewById(R.id.txtStatKm)).setText(
            String.format(Locale.getDefault(), "%.1f km", totalKm));
        ((TextView) findViewById(R.id.txtStatMisiones)).setText(String.valueOf(totalMisiones));
        ((TextView) findViewById(R.id.txtStatCalorias)).setText(
            String.format(Locale.getDefault(), "%.0f kcal", totalCalorias));
    }
}
