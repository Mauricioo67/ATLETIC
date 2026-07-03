package com.atleatas.proyecto.activities;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.atleatas.proyecto.R;
import com.atleatas.proyecto.model.Atleta;
import com.atleatas.proyecto.utils.AuthManager;
import com.atleatas.proyecto.utils.ErrorHandler;
import com.atleatas.proyecto.utils.BaseActivity;
import com.atleatas.proyecto.utils.CoachNameLoader;
import com.atleatas.proyecto.utils.FirestoreCallback;

public class AtletaProfileActivity extends BaseActivity {
    private EditText etEmail, etTelefono;
    private Atleta atletaActual;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_atleta_profile);

        setSupportActionBar(findViewById(R.id.toolbar));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        etEmail = findViewById(R.id.et_email);
        etTelefono = findViewById(R.id.et_telefono);

        cargarPerfil();

        findViewById(R.id.btn_guardar).setOnClickListener(v -> guardarCambios());
        findViewById(R.id.btn_cambiar_password).setOnClickListener(v -> {
            String email = getAuthManager().getCurrentUserEmail();
            if (email == null || email.isEmpty()) {
                Toast.makeText(this, R.string.no_hay_correo_asociado, Toast.LENGTH_SHORT).show();
                return;
            }
            getAuthManager().sendPasswordReset(email, new AuthManager.AuthCallback() {
                @Override
                public void onSuccess(com.google.firebase.auth.FirebaseUser user) {
                    Toast.makeText(AtletaProfileActivity.this, R.string.password_reset_enviado, Toast.LENGTH_SHORT).show();
                }
                @Override
                public void onError(Exception e) {
                    ErrorHandler.showError(AtletaProfileActivity.this, e);
                }
            });
        });
    }

    private void cargarPerfil() {
        String uid = getAuthManager().getCurrentUserId();
        if (uid == null) return;

        getContainer().atletaService.obtenerAtleta(uid, new FirestoreCallback<Atleta>() {
            @Override
            public void onSuccess(Atleta atleta) {
                if (atleta != null && !isFinishing()) {
                    atletaActual = atleta;
                    ((TextView) findViewById(R.id.tv_nombre)).setText(
                            atleta.getNombre() + " " + atleta.getApellido());
                    ((TextView) findViewById(R.id.tv_fecha_nacimiento)).setText(atleta.getFechaNacimiento());
                    ((TextView) findViewById(R.id.tv_categoria)).setText(
                            atleta.getCategoria() != null ? atleta.getCategoria().toString() : "");
                    ((TextView) findViewById(R.id.tv_nivel)).setText(
                            atleta.getNivel() != null ? atleta.getNivel().toString() : "");
                    etEmail.setText(atleta.getEmail());
                    etTelefono.setText(atleta.getTelefono());
                    CoachNameLoader.cargarNombreEntrenador(
                            getContainer().entrenadorService,
                            atleta.getEntrenadorId(),
                            nombre -> ((TextView) findViewById(R.id.tv_entrenador))
                                    .setText(getString(R.string.mi_entrenador, nombre)));
                }
            }

            @Override
            public void onError(Exception e) {
                ErrorHandler.showError(AtletaProfileActivity.this, e);
            }
        });
    }

    private void guardarCambios() {
        if (atletaActual == null) return;

        String nuevoEmail = etEmail.getText().toString().trim();
        String nuevoTelefono = etTelefono.getText().toString().trim();
        String emailActual = getAuthManager().getCurrentUserEmail();

        atletaActual.setTelefono(nuevoTelefono);
        atletaActual.setEmail(nuevoEmail);

        Runnable guardarFirestore = () -> {
            getContainer().atletaService.actualizarAtleta(atletaActual, new FirestoreCallback<Void>() {
                @Override
                public void onSuccess(Void result) {
                    Toast.makeText(AtletaProfileActivity.this, R.string.guardar_cambios, Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onError(Exception e) {
                    ErrorHandler.showError(AtletaProfileActivity.this, e);
                }
            });
        };

        if (nuevoEmail.equals(emailActual)) {
            guardarFirestore.run();
        } else {
            getAuthManager().updateEmail(nuevoEmail, new AuthManager.AuthCallback() {
                @Override
                public void onSuccess(com.google.firebase.auth.FirebaseUser user) {
                    guardarFirestore.run();
                }

                @Override
                public void onError(Exception e) {
                    Toast.makeText(AtletaProfileActivity.this, R.string.error_actualizar_email, Toast.LENGTH_LONG).show();
                }
            });
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
