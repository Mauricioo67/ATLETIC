package com.atleatas.proyecto.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import com.atleatas.proyecto.R;
import com.atleatas.proyecto.model.Entrenador;
import com.atleatas.proyecto.utils.AuthManager;
import com.atleatas.proyecto.utils.BaseActivity;
import com.atleatas.proyecto.utils.ErrorHandler;
import com.atleatas.proyecto.utils.FirestoreCallback;

public class RegistroActivity extends BaseActivity {
    private com.google.android.material.textfield.TextInputEditText etNombre, etEmail, etPassword, etConfirmPassword;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro);

        setSupportActionBar(findViewById(R.id.toolbar));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        etNombre = findViewById(R.id.et_nombre);
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        etConfirmPassword = findViewById(R.id.et_confirm_password);

        findViewById(R.id.btn_registrar).setOnClickListener(v -> registrar());
        findViewById(R.id.tv_login).setOnClickListener(v -> {
            startActivity(new Intent(RegistroActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void registrar() {
        String nombre = etNombre.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirm = etConfirmPassword.getText().toString().trim();

        if (nombre.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, R.string.completa_campos, Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirm)) {
            Toast.makeText(this, R.string.password_no_coinciden, Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 6) {
            Toast.makeText(this, "La contraseña debe tener al menos 6 caracteres", Toast.LENGTH_SHORT).show();
            return;
        }

        getAuthManager().register(email, password, new AuthManager.AuthCallback() {
            @Override
            public void onSuccess(com.google.firebase.auth.FirebaseUser user) {
                Entrenador entrenador = new Entrenador();
                entrenador.setId(user.getUid());
                entrenador.setNombre(nombre);
                entrenador.setEmail(email);

                getContainer().entrenadorService.crearEntrenador(entrenador, new FirestoreCallback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        Toast.makeText(RegistroActivity.this, R.string.registro_exitoso, Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(RegistroActivity.this, MainActivity.class));
                        finish();
                    }

                    @Override
                    public void onError(Exception e) {
                        ErrorHandler.showError(RegistroActivity.this, e);
                    }
                });
            }

            @Override
            public void onError(Exception e) {
                ErrorHandler.showError(RegistroActivity.this, e);
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
