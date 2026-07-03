package com.atleatas.proyecto.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import com.atleatas.proyecto.R;
import com.atleatas.proyecto.utils.AuthManager;
import com.atleatas.proyecto.utils.BaseActivity;
import com.atleatas.proyecto.utils.ErrorHandler;
import com.atleatas.proyecto.utils.FirestoreCallback;

public class LoginActivity extends BaseActivity {
    private com.google.android.material.textfield.TextInputEditText etEmail, etPassword;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        if (getAuthManager().isLoggedIn()) {
            redirigirUsuario();
            return;
        }

        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);

        findViewById(R.id.btn_login).setOnClickListener(v -> login());
        findViewById(R.id.tv_registrar).setOnClickListener(v ->
                startActivity(new Intent(this, RegistroActivity.class)));
    }

    private void login() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, R.string.completa_campos, Toast.LENGTH_SHORT).show();
            return;
        }

        getAuthManager().login(email, password, new AuthManager.AuthCallback() {
            @Override
            public void onSuccess(com.google.firebase.auth.FirebaseUser user) {
                redirigirUsuario();
            }

            @Override
            public void onError(Exception e) {
                ErrorHandler.showError(LoginActivity.this, e);
            }
        });
    }

    private void redirigirUsuario() {
        String uid = getAuthManager().getCurrentUserId();
        if (uid == null) return;

        getContainer().entrenadorService.obtenerEntrenador(uid, new FirestoreCallback<com.atleatas.proyecto.model.Entrenador>() {
            @Override
            public void onSuccess(com.atleatas.proyecto.model.Entrenador entrenador) {
                if (entrenador != null) {
                    startActivity(new Intent(LoginActivity.this, MainActivity.class));
                    finish();
                } else {
                    getContainer().atletaService.obtenerAtleta(uid, new FirestoreCallback<com.atleatas.proyecto.model.Atleta>() {
                        @Override
                        public void onSuccess(com.atleatas.proyecto.model.Atleta atleta) {
                            if (atleta != null) {
                                startActivity(new Intent(LoginActivity.this, AtletaHomeActivity.class));
                                finish();
                            } else {
                                getAuthManager().logout();
                                ErrorHandler.showError(LoginActivity.this, new Exception("USER_NOT_FOUND"));
                            }
                        }

                        @Override
                        public void onError(Exception e) {
                            getAuthManager().logout();
                            ErrorHandler.showError(LoginActivity.this, e);
                        }
                    });
                }
            }

            @Override
            public void onError(Exception e) {
                getAuthManager().logout();
                ErrorHandler.showError(LoginActivity.this, e);
            }
        });
    }
}
