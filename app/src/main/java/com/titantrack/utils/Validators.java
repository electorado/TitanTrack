package com.titantrack.utils;

import android.text.TextUtils;
import android.util.Patterns;

import java.util.regex.Pattern;

public class Validators {

    // Compilación única de reglas para contraseña segura
    private static final Pattern PASSWORD_PATTERN = Pattern.compile(
            "^" +
                    "(?=.*[0-9])" +         // Al menos un dígito
                    "(?=.*[a-z])" +         // Al menos una minúscula
                    "(?=.*[A-Z])" +         // Al menos una mayúscula
                    "(?=.*[@#$%^&+=!._*?~-])" + // Al menos un carácter especial
                    ".{8,}" +               // Mínimo 8 caracteres
                    "$"
    );

    private Validators() {
        throw new UnsupportedOperationException("Las clases utilitarias no se pueden o deben instanciar");
    }
    public static boolean isValidEmail(CharSequence email) {
        return !TextUtils.isEmpty(email) && Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }
    public static boolean isPasswordStrong(String password) {
        return PASSWORD_PATTERN.matcher(password).matches();
    }
}
