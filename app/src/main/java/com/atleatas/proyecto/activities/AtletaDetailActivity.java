package com.atleatas.proyecto.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import com.atleatas.proyecto.R;
import com.atleatas.proyecto.model.Atleta;
import com.atleatas.proyecto.utils.AgeCalculator;
import com.atleatas.proyecto.utils.ErrorHandler;
import com.atleatas.proyecto.utils.BaseActivity;
import com.atleatas.proyecto.utils.CoachNameLoader;
import com.atleatas.proyecto.utils.FirestoreCallback;

public class AtletaDetailActivity extends BaseActivity {
    private String atletaId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_atleta_detail);

        setSupportActionBar(findViewById(R.id.toolbar));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        atletaId = getIntent().getStringExtra("atleta_id");
        if (atletaId == null) {
            finish();
            return;
        }

        getContainer().atletaService.obtenerAtleta(atletaId, new FirestoreCallback<Atleta>() {
            @Override
            public void onSuccess(Atleta atleta) {
                if (atleta == null || isFinishing()) return;
                if (getSupportActionBar() != null)
                    getSupportActionBar().setTitle(atleta.getNombre() + " " + atleta.getApellido());
                ((TextView) findViewById(R.id.tv_nombre_completo)).setText(
                        atleta.getNombre() + " " + atleta.getApellido());
                ((TextView) findViewById(R.id.tv_fecha_nacimiento)).setText(atleta.getFechaNacimiento());
                ((TextView) findViewById(R.id.tv_edad)).setText(AgeCalculator.calcularEdad(atleta.getFechaNacimiento()) + " años");
                if (atleta.getCategoria() != null)
                    ((TextView) findViewById(R.id.tv_categoria)).setText(atleta.getCategoria().toString());
                if (atleta.getNivel() != null)
                    ((TextView) findViewById(R.id.tv_nivel)).setText(atleta.getNivel().toString());
                ((TextView) findViewById(R.id.tv_email)).setText(atleta.getEmail());
                ((TextView) findViewById(R.id.tv_telefono)).setText(atleta.getTelefono());
                ((TextView) findViewById(R.id.tv_estado)).setText(atleta.isActivo() ? getString(R.string.activo) : getString(R.string.inactivo));
                CoachNameLoader.cargarNombreEntrenador(
                        getContainer().entrenadorService,
                        atleta.getEntrenadorId(),
                        nombre -> ((TextView) findViewById(R.id.tv_entrenador))
                                .setText(getString(R.string.entrenador_a_cargo, nombre)));

                ((TextView) findViewById(R.id.tv_peso)).setText(atleta.getPeso() > 0 ? atleta.getPeso() + " kg" : "—");
                ((TextView) findViewById(R.id.tv_altura)).setText(atleta.getAltura() > 0 ? atleta.getAltura() + " cm" : "—");
                ((TextView) findViewById(R.id.tv_frecuencia)).setText(atleta.getFrecuenciaCardiaca() > 0 ? atleta.getFrecuenciaCardiaca() + " lpm" : "—");
                ((TextView) findViewById(R.id.tv_obs_medicas)).setText(
                        atleta.getObservacionesMedicas() != null ? atleta.getObservacionesMedicas() : "—");
                ((TextView) findViewById(R.id.tv_alergias)).setText(
                        atleta.getAlergias() != null ? atleta.getAlergias() : "—");
            }

            @Override
            public void onError(Exception e) {
                ErrorHandler.showError(AtletaDetailActivity.this, e);
            }
        });

        findViewById(R.id.btn_editar).setOnClickListener(v ->
                startActivity(new Intent(this, AtletaFormActivity.class).putExtra("id", atletaId)));
        findViewById(R.id.btn_planes).setOnClickListener(v ->
                startActivity(new Intent(this, PlanListActivity.class).putExtra("atleta_id", atletaId)));
        findViewById(R.id.btn_sesiones).setOnClickListener(v ->
                startActivity(new Intent(this, SesionListActivity.class).putExtra("atleta_id", atletaId)));
        findViewById(R.id.btn_marcas).setOnClickListener(v ->
                startActivity(new Intent(this, MarcaListActivity.class).putExtra("atleta_id", atletaId)));
        findViewById(R.id.btn_observaciones).setOnClickListener(v ->
                startActivity(new Intent(this, ObservacionListActivity.class).putExtra("atleta_id", atletaId)));
        findViewById(R.id.btn_salud).setOnClickListener(v ->
                startActivity(new Intent(this, LesionListActivity.class).putExtra("atleta_id", atletaId)));
        findViewById(R.id.btn_cronometro).setOnClickListener(v ->
                startActivity(new Intent(this, CronometroActivity.class).putExtra("atleta_id", atletaId)));
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
