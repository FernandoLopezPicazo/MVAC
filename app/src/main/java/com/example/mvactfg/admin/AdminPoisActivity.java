package com.example.mvactfg.admin;

import android.app.AlertDialog;
import android.content.ContentValues;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mvactfg.R;
import com.example.mvactfg.database.DatabaseHelper;

import java.util.ArrayList;
import java.util.List;

public class AdminPoisActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private List<PoiAdmin> pois = new ArrayList<>();
    private PoiAdapter adapter;
    private static final String[] TIPOS = {"PARQUE","PLAZA","COLEGIO","ESTATUA","MONUMENTO","OTRO"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_pois);
        db = DatabaseHelper.getInstance(this);

        findViewById(R.id.btnAdminAtras).setOnClickListener(v -> finish());
        findViewById(R.id.btnNuevoPOI).setOnClickListener(v -> mostrarDialogoPOI(null));

        RecyclerView rv = findViewById(R.id.rvPOIs);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PoiAdapter();
        rv.setAdapter(adapter);
        cargarPois();
    }

    private void cargarPois() {
        pois.clear();
        Cursor c = db.getReadableDatabase().rawQuery(
            "SELECT id, nombre, tipo, descripcion, latitud, longitud FROM localizaciones ORDER BY nombre", null);
        while (c != null && c.moveToNext()) {
            PoiAdmin p = new PoiAdmin();
            p.id = c.getInt(0); p.nombre = c.getString(1); p.tipo = c.getString(2);
            p.descripcion = c.getString(3); p.latitud = c.getDouble(4); p.longitud = c.getDouble(5);
            pois.add(p);
        }
        if (c != null) c.close();
        adapter.notifyDataSetChanged();
    }

    private void mostrarDialogoPOI(PoiAdmin existing) {
        LinearLayout ll = new LinearLayout(this);
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setPadding(48, 24, 48, 24);

        EditText etNombre = campo(ll, "Nombre",      existing != null ? existing.nombre      : "");
        EditText etDesc   = campo(ll, "Descripción", existing != null ? existing.descripcion : "");
        EditText etLat    = campoNum(ll, "Latitud",  existing != null ? String.valueOf(existing.latitud)  : "");
        EditText etLng    = campoNum(ll, "Longitud", existing != null ? String.valueOf(existing.longitud) : "");

        Spinner sp = new Spinner(this);
        sp.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, TIPOS));
        if (existing != null)
            for (int i = 0; i < TIPOS.length; i++)
                if (TIPOS[i].equals(existing.tipo)) { sp.setSelection(i); break; }
        ll.addView(sp);

        new AlertDialog.Builder(this)
            .setTitle(existing == null ? "Nuevo POI" : "Editar POI")
            .setView(ll)
            .setPositiveButton("Guardar", (d, w) -> {
                String nombre = etNombre.getText().toString().trim();
                String desc   = etDesc.getText().toString().trim();
                String latStr = etLat.getText().toString().trim();
                String lngStr = etLng.getText().toString().trim();
                String tipo   = (String) sp.getSelectedItem();
                if (nombre.isEmpty() || latStr.isEmpty() || lngStr.isEmpty()) {
                    Toast.makeText(this, "Nombre, latitud y longitud son obligatorios", Toast.LENGTH_SHORT).show();
                    return;
                }
                double lat = Double.parseDouble(latStr);
                double lng = Double.parseDouble(lngStr);
                if (existing == null) {
                    db.getWritableDatabase().execSQL(
                        "INSERT INTO localizaciones(nombre,tipo,descripcion,latitud,longitud,radio_m) VALUES(?,?,?,?,?,50)",
                        new Object[]{nombre, tipo, desc, lat, lng});
                    Toast.makeText(this, "POI añadido", Toast.LENGTH_SHORT).show();
                } else {
                    db.getWritableDatabase().execSQL(
                        "UPDATE localizaciones SET nombre=?,tipo=?,descripcion=?,latitud=?,longitud=? WHERE id=?",
                        new Object[]{nombre, tipo, desc, lat, lng, existing.id});
                    Toast.makeText(this, "POI actualizado", Toast.LENGTH_SHORT).show();
                }
                cargarPois();
            })
            .setNegativeButton("Cancelar", null).show();
    }

    private EditText campo(LinearLayout ll, String hint, String valor) {
        EditText et = new EditText(this);
        et.setHint(hint); et.setText(valor);
        et.setTextColor(0xFF1a1a1a); et.setHintTextColor(0xFF888888);
        ll.addView(et); return et;
    }

    private EditText campoNum(LinearLayout ll, String hint, String valor) {
        EditText et = campo(ll, hint, valor);
        et.setInputType(android.text.InputType.TYPE_CLASS_NUMBER
            | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
            | android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        return et;
    }

    static class PoiAdmin {
        int id; String nombre, tipo, descripcion; double latitud, longitud;
    }

    class PoiAdapter extends RecyclerView.Adapter<PoiAdapter.VH> {
        class VH extends RecyclerView.ViewHolder {
            TextView nombre, tipo, coords;
            com.google.android.material.button.MaterialButton btnEditar, btnEliminar;
            VH(View v) {
                super(v);
                nombre  = v.findViewById(R.id.txtPoiNombre);
                tipo    = v.findViewById(R.id.txtPoiTipo);
                coords  = v.findViewById(R.id.txtPoiCoordenadas);
                btnEditar   = v.findViewById(R.id.btnEditarPOI);
                btnEliminar = v.findViewById(R.id.btnEliminarPOI);
            }
        }
        public VH onCreateViewHolder(ViewGroup p, int t) {
            return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_admin_poi, p, false));
        }
        public void onBindViewHolder(VH h, int pos) {
            PoiAdmin p = pois.get(pos);
            h.nombre.setText(p.nombre); h.tipo.setText(p.tipo);
            h.coords.setText(String.format(java.util.Locale.US, "%.5f, %.5f", p.latitud, p.longitud));
            h.btnEditar.setOnClickListener(v -> mostrarDialogoPOI(p));
            h.btnEliminar.setOnClickListener(v ->
                new AlertDialog.Builder(AdminPoisActivity.this)
                    .setTitle("Eliminar POI")
                    .setMessage("¿Eliminar \"" + p.nombre + "\"?")
                    .setPositiveButton("Eliminar", (d, w) -> {
                        db.getWritableDatabase().execSQL("DELETE FROM localizaciones WHERE id=?", new Object[]{p.id});
                        Toast.makeText(AdminPoisActivity.this, "POI eliminado", Toast.LENGTH_SHORT).show();
                        cargarPois();
                    })
                    .setNegativeButton("Cancelar", null).show());
        }
        public int getItemCount() { return pois.size(); }
    }
}
