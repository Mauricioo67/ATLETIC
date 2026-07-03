package com.atleatas.proyecto.activities;

import android.os.Bundle;
import android.widget.TextView;

import com.atleatas.proyecto.R;
import com.atleatas.proyecto.model.Lesion;
import com.atleatas.proyecto.utils.BaseActivity;
import com.atleatas.proyecto.utils.ErrorHandler;
import com.atleatas.proyecto.utils.FirestoreCallback;

public class LesionDetailActivity extends BaseActivity {
    private String lesionId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lesion_detail);

        setSupportActionBar(findViewById(R.id.toolbar));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        lesionId = getIntent().getStringExtra("id");
        if (lesionId == null) {
            finish();
            return;
        }

        getContainer().lesionService.obtenerLesion(lesionId, new FirestoreCallback<Lesion>() {
            @Override
            public void onSuccess(Lesion lesion) {
                if (lesion == null || isFinishing()) return;
                if (getSupportActionBar() != null)
                    getSupportActionBar().setTitle(lesion.getTipo());
                ((TextView) findViewById(R.id.tv_tipo)).setText(lesion.getTipo());
                ((TextView) findViewById(R.id.tv_zona)).setText(lesion.getZonaCorporal());
                ((TextView) findViewById(R.id.tv_descripcion)).setText(lesion.getDescripcion());
                ((TextView) findViewById(R.id.tv_fecha_lesion)).setText(lesion.getFechaLesion());
                ((TextView) findViewById(R.id.tv_fecha_recuperacion)).setText(
                        lesion.getFechaRecuperacion() != null ? lesion.getFechaRecuperacion() : "—");
                if (lesion.getGravedad() != null)
                    ((TextView) findViewById(R.id.tv_gravedad)).setText(lesion.getGravedad().toString());
                if (lesion.getEstado() != null)
                    ((TextView) findViewById(R.id.tv_estado)).setText(lesion.getEstado().toString());
                ((TextView) findViewById(R.id.tv_notas)).setText(
                        lesion.getNotas() != null ? lesion.getNotas() : "—");
            }

            @Override
            public void onError(Exception e) {
                ErrorHandler.showError(LesionDetailActivity.this, e);
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
