package com.example.mvactfg;

import android.content.Intent;
import android.content.SharedPreferences;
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
import com.example.mvactfg.AdminActivity;
import com.example.mvactfg.model.User;
import com.google.android.material.button.MaterialButton;

public class MainActivity extends AppCompatActivity {

    private EditText etUsuario, etContrasena;
    private MaterialButton btnInicioSesion, btnRegistro;
    private DatabaseHelper dbHelper;

    public static final String PREFS_NAME  = "mvac_session";
    public static final String PREF_USER_ID = "user_id";
    public static final String PREF_USERNAME = "username";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = DatabaseHelper.getInstance(this);

        etUsuario    = findViewById(R.id.textViewNombreUsuario);
        etContrasena = findViewById(R.id.textViewContrasña);
        btnInicioSesion = findViewById(R.id.btnInicioSesion);
        btnRegistro     = findViewById(R.id.btnRegistro);

        btnInicioSesion.setOnClickListener(v -> attemptLogin());
        btnRegistro.setOnClickListener(v ->
            startActivity(new Intent(MainActivity.this, PantallaRegistro.class))
        );
    }

    private void attemptLogin() {
        String usuario  = etUsuario.getText().toString().trim();
        String password = etContrasena.getText().toString().trim();

        if (TextUtils.isEmpty(usuario)) {
            etUsuario.setError("Introduce tu usuario o email");
            etUsuario.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(password)) {
            etContrasena.setError("Introduce tu contraseña");
            etContrasena.requestFocus();
            return;
        }

        User user = dbHelper.loginUser(usuario, password);
        if (user != null) {
            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            prefs.edit()
                .putInt(PREF_USER_ID, user.getId())
                .putString(PREF_USERNAME, user.getUsername())
                .apply();

            Toast.makeText(this, "¡Bienvenido, " + user.getUsername() + "!", Toast.LENGTH_SHORT).show();

            Intent intent;
            if ("admin".equals(user.getUsername())) {
                intent = new Intent(MainActivity.this, AdminActivity.class);
            } else {
                intent = new Intent(MainActivity.this, PantallaPrincipal.class);
                intent.putExtra("user_id", user.getId());
            }
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        } else {
            Toast.makeText(this, "Usuario o contraseña incorrectos", Toast.LENGTH_SHORT).show();
        }
    }
}
