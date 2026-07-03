package com.atleatas.proyecto.activities;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import com.atleatas.proyecto.R;
import com.atleatas.proyecto.enums.Etapa;
import com.atleatas.proyecto.model.PlanEntrenamiento;
import com.atleatas.proyecto.utils.BaseActivity;
import com.atleatas.proyecto.utils.DatePickerHelper;
import com.atleatas.proyecto.utils.ErrorHandler;
import com.atleatas.proyecto.utils.FirestoreCallback;

public class PlanFormActivity extends BaseActivity {
    private EditText etNombre, etDescripcion, etFechaInicio, etFechaFin;
    private Spinner spEtapa;
    private String editingId, atletaId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_plan_form);

        setSupportActionBar(findViewById(R.id.toolbar));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        etNombre = findViewById(R.id.et_nombre);
        etDescripcion = findViewById(R.id.et_descripcion);
        etFechaInicio = findViewById(R.id.et_fecha_inicio);
        etFechaFin = findViewById(R.id.et_fecha_fin);
        spEtapa = findViewById(R.id.sp_etapa);

        spEtapa.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, Etapa.values()));

        DatePickerHelper.setup(this, etFechaInicio);
        DatePickerHelper.setup(this, etFechaFin);

        editingId = getIntent().getStringExtra("id");
        atletaId = getIntent().getStringExtra("atleta_id");

        if (editingId != null) {
            cargarPlan();
        }

        findViewById(R.id.btn_guardar).setOnClickListener(v -> guardarPlan());
        findViewById(R.id.btn_cancelar).setOnClickListener(v -> finish());
    }

    private void cargarPlan() {
        getContainer().planService.obtenerPlan(editingId, new FirestoreCallback<PlanEntrenamiento>() {
            @Override
            public void onSuccess(PlanEntrenamiento plan) {
                etNombre.setText(plan.getNombre());
                etDescripcion.setText(plan.getDescripcion());
                etFechaInicio.setText(plan.getFechaInicio());
                etFechaFin.setText(plan.getFechaFin());
                if (plan.getEtapa() != null)
                    spEtapa.setSelection(plan.getEtapa().ordinal());
                atletaId = plan.getAtletaId();
            }

            @Override
            public void onError(Exception e) {
                ErrorHandler.showError(PlanFormActivity.this, e);
            }
        });
    }

    private void guardarPlan() {
        PlanEntrenamiento plan = new PlanEntrenamiento();
        plan.setNombre(etNombre.getText().toString().trim());
        plan.setDescripcion(etDescripcion.getText().toString().trim());
        plan.setFechaInicio(etFechaInicio.getText().toString().trim());
        plan.setFechaFin(etFechaFin.getText().toString().trim());
        plan.setEtapa((Etapa) spEtapa.getSelectedItem());
        plan.setAtletaId(atletaId != null ? atletaId : "");
        String coachId = getAuthManager().getCurrentUserId();
        if (coachId == null) { Toast.makeText(this, "Sesión expirada", Toast.LENGTH_SHORT).show(); return; }
        plan.setEntrenadorId(coachId);

        if (editingId != null) {
            plan.setId(editingId);
            getContainer().planService.actualizarPlan(plan, new FirestoreCallback<Void>() {
                @Override
                public void onSuccess(Void result) {
                    Toast.makeText(PlanFormActivity.this, R.string.plan_actualizado, Toast.LENGTH_SHORT).show();
                    finish();
                }

                @Override
                public void onError(Exception e) {
                    ErrorHandler.showError(PlanFormActivity.this, e);
                }
            });
        } else {
            getContainer().planService.crearPlan(plan, new FirestoreCallback<String>() {
                @Override
                public void onSuccess(String result) {
                    Toast.makeText(PlanFormActivity.this, R.string.plan_creado, Toast.LENGTH_SHORT).show();
                    finish();
                }

                @Override
                public void onError(Exception e) {
                    ErrorHandler.showError(PlanFormActivity.this, e);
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
