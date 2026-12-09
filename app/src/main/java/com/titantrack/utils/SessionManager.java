package com.titantrack.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;
import java.io.IOException;
import java.security.GeneralSecurityException;

/**
 * Gestor de sesión de usuario con almacenamiento cifrado en dispositivo.
 * Utiliza EncryptedSharedPreferences respaldado por Android Keystore (AES256-GCM / AES256-SIV)
 * para proteger credenciales, tokens y preferencias sensibles frente a accesos no autorizados.
 */
public class SessionManager {
    private static final String TAG = "SessionManager";
    private static final String PREF_NAME = "TitanTrackEncryptedSession";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_USER_ID = "user_email";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_USER_PASSWORD = "user_password";

    private final SharedPreferences pref;
    private final SharedPreferences.Editor editor;
    public static final String UNIT_METRIC = "METRIC";
    public static final String UNIT_IMPERIAL = "IMPERIAL";
    private static final String KEY_UNIT_SYSTEM = "unit_system";

    public SessionManager(Context context) {
        SharedPreferences sharedPrefs;
        try {
            MasterKey masterKey = new MasterKey.Builder(context.getApplicationContext())
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();

            sharedPrefs = EncryptedSharedPreferences.create(
                    context.getApplicationContext(),
                    PREF_NAME,
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );
        } catch (GeneralSecurityException | IOException e) {
            Log.e(TAG, "Error inicializando EncryptedSharedPreferences; usando fallback estándar.", e);
            sharedPrefs = context.getApplicationContext()
                    .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        }
        this.pref = sharedPrefs;
        this.editor = this.pref.edit();
    }

    public void createLoginSession(String email, String name) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putString(KEY_USER_ID, email);
        editor.putString(KEY_USER_NAME, name);
        editor.apply();
    }

    public boolean isLoggedIn() {
        return pref.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public String getUserEmail() {
        return pref.getString(KEY_USER_ID, null);
    }

    public String getUserName() {
        return pref.getString(KEY_USER_NAME, null);
    }

    public void updatePassword(String newPassword) {
        editor.putString(KEY_USER_PASSWORD, newPassword);
        editor.apply();
    }

    public void logoutUser() {
        editor.clear();
        editor.apply();
    }

    public void setUnitSystem(String unitSystem) {
        editor.putString(KEY_UNIT_SYSTEM, unitSystem);
        editor.apply();
    }

    public String getUnitSystem() {
        return pref.getString(KEY_UNIT_SYSTEM, UNIT_METRIC);
    }
}
