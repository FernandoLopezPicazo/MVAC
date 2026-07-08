package com.example.mvactfg;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.mvactfg.database.DatabaseHelper;
import com.example.mvactfg.model.User;
import com.google.android.material.button.MaterialButton;

public class PantallaRegistro extends AppCompatActivity {

    private EditText etNombreUsuario, etContrasena, etConfirmarContrasena;
    private EditText etNombre, etApellido, etEmail, etCiudad;
    private MaterialButton btnRegistroUsuario;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_pantalla_registro);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = DatabaseHelper.getInstance(this);

        etNombreUsuario      = findViewById(R.id.txtNombreUsuario);
        etContrasena         = findViewById(R.id.txtContrasena);
        etConfirmarContrasena = findViewById(R.id.txtConfirmarContrasena);
        etNombre             = findViewById(R.id.txtNombrePersona);
        etApellido           = findViewById(R.id.txtApellidoPersona);
        etEmail              = findViewById(R.id.editTextTextEmailAddress);
        etCiudad             = findViewById(R.id.txtCiudadPersona);
        btnRegistroUsuario   = findViewById(R.id.btnRegistroUsuario);

        btnRegistroUsuario.setOnClickListener(v -> attemptRegister());
    }

    private void attemptRegister() {
        String username  = etNombreUsuario.getText().toString().trim();
        String password  = etContrasena.getText().toString().trim();
        String confirm   = etConfirmarContrasena.getText().toString().trim();
        String nombre    = etNombre.getText().toString().trim();
        String apellido  = etApellido.getText().toString().trim();
        String email     = etEmail.getText().toString().trim();
        String ciudad    = etCiudad.getText().toString().trim();

        // Validaciones
        if (TextUtils.isEmpty(username)) {
            etNombreUsuario.setError("El nombre de usuario es obligatorio");
            etNombreUsuario.requestFocus(); return;
        }
        if (username.length() < 3) {
            etNombreUsuario.setError("Mínimo 3 caracteres");
            etNombreUsuario.requestFocus(); return;
        }
        if (TextUtils.isEmpty(password)) {
            etContrasena.setError("La contraseña es obligatoria");
            etContrasena.requestFocus(); return;
        }
        if (password.length() < 4) {
            etContrasena.setError("Mínimo 4 caracteres");
            etContrasena.requestFocus(); return;
        }
        if (!password.equals(confirm)) {
            etConfirmarContrasena.setError("Las contraseñas no coinciden");
            etConfirmarContrasena.requestFocus(); return;
        }
        if (TextUtils.isEmpty(email)) {
            etEmail.setError("El email es obligatorio");
            etEmail.requestFocus(); return;
        }
        if (dbHelper.usernameExists(username)) {
            etNombreUsuario.setError("Ese nombre de usuario ya está en uso");
            etNombreUsuario.requestFocus(); return;
        }
        if (dbHelper.emailExists(email)) {
            etEmail.setError("Ese email ya está registrado");
            etEmail.requestFocus(); return;
        }

        // Crear y guardar usuario
        User newUser = new User(username, password, nombre, apellido, email, ciudad);
        boolean success = dbHelper.registerUser(newUser);

        if (success) {
            Toast.makeText(this, "¡Cuenta creada! Ya puedes iniciar sesión.", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(PantallaRegistro.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Error al crear la cuenta. Inténtalo de nuevo.", Toast.LENGTH_SHORT).show();
        }
    }
}
