package com.example.mvactfg;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mvactfg.admin.AdminEstadisticasActivity;
import com.example.mvactfg.admin.AdminEventoActivity;
import com.example.mvactfg.admin.AdminPoisActivity;
import com.example.mvactfg.admin.AdminUsuariosActivity;

public class AdminActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        findViewById(R.id.cardUsuarios).setOnClickListener(v ->
            startActivity(new Intent(this, AdminUsuariosActivity.class)));

        findViewById(R.id.cardEstadisticas).setOnClickListener(v ->
            startActivity(new Intent(this, AdminEstadisticasActivity.class)));

        findViewById(R.id.cardPois).setOnClickListener(v ->
            startActivity(new Intent(this, AdminPoisActivity.class)));

        findViewById(R.id.cardEvento).setOnClickListener(v ->
            startActivity(new Intent(this, AdminEventoActivity.class)));

        findViewById(R.id.btnAdminCerrarSesion).setOnClickListener(v -> {
            getSharedPreferences("mvac_session", MODE_PRIVATE).edit().clear().apply();
            startActivity(new Intent(this, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        });
    }
}
