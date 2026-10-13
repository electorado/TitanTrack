package com.titantrack.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.titantrack.R;
import java.util.regex.Pattern;

public class RegisterActivity extends AppCompatActivity {

    // Compilación única de la expresión regular de contraseña segura
    private static final Pattern PASSWORD_PATTERN = Pattern.compile(
            "^" +
                    "(?=.*[0-9])" +         // Al menos un dígito
                    "(?=.*[a-z])" +         // Al menos una minúscula
                    "(?=.*[A-Z])" +         // Al menos una mayúscula
                    "(?=.*[@#$%^&+=!._*?~-])" + // Al menos un carácter especial
                    ".{8,}" +               // Mínimo 8 caracteres
                    "$"
    );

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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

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
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilRegEmail.setError("Introduce un formato de correo válido");
            isValid = false;
        }

        // Validación de contraseña robusta
        if (TextUtils.isEmpty(password)) {
            tilRegPassword.setError("La contraseña no puede estar vacía");
            isValid = false;
        } else if (!isPasswordStrong(password)) {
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
            Intent intent = new Intent(RegisterActivity.this, DashboardActivity.class);
            startActivity(intent);
            finish();
        }
    }

    private boolean isPasswordStrong(String password) {
        return PASSWORD_PATTERN.matcher(password).matches();
    }
}