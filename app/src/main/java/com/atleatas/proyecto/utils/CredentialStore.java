package com.atleatas.proyecto.utils;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKeys;

import java.io.IOException;
import java.security.GeneralSecurityException;

public class CredentialStore {
    private static final String PREFS_NAME = "coach_credentials";
    private static final String KEY_EMAIL = "coach_email";
    private static final String KEY_PASSWORD = "coach_password";

    private final Context context;
    private SharedPreferences prefs;
    private String cachedEmail;
    private String cachedPassword;

    public CredentialStore(Context context) {
        this.context = context.getApplicationContext();
        cargar();
    }

    private SharedPreferences getPrefs() {
        if (prefs == null) {
            try {
                String masterKeyAlias = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC);
                prefs = EncryptedSharedPreferences.create(
                        PREFS_NAME,
                        masterKeyAlias,
                        context,
                        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
                );
            } catch (GeneralSecurityException | IOException e) {
                throw new RuntimeException("Fallo crítico de seguridad: no se pudo inicializar almacenamiento encriptado", e);
            }
        }
        return prefs;
    }

    private void cargar() {
        if (cachedEmail == null || cachedPassword == null) {
            SharedPreferences sp = getPrefs();
            cachedEmail = sp.getString(KEY_EMAIL, null);
            cachedPassword = sp.getString(KEY_PASSWORD, null);
        }
    }

    public void guardar(String email, String password) {
        cachedEmail = email;
        cachedPassword = password;
        getPrefs().edit()
                .putString(KEY_EMAIL, email)
                .putString(KEY_PASSWORD, password)
                .apply();
    }

    public void limpiar() {
        cachedEmail = null;
        cachedPassword = null;
        getPrefs().edit().clear().apply();
    }

    public String getEmail() {
        return cachedEmail;
    }

    public String getPassword() {
        return cachedPassword;
    }
}
