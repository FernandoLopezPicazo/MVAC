package com.example.mvactfg;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.mvactfg.database.DatabaseHelper;
import com.example.mvactfg.model.User;
import com.example.mvactfg.notificaciones.GestorRecordatorios;
import com.example.mvactfg.notificaciones.NotificacionPerfilScheduler;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;

import java.util.Locale;

public class EditarPerfilActivity extends AppCompatActivity {

    // Vistas perfil
    private EditText       etNombre, etApellido, etCiudad, etEdad, etPeso, etAltura;
    private TextView       txtAvisoPerfil;
    private MaterialButton btnGuardar;

    //  Vistas recordatorio
    private SwitchMaterial switchRecordatorio;
    private MaterialButton btnEditarHora;

    // Datos
    private DatabaseHelper dbHelper;
    private int userId           = -1;
    private int horaRecordatorio = 18;
    private int minRecordatorio  = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_editar_perfil);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(sb.left, sb.top, sb.right, sb.bottom);
            return insets;
        });

        dbHelper = DatabaseHelper.getInstance(this);
        userId   = getIntent().getIntExtra("user_id", -1);

        // Bind vistas perfil
        etNombre       = findViewById(R.id.etNombre);
        etApellido     = findViewById(R.id.etApellido);
        etCiudad       = findViewById(R.id.etCiudad);
        etEdad         = findViewById(R.id.etEdad);
        etPeso         = findViewById(R.id.etPeso);
        etAltura       = findViewById(R.id.etAltura);
        txtAvisoPerfil = findViewById(R.id.txtAvisoPerfil);
        btnGuardar     = findViewById(R.id.btnGuardarPerfil);

        // Bind vistas recordatorio
        switchRecordatorio = findViewById(R.id.switchRecordatorio);
        btnEditarHora      = findViewById(R.id.btnEditarHora);

        cargarDatosActuales();
        configurarRecordatorio();

        btnGuardar.setOnClickListener(v -> guardarCambios());
    }

    // Carga de datos

    private void cargarDatosActuales() {
        if (userId == -1) return;
        User u = dbHelper.getUserById(userId);
        if (u == null) return;

        if (u.getNombre()   != null) etNombre.setText(u.getNombre());
        if (u.getApellido() != null) etApellido.setText(u.getApellido());
        if (u.getCiudad()   != null) etCiudad.setText(u.getCiudad());
        if (u.getEdad()   > 0) etEdad.setText(String.valueOf(u.getEdad()));
        if (u.getPeso()   > 0) etPeso.setText(String.valueOf(u.getPeso()));
        if (u.getAltura() > 0) etAltura.setText(String.valueOf(u.getAltura()));

        if (u.perfilIncompleto())
            txtAvisoPerfil.setVisibility(View.VISIBLE);
    }

    //  Recordatorio

    private void configurarRecordatorio() {
        // Leer configuración guardada en BD
        int[] cfg = dbHelper.getConfigRecordatorio(userId);
        boolean activado     = cfg[0] == 1;
        horaRecordatorio     = cfg[1];
        minRecordatorio      = cfg[2];

        // Estado inicial del switch y botón
        switchRecordatorio.setChecked(activado);
        actualizarBotonHora();

        // Switch: activar/desactivar recordatorio
        switchRecordatorio.setOnCheckedChangeListener((btn, checked) -> {
            dbHelper.guardarConfigRecordatorio(userId, checked, horaRecordatorio, minRecordatorio);
            if (checked) {
                GestorRecordatorios.programar(this, horaRecordatorio, minRecordatorio);
                Toast.makeText(this, String.format(Locale.getDefault(),
                    "Recordatorio activado a las %02d:%02d", horaRecordatorio, minRecordatorio),
                    Toast.LENGTH_SHORT).show();
            } else {
                GestorRecordatorios.cancelar(this);
                Toast.makeText(this, "Recordatorio desactivado", Toast.LENGTH_SHORT).show();
            }
            actualizarBotonHora();
        });

        // Botón: elegir hora con TimePicker
        btnEditarHora.setOnClickListener(v ->
            new TimePickerDialog(this, (tp, h, m) -> {
                horaRecordatorio = h;
                minRecordatorio  = m;
                dbHelper.guardarConfigRecordatorio(userId,
                    switchRecordatorio.isChecked(), h, m);
                actualizarBotonHora();
                if (switchRecordatorio.isChecked()) {
                    GestorRecordatorios.programar(this, h, m);
                    Toast.makeText(this, String.format(Locale.getDefault(),
                        "Hora actualizada: %02d:%02d", h, m),
                        Toast.LENGTH_SHORT).show();
                }
            }, horaRecordatorio, minRecordatorio, true).show()
        );
    }
    //%d → inserta un número entero
    //02 → si el número tiene menos de 2 dígitos, rellena con ceros a la izquierda
    private void actualizarBotonHora() {
        btnEditarHora.setText(String.format(Locale.getDefault(),
            "🕐 Editar hora: %02d:%02d", horaRecordatorio, minRecordatorio));
    }

    // Guardar perfil

    private void guardarCambios() {
        String nombre    = etNombre.getText().toString().trim();
        String apellido  = etApellido.getText().toString().trim();
        String ciudad    = etCiudad.getText().toString().trim();
        String edadStr   = etEdad.getText().toString().trim();
        String pesoStr   = etPeso.getText().toString().trim();
        String alturaStr = etAltura.getText().toString().trim();

        int edad = 0;
        if (!TextUtils.isEmpty(edadStr)) {
            try {
                edad = Integer.parseInt(edadStr);
                if (edad < 5 || edad > 120) { etEdad.setError("Edad no válida (5-120)"); etEdad.requestFocus(); return; }
            } catch (NumberFormatException e) { etEdad.setError("Número no válido"); etEdad.requestFocus(); return; }
        }

        double peso = 0;
        if (!TextUtils.isEmpty(pesoStr)) {
            try {
                peso = Double.parseDouble(pesoStr);
                if (peso < 20 || peso > 300) { etPeso.setError("Peso no válido (20-300 kg)"); etPeso.requestFocus(); return; }
            } catch (NumberFormatException e) { etPeso.setError("Número no válido"); etPeso.requestFocus(); return; }
        }

        int altura = 0;
        if (!TextUtils.isEmpty(alturaStr)) {
            try {
                altura = Integer.parseInt(alturaStr);
                if (altura < 100 || altura > 250) { etAltura.setError("Altura no válida (100-250 cm)"); etAltura.requestFocus(); return; }
            } catch (NumberFormatException e) { etAltura.setError("Número no válido"); etAltura.requestFocus(); return; }
        }

        dbHelper.actualizarPerfil(userId, nombre, apellido, ciudad, peso, edad, altura);

        User actualizado = dbHelper.getUserById(userId);
        if (actualizado != null && !actualizado.perfilIncompleto())
            NotificacionPerfilScheduler.cancelar(this);

        Toast.makeText(this, "Perfil actualizado correctamente", Toast.LENGTH_SHORT).show();
        finish();
    }
}
