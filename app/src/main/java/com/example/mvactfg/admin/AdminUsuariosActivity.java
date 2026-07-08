package com.example.mvactfg.admin;

import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mvactfg.MainActivity;
import com.example.mvactfg.R;
import com.example.mvactfg.database.DatabaseHelper;
import com.example.mvactfg.util.NivelCalculator;

import java.util.ArrayList;
import java.util.List;

public class AdminUsuariosActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private List<UsuarioAdmin> usuarios = new ArrayList<>();
    private UsuarioAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_usuarios);
        db = DatabaseHelper.getInstance(this);

        findViewById(R.id.btnAdminAtras).setOnClickListener(v -> finish());

        RecyclerView rv = findViewById(R.id.rvUsuarios);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new UsuarioAdapter();
        rv.setAdapter(adapter);

        cargarUsuarios();
    }

    private void cargarUsuarios() {
        usuarios.clear();
        Cursor c = db.getReadableDatabase().rawQuery(
            "SELECT id, username, nombre, apellido, " +
            "level, experience_points, monedas, " +
            "(SELECT COUNT(*) FROM actividades_bcnf WHERE user_id = id) " +
            "FROM usuarios_completo WHERE username != 'admin' ORDER BY level DESC",
            null);
        while (c != null && c.moveToNext()) {
            UsuarioAdmin ua = new UsuarioAdmin();
            ua.id          = c.getInt(0);
            ua.username    = c.getString(1);
            ua.nombre      = c.getString(2);
            ua.apellido    = c.getString(3);
            ua.nivel       = c.getInt(4);
            ua.xp          = c.getInt(5);
            ua.monedas     = c.getInt(6);
            ua.actividades = c.getInt(7);
            usuarios.add(ua);
        }
        if (c != null) c.close();

        TextView txt = findViewById(R.id.txtTotalUsuarios);
        txt.setText("Usuarios registrados: " + usuarios.size());
        adapter.notifyDataSetChanged();
    }

    static class UsuarioAdmin {
        int id, nivel, xp, monedas, actividades;
        String username, nombre, apellido;
    }

    class UsuarioAdapter extends RecyclerView.Adapter<UsuarioAdapter.VH> {

        class VH extends RecyclerView.ViewHolder {
            TextView nombre, nivel, xp, monedas, actividades;
            com.google.android.material.button.MaterialButton btnMonedas, btnXP;
            VH(View v) {
                super(v);
                nombre      = v.findViewById(R.id.txtUserNombre);
                nivel       = v.findViewById(R.id.txtUserNivel);
                xp          = v.findViewById(R.id.txtUserXP);
                monedas     = v.findViewById(R.id.txtUserMonedas);
                actividades = v.findViewById(R.id.txtUserActividades);
                btnMonedas  = v.findViewById(R.id.btnDarMonedas);
                btnXP       = v.findViewById(R.id.btnDarXP);
            }
        }

        @Override
        public VH onCreateViewHolder(ViewGroup p, int t) {
            return new VH(LayoutInflater.from(p.getContext())
                .inflate(R.layout.item_admin_usuario, p, false));
        }

        @Override
        public void onBindViewHolder(VH h, int pos) {
            UsuarioAdmin u = usuarios.get(pos);
            String nombre = (u.nombre != null && !u.nombre.isEmpty())
                ? u.nombre + " " + (u.apellido != null ? u.apellido : "") : u.username;
            h.nombre.setText(nombre.trim());
            h.nivel.setText("Nv." + u.nivel);
            h.xp.setText("XP: " + String.format("%,d", u.xp).replace(',', '.'));
            h.monedas.setText("🪙 " + u.monedas);
            h.actividades.setText("🏃 " + u.actividades + " caminatas");
            h.btnMonedas.setOnClickListener(v -> mostrarDialogo(u, false));
            h.btnXP.setOnClickListener(v -> mostrarDialogo(u, true));
        }

        @Override public int getItemCount() { return usuarios.size(); }
    }

    private void mostrarDialogo(UsuarioAdmin u, boolean esXP) {
        EditText et = new EditText(this);
        et.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        et.setHint(esXP ? "Cantidad de XP" : "Cantidad de monedas");

        new AlertDialog.Builder(this)
            .setTitle(esXP ? "⭐ Dar XP a " + u.username : "🪙 Dar monedas a " + u.username)
            .setView(et)
            .setPositiveButton("Dar", (d, w) -> {
                String txt = et.getText().toString().trim();
                if (txt.isEmpty()) return;
                int cantidad = Integer.parseInt(txt);
                if (cantidad <= 0) return;
                if (esXP) {
                    int nuevoXP    = u.xp + cantidad;
                    int nuevoNivel = NivelCalculator.nivelParaXp(nuevoXP);
                    db.getWritableDatabase().execSQL(
                        "INSERT OR REPLACE INTO usuarios_progreso(user_id, level, xp, monedas) " +
                        "VALUES(?, ?, ?, (SELECT COALESCE(monedas,0) FROM usuarios_progreso WHERE user_id=?))",
                        new Object[]{u.id, nuevoNivel, nuevoXP, u.id});
                    Toast.makeText(this, "+" + cantidad + " XP → Nivel " + nuevoNivel, Toast.LENGTH_SHORT).show();
                } else {
                    db.sumarMonedas(u.id, cantidad);
                    Toast.makeText(this, "+" + cantidad + " monedas", Toast.LENGTH_SHORT).show();
                }
                cargarUsuarios();
            })
            .setNegativeButton("Cancelar", null)
            .show();
    }
}
