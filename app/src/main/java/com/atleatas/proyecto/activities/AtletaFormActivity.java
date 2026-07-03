package com.atleatas.proyecto.activities;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.Toast;

import com.atleatas.proyecto.R;
import com.atleatas.proyecto.enums.Categoria;
import com.atleatas.proyecto.enums.Nivel;
import com.atleatas.proyecto.model.Atleta;
import com.atleatas.proyecto.utils.AccountCreationHelper;
import com.atleatas.proyecto.utils.BaseActivity;
import com.atleatas.proyecto.utils.DatePickerHelper;
import com.atleatas.proyecto.utils.ErrorHandler;
import com.atleatas.proyecto.utils.FirestoreCallback;

public class AtletaFormActivity extends BaseActivity {
    private EditText etNombre, etApellido, etFechaNacimiento, etEmail, etTelefono, etPassword;
    private EditText etPeso, etAltura, etFrecuencia, etObsMedicas, etAlergias;
    private Spinner spCategoria, spNivel;
    private Switch swActivo;
    private String editingId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_atleta_form);

        setSupportActionBar(findViewById(R.id.toolbar));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        etNombre = findViewById(R.id.et_nombre);
        etApellido = findViewById(R.id.et_apellido);
        etFechaNacimiento = findViewById(R.id.et_fecha_nacimiento);
        etEmail = findViewById(R.id.et_email);
        etTelefono = findViewById(R.id.et_telefono);
        etPassword = findViewById(R.id.et_password);
        etPeso = findViewById(R.id.et_peso);
        etAltura = findViewById(R.id.et_altura);
        etFrecuencia = findViewById(R.id.et_frecuencia);
        etObsMedicas = findViewById(R.id.et_obs_medicas);
        etAlergias = findViewById(R.id.et_alergias);
        spCategoria = findViewById(R.id.sp_categoria);
        spNivel = findViewById(R.id.sp_nivel);
        swActivo = findViewById(R.id.sw_activo);

        spCategoria.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, Categoria.values()));
        spNivel.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, Nivel.values()));

        DatePickerHelper.setup(this, etFechaNacimiento);

        editingId = getIntent().getStringExtra("id");
        if (editingId != null) {
            if (getSupportActionBar() != null) getSupportActionBar().setTitle(R.string.editar_atleta);
            etPassword.setVisibility(android.view.View.GONE);
            cargarAtleta();
        }

        findViewById(R.id.btn_guardar).setOnClickListener(v -> guardarAtleta());
        findViewById(R.id.btn_cancelar).setOnClickListener(v -> finish());
    }

    private void cargarAtleta() {
        getContainer().atletaService.obtenerAtleta(editingId, new FirestoreCallback<Atleta>() {
            @Override
            public void onSuccess(Atleta atleta) {
                if (atleta == null || isFinishing()) return;
                etNombre.setText(atleta.getNombre());
                etApellido.setText(atleta.getApellido());
                etFechaNacimiento.setText(atleta.getFechaNacimiento());
                etEmail.setText(atleta.getEmail());
                etTelefono.setText(atleta.getTelefono());
                if (atleta.getCategoria() != null)
                    spCategoria.setSelection(atleta.getCategoria().ordinal());
                if (atleta.getNivel() != null)
                    spNivel.setSelection(atleta.getNivel().ordinal());
                swActivo.setChecked(atleta.isActivo());
                if (atleta.getPeso() > 0) etPeso.setText(String.valueOf(atleta.getPeso()));
                if (atleta.getAltura() > 0) etAltura.setText(String.valueOf(atleta.getAltura()));
                if (atleta.getFrecuenciaCardiaca() > 0) etFrecuencia.setText(String.valueOf(atleta.getFrecuenciaCardiaca()));
                if (atleta.getObservacionesMedicas() != null) etObsMedicas.setText(atleta.getObservacionesMedicas());
                if (atleta.getAlergias() != null) etAlergias.setText(atleta.getAlergias());
            }

            @Override
            public void onError(Exception e) {
                ErrorHandler.showError(AtletaFormActivity.this, e);
            }
        });
    }

    private void guardarAtleta() {
        String nombre = etNombre.getText().toString().trim();
        String apellido = etApellido.getText().toString().trim();
        String fechaNac = etFechaNacimiento.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String telefono = etTelefono.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (nombre.isEmpty() || apellido.isEmpty() || fechaNac.isEmpty()) {
            Toast.makeText(this, R.string.completa_nombre_apellido_fecha, Toast.LENGTH_SHORT).show();
            return;
        }

        if (editingId == null && password.length() < 6) {
            Toast.makeText(this, "La contraseña debe tener al menos 6 caracteres", Toast.LENGTH_SHORT).show();
            return;
        }

        Atleta atleta = new Atleta();
        atleta.setNombre(nombre);
        atleta.setApellido(apellido);
        atleta.setFechaNacimiento(fechaNac);
        atleta.setEmail(email);
        atleta.setTelefono(telefono);
        atleta.setCategoria((Categoria) spCategoria.getSelectedItem());
        atleta.setNivel((Nivel) spNivel.getSelectedItem());
        atleta.setActivo(swActivo.isChecked());
        String coachId = getAuthManager().getCurrentUserId();
        if (coachId == null) { Toast.makeText(this, "Sesión expirada", Toast.LENGTH_SHORT).show(); return; }
        atleta.setEntrenadorId(coachId);
        try { atleta.setPeso(Double.parseDouble(etPeso.getText().toString().trim())); } catch (NumberFormatException e) { atleta.setPeso(0); }
        try { atleta.setAltura(Double.parseDouble(etAltura.getText().toString().trim())); } catch (NumberFormatException e) { atleta.setAltura(0); }
        try {
            int fc = Integer.parseInt(etFrecuencia.getText().toString().trim());
            atleta.setFrecuenciaCardiaca(fc);
            if (fc < 30 || fc > 220) {
                new androidx.appcompat.app.AlertDialog.Builder(this)
                        .setTitle("Frecuencia cardíaca")
                        .setMessage(R.string.salud_fuera_rango)
                        .setPositiveButton("Entendido", null)
                        .show();
            }
        } catch (NumberFormatException e) {
            atleta.setFrecuenciaCardiaca(0);
        }
        atleta.setObservacionesMedicas(etObsMedicas.getText().toString().trim());
        atleta.setAlergias(etAlergias.getText().toString().trim());

        if (editingId != null) {
            atleta.setId(editingId);
            getContainer().atletaService.actualizarAtleta(atleta, new FirestoreCallback<Void>() {
                @Override
                public void onSuccess(Void result) {
                    Toast.makeText(AtletaFormActivity.this, R.string.atleta_actualizado, Toast.LENGTH_SHORT).show();
                    finish();
                }

                @Override
                public void onError(Exception e) {
                    ErrorHandler.showError(AtletaFormActivity.this, e);
                }
            });
        } else {
            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, R.string.email_password_requeridos, Toast.LENGTH_SHORT).show();
                return;
            }

            AccountCreationHelper creationHelper = new AccountCreationHelper(this, getAuthManager());
            getContainer().authService.crearAtletaConAuth(atleta, email, password, new FirestoreCallback<String>() {
                @Override
                public void onSuccess(String uid) {
                    creationHelper.finalizarCreacion(email);
                }

                @Override
                public void onError(Exception e) {
                    ErrorHandler.showError(AtletaFormActivity.this, e);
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
