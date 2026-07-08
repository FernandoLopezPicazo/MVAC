package com.example.mvactfg;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mvactfg.database.DatabaseHelper;
import com.example.mvactfg.historial.ActividadAdapter;
import com.example.mvactfg.model.Actividad;

import java.util.List;

public class HistorialActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_historial);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(sb.left, sb.top, sb.right, sb.bottom);
            return insets;
        });

        SharedPreferences prefs = getSharedPreferences("mvac_session", MODE_PRIVATE);
        int userId = prefs.getInt("user_id", -1);

        RecyclerView recycler  = findViewById(R.id.recyclerHistorial);
        TextView txtSin        = findViewById(R.id.txtSinActividades);

        List<Actividad> lista = DatabaseHelper.getInstance(this).getHistorialActividades(userId);

        if (lista.isEmpty()) {
            txtSin.setVisibility(View.VISIBLE);
            recycler.setVisibility(View.GONE);
        } else {
            recycler.setLayoutManager(new LinearLayoutManager(this));
            recycler.setAdapter(new ActividadAdapter(lista, actividad -> {
                Intent intent = new Intent(this, DetalleActividadActivity.class);
                intent.putExtra("actividad_id", actividad.getId());
                startActivity(intent);
            }));
        }
    }
}
