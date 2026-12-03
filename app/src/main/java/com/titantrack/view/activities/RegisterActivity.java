package com.titantrack.view.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.titantrack.R;
import com.titantrack.database.AppDatabase;
import com.titantrack.models.User;
import com.titantrack.utils.SessionManager;
import com.titantrack.utils.Validators;

import java.util.regex.Pattern;

public class RegisterActivity extends AppCompatActivity {
    private TextInputLayout tilRegName;
    private TextInputLayout tilRegEmail;
    private TextInputLayout tilRegPassword;
    private TextInputLayout tilRegRepeatPassword;

    private TextInputEditText etRegName;
    private TextInputEditText etRegEmail;
    private TextInputEditText etRegPassword;
    private TextInputEditText etRegRepeatPassword;

    private MaterialButton btnRegSubmit;
    private TextView tvLinkBackToLogin;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        db = AppDatabase.getInstance(this);

        initViews();
        setupListeners();
    }

    private void initViews() {
        tilRegName = findViewById(R.id.til_reg_name);
        tilRegEmail = findViewById(R.id.til_reg_email);
        tilRegPassword = findViewById(R.id.til_reg_password);
        tilRegRepeatPassword = findViewById(R.id.til_reg_repeat_password);

        etRegName = findViewById(R.id.et_reg_name);
        etRegEmail = findViewById(R.id.et_reg_email);
        etRegPassword = findViewById(R.id.et_reg_password);
        etRegRepeatPassword = findViewById(R.id.et_reg_repeat_password);

        btnRegSubmit = findViewById(R.id.btn_reg_submit);
        tvLinkBackToLogin = findViewById(R.id.tv_link_back_to_login);
    }

    private void setupListeners() {
        btnRegSubmit.setOnClickListener(v -> handleRegister());

        tvLinkBackToLogin.setOnClickListener(v -> finish());
    }

    private void handleRegister() {
        tilRegName.setError(null);
        tilRegEmail.setError(null);
        tilRegPassword.setError(null);
        tilRegRepeatPassword.setError(null);

        String name = etRegName.getText() != null ? etRegName.getText().toString().trim() : "";
        String email = etRegEmail.getText() != null ? etRegEmail.getText().toString().trim() : "";
        String password = etRegPassword.getText() != null ? etRegPassword.getText().toString() : "";
        String repeatPassword = etRegRepeatPassword.getText() != null ? etRegRepeatPassword.getText().toString() : "";

        boolean isValid = true;

        if (TextUtils.isEmpty(name)) {
            tilRegName.setError("El nombre es obligatorio");
            isValid = false;
        }

        if (TextUtils.isEmpty(email)) {
            tilRegEmail.setError("El correo electrónico es obligatorio");
            isValid = false;
        } else if (!Validators.isValidEmail(email)) {
            tilRegEmail.setError("Introduce un formato de correo válido");
            isValid = false;
        }

        // Validación de contraseña robusta
        if (TextUtils.isEmpty(password)) {
            tilRegPassword.setError("La contraseña no puede estar vacía");
            isValid = false;
        } else if (!Validators.isPasswordStrong(password)) {
            tilRegPassword.setError("Debe tener mín. 8 caracteres, mayúscula, minúscula, número " +
                    "y símbolo (@#$%^&+=!._*?~-)");
            isValid = false;
        }

        // Validación de confirmación
        if (TextUtils.isEmpty(repeatPassword)) {
            tilRegRepeatPassword.setError("Confirma tu contraseña");
            isValid = false;
        } else if (!password.equals(repeatPassword)) {
            tilRegRepeatPassword.setError("Las contraseñas no coinciden");
            isValid = false;
        }

        if (isValid) {
            btnRegSubmit.setEnabled(false);

            AppDatabase.databaseWriteExecutor.execute(() -> {
                User existingUser = db.userDao().getUserByEmail(email);
                if (existingUser != null) {
                    runOnUiThread(() -> {
                        btnRegSubmit.setEnabled(true);
                        tilRegEmail.setError("Este correo electrónico ya está registrado");
                        Toast.makeText(RegisterActivity.this, "El usuario ya existe", Toast.LENGTH_SHORT).show();
                    });
                    return;
                }

                User newUser = new User(name, email, password, "METRIC", System.currentTimeMillis());
                long newUserId = db.userDao().insertUser(newUser);

                runOnUiThread(() -> {
                    btnRegSubmit.setEnabled(true);

                    // 1. Sesión oficial corporativa mediante SessionManager
                    SessionManager sessionManager = new SessionManager(RegisterActivity.this);
                    sessionManager.createLoginSession(email, name);
                    sessionManager.setUnitSystem(SessionManager.UNIT_METRIC);

                    // 2. Persistencia complementaria del ID numérico para Room
                    getSharedPreferences("TitanTrackPrefs", MODE_PRIVATE)
                            .edit()
                            .putLong("logged_user_id", newUserId)
                            .apply();

                    Toast.makeText(RegisterActivity.this, "Cuenta creada con éxito", Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(RegisterActivity.this, DashboardActivity.class);
                    // Flags para limpiar la pila de actividades y evitar volver atrás con Back
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                });
            });
        }
    }
}