package com.atleatas.proyecto.activities;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import com.atleatas.proyecto.R;
import com.atleatas.proyecto.enums.EstadoLesion;
import com.atleatas.proyecto.enums.Gravedad;
import com.atleatas.proyecto.model.Lesion;
import com.atleatas.proyecto.utils.BaseActivity;
import com.atleatas.proyecto.utils.DatePickerHelper;
import com.atleatas.proyecto.utils.ErrorHandler;
import com.atleatas.proyecto.utils.FirestoreCallback;

public class LesionFormActivity extends BaseActivity {
    private EditText etTipo, etDescripcion, etZona, etFechaLesion, etFechaRecuperacion, etNotas;
    private Spinner spGravedad, spEstado;
    private String editingId, atletaId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lesion_form);

        setSupportActionBar(findViewById(R.id.toolbar));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        etTipo = findViewById(R.id.et_tipo);
        etDescripcion = findViewById(R.id.et_descripcion);
        etZona = findViewById(R.id.et_zona);
        etFechaLesion = findViewById(R.id.et_fecha_lesion);
        etFechaRecuperacion = findViewById(R.id.et_fecha_recuperacion);
        etNotas = findViewById(R.id.et_notas);
        spGravedad = findViewById(R.id.sp_gravedad);
        spEstado = findViewById(R.id.sp_estado);

        spGravedad.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, Gravedad.values()));
        spEstado.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, EstadoLesion.values()));

        DatePickerHelper.setup(this, etFechaLesion);
        DatePickerHelper.setup(this, etFechaRecuperacion);

        editingId = getIntent().getStringExtra("id");
        atletaId = getIntent().getStringExtra("atleta_id");

        if (editingId != null) {
            if (getSupportActionBar() != null) getSupportActionBar().setTitle(R.string.editar_lesion);
            cargarLesion();
        }

        findViewById(R.id.btn_guardar).setOnClickListener(v -> guardarLesion());
        findViewById(R.id.btn_cancelar).setOnClickListener(v -> finish());
    }

    private void cargarLesion() {
        getContainer().lesionService.obtenerLesion(editingId, new FirestoreCallback<Lesion>() {
            @Override
            public void onSuccess(Lesion lesion) {
                if (lesion == null) return;
                etTipo.setText(lesion.getTipo());
                etDescripcion.setText(lesion.getDescripcion());
                etZona.setText(lesion.getZonaCorporal());
                etFechaLesion.setText(lesion.getFechaLesion());
                etFechaRecuperacion.setText(lesion.getFechaRecuperacion());
                etNotas.setText(lesion.getNotas());
                if (lesion.getGravedad() != null)
                    spGravedad.setSelection(lesion.getGravedad().ordinal());
                if (lesion.getEstado() != null)
                    spEstado.setSelection(lesion.getEstado().ordinal());
                atletaId = lesion.getAtletaId();
            }

            @Override
            public void onError(Exception e) {
                ErrorHandler.showError(LesionFormActivity.this, e);
            }
        });
    }

    private void guardarLesion() {
        String tipo = etTipo.getText().toString().trim();
        String descripcion = etDescripcion.getText().toString().trim();

        if (tipo.isEmpty()) {
            Toast.makeText(this, "Completa el tipo de lesión", Toast.LENGTH_SHORT).show();
            return;
        }

        Lesion lesion = new Lesion();
        lesion.setTipo(tipo);
        lesion.setDescripcion(descripcion);
        lesion.setZonaCorporal(etZona.getText().toString().trim());
        lesion.setFechaLesion(etFechaLesion.getText().toString().trim());
        lesion.setFechaRecuperacion(etFechaRecuperacion.getText().toString().trim());
        lesion.setNotas(etNotas.getText().toString().trim());
        lesion.setGravedad((Gravedad) spGravedad.getSelectedItem());
        lesion.setEstado((EstadoLesion) spEstado.getSelectedItem());
        lesion.setAtletaId(atletaId != null ? atletaId : "");
        String coachId = getAuthManager().getCurrentUserId();
        if (coachId == null) { Toast.makeText(this, "Sesión expirada", Toast.LENGTH_SHORT).show(); return; }
        lesion.setEntrenadorId(coachId);
        lesion.setFechaCreacion(System.currentTimeMillis());

        if (editingId != null) {
            lesion.setId(editingId);
            getContainer().lesionService.actualizarLesion(lesion, new FirestoreCallback<Void>() {
                @Override
                public void onSuccess(Void result) {
                    Toast.makeText(LesionFormActivity.this, R.string.lesion_actualizada, Toast.LENGTH_SHORT).show();
                    finish();
                }

                @Override
                public void onError(Exception e) {
                    ErrorHandler.showError(LesionFormActivity.this, e);
                }
            });
        } else {
            getContainer().lesionService.crearLesion(lesion, new FirestoreCallback<String>() {
                @Override
                public void onSuccess(String result) {
                    Toast.makeText(LesionFormActivity.this, R.string.lesion_creada, Toast.LENGTH_SHORT).show();
                    finish();
                }

                @Override
                public void onError(Exception e) {
                    ErrorHandler.showError(LesionFormActivity.this, e);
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
