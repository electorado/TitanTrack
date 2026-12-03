package com.titantrack.view.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputLayout;
import com.titantrack.R;
import com.titantrack.database.AppDatabase;
import com.titantrack.models.User;
import com.titantrack.utils.SessionManager;

public class LoginActivity extends AppCompatActivity {

    private TextInputLayout tilEmail;
    private TextInputLayout tilPassword;
    private EditText etEmail;
    private EditText etPassword;
    private Button btnLogin;
    private TextView tvRegisterLink;
    private SessionManager sessionManager;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);

        if (sessionManager.isLoggedIn()) {
            navigateToDashboard();
            return;
        }

        setContentView(R.layout.activity_login);

        db = AppDatabase.getInstance(this);

        initViews();
        setupListeners();
    }

    private void initViews() {
        tilEmail = findViewById(R.id.til_login_email);
        tilPassword = findViewById(R.id.til_login_password);
        etEmail = findViewById(R.id.et_login_email);
        etPassword = findViewById(R.id.et_login_password);
        btnLogin = findViewById(R.id.btn_login_submit);
        tvRegisterLink = findViewById(R.id.tv_link_register);
    }

    private void setupListeners() {
        btnLogin.setOnClickListener(v -> handleLogin());
        tvRegisterLink.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }

    private void handleLogin() {
        tilEmail.setError(null);
        tilPassword.setError(null);

        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

        boolean isValid = true;

        if (TextUtils.isEmpty(email)) {
            tilEmail.setError(getString(R.string.error_empty_credentials));
            isValid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Introduce un formato de correo electrónico válido");
            isValid = false;
        }

        if (TextUtils.isEmpty(password)) {
            tilPassword.setError("Por favor introduce una contraseña");
            isValid = false;
        }

        if (!isValid) return;

        // Consulta segura en segundo plano con el ejecutor de Room
        AppDatabase.databaseWriteExecutor.execute(() -> {
            User user = db.userDao().getUserByEmail(email);

            runOnUiThread(() -> {
                if (user != null && password.equals(user.getPasswordHash())) {

                    // 1. Sesión oficial corporativa mediante SessionManager
                    sessionManager.createLoginSession(user.getEmail(), user.getName());
                    sessionManager.setUnitSystem(SessionManager.UNIT_METRIC);

                    // 2. Persistencia complementaria del ID numérico para consultas relacionales (Room)
                    getSharedPreferences("TitanTrackPrefs", MODE_PRIVATE)
                            .edit()
                            .putLong("logged_user_id", user.getId())
                            .apply();

                    Toast.makeText(LoginActivity.this, "Bienvenido, " + user.getName(), Toast.LENGTH_SHORT).show();
                    navigateToDashboard();
                } else {
                    tilPassword.setError("Credenciales incorrectas o usuario no registrado");
                    Toast.makeText(LoginActivity.this, "Acceso denegado", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void navigateToDashboard() {
        Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}