package com.atleatas.proyecto.activities;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import com.atleatas.proyecto.R;
import com.atleatas.proyecto.model.ObservacionTecnica;
import com.atleatas.proyecto.utils.BaseActivity;
import com.atleatas.proyecto.utils.DatePickerHelper;
import com.atleatas.proyecto.utils.ErrorHandler;
import com.atleatas.proyecto.utils.FirestoreCallback;

public class ObservacionFormActivity extends BaseActivity {
    private EditText etAspecto, etObservacion, etRecomendacion, etFecha;
    private String editingId, atletaId, sesionId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_observacion_form);

        etAspecto = findViewById(R.id.et_aspecto);
        etObservacion = findViewById(R.id.et_observacion);
        etRecomendacion = findViewById(R.id.et_recomendacion);
        etFecha = findViewById(R.id.et_fecha);

        setSupportActionBar(findViewById(R.id.toolbar));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        DatePickerHelper.setup(this, etFecha);

        editingId = getIntent().getStringExtra("id");
        atletaId = getIntent().getStringExtra("atleta_id");
        sesionId = getIntent().getStringExtra("sesion_id");

        if (editingId != null) {
            cargarObservacion();
        }

        findViewById(R.id.btn_guardar).setOnClickListener(v -> guardarObservacion());
        findViewById(R.id.btn_cancelar).setOnClickListener(v -> finish());
    }

    private void cargarObservacion() {
        getContainer().observacionService.obtenerObservacion(editingId, new FirestoreCallback<ObservacionTecnica>() {
            @Override
            public void onSuccess(ObservacionTecnica obs) {
                etAspecto.setText(obs.getAspecto());
                etObservacion.setText(obs.getObservacion());
                etRecomendacion.setText(obs.getRecomendacion());
                etFecha.setText(obs.getFecha());
                atletaId = obs.getAtletaId();
                sesionId = obs.getSesionId();
            }

            @Override
            public void onError(Exception e) {
                ErrorHandler.showError(ObservacionFormActivity.this, e);
            }
        });
    }

    private void guardarObservacion() {
        ObservacionTecnica obs = new ObservacionTecnica();
        obs.setAspecto(etAspecto.getText().toString().trim());
        obs.setObservacion(etObservacion.getText().toString().trim());
        obs.setRecomendacion(etRecomendacion.getText().toString().trim());
        obs.setFecha(etFecha.getText().toString().trim());
        obs.setAtletaId(atletaId != null ? atletaId : "");
        obs.setSesionId(sesionId != null ? sesionId : "");
        String coachId = getAuthManager().getCurrentUserId();
        if (coachId == null) { Toast.makeText(this, "Sesión expirada", Toast.LENGTH_SHORT).show(); return; }
        obs.setEntrenadorId(coachId);

        if (editingId != null) {
            obs.setId(editingId);
            getContainer().observacionService.actualizarObservacion(obs, new FirestoreCallback<Void>() {
                @Override
                public void onSuccess(Void result) {
                    Toast.makeText(ObservacionFormActivity.this, R.string.observacion_actualizada, Toast.LENGTH_SHORT).show();
                    finish();
                }

                @Override
                public void onError(Exception e) {
                    ErrorHandler.showError(ObservacionFormActivity.this, e);
                }
            });
        } else {
            getContainer().observacionService.crearObservacion(obs, new FirestoreCallback<String>() {
                @Override
                public void onSuccess(String result) {
                    Toast.makeText(ObservacionFormActivity.this, R.string.observacion_creada, Toast.LENGTH_SHORT).show();
                    finish();
                }

                @Override
                public void onError(Exception e) {
                    ErrorHandler.showError(ObservacionFormActivity.this, e);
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
