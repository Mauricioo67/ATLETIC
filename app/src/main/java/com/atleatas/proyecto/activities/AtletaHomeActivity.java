package com.atleatas.proyecto.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import com.atleatas.proyecto.R;
import com.atleatas.proyecto.model.Atleta;
import com.atleatas.proyecto.utils.ErrorHandler;

import com.atleatas.proyecto.utils.BaseActivity;
import com.atleatas.proyecto.utils.CoachNameLoader;
import com.atleatas.proyecto.utils.FirestoreCallback;

public class AtletaHomeActivity extends BaseActivity {
    private String atletaId;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_atleta_home);

        setSupportActionBar(findViewById(R.id.toolbar));

        atletaId = getAuthManager().getCurrentUserId();
        if (atletaId == null) {
            getAuthManager().logout();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        cargarAtleta();

        findViewById(R.id.btn_perfil).setOnClickListener(v ->
                startActivity(new Intent(this, AtletaProfileActivity.class)));
        findViewById(R.id.btn_planes).setOnClickListener(v ->
                startActivity(new Intent(this, PlanListActivity.class)
                        .putExtra("atleta_id", atletaId)
                        .putExtra("read_only", true)));
        findViewById(R.id.btn_sesiones).setOnClickListener(v ->
                startActivity(new Intent(this, SesionListActivity.class)
                        .putExtra("atleta_id", atletaId)
                        .putExtra("read_only", true)));
        findViewById(R.id.btn_marcas).setOnClickListener(v ->
                startActivity(new Intent(this, MarcaListActivity.class)
                        .putExtra("atleta_id", atletaId)
                        .putExtra("read_only", true)));
        findViewById(R.id.btn_observaciones).setOnClickListener(v ->
                startActivity(new Intent(this, ObservacionListActivity.class)
                        .putExtra("atleta_id", atletaId)
                        .putExtra("read_only", true)));
        findViewById(R.id.btn_salud).setOnClickListener(v ->
                startActivity(new Intent(this, LesionListActivity.class)
                        .putExtra("atleta_id", atletaId)
                        .putExtra("read_only", true)));
        findViewById(R.id.btn_cronometro).setOnClickListener(v ->
                startActivity(new Intent(this, CronometroActivity.class)
                        .putExtra("atleta_id", atletaId)
                        .putExtra("read_only", true)));
        findViewById(R.id.btn_cerrar_sesion).setOnClickListener(v -> {
            getAuthManager().logout();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void cargarAtleta() {
        getContainer().atletaService.obtenerAtleta(atletaId, new FirestoreCallback<Atleta>() {
            @Override
            public void onSuccess(Atleta atleta) {
                if (atleta != null && !isFinishing()) {
                    ((TextView) findViewById(R.id.tv_saludo)).setText(
                            getString(R.string.saludo_atleta, atleta.getNombre()));
                    if (getSupportActionBar() != null) {
                        getSupportActionBar().setTitle(atleta.getNombre() + " " + atleta.getApellido());
                    }
                    CoachNameLoader.cargarNombreEntrenador(
                            getContainer().entrenadorService,
                            atleta.getEntrenadorId(),
                            nombre -> ((TextView) findViewById(R.id.tv_entrenador))
                                    .setText(getString(R.string.mi_entrenador, nombre)));

                    ((TextView) findViewById(R.id.tv_peso)).setText(atleta.getPeso() > 0 ? atleta.getPeso() + " kg" : "—");
                    ((TextView) findViewById(R.id.tv_altura)).setText(atleta.getAltura() > 0 ? atleta.getAltura() + " cm" : "—");
                    ((TextView) findViewById(R.id.tv_frecuencia)).setText(atleta.getFrecuenciaCardiaca() > 0 ? atleta.getFrecuenciaCardiaca() + " lpm" : "—");
                    ((TextView) findViewById(R.id.tv_obs_medicas)).setText(
                            atleta.getObservacionesMedicas() != null ? atleta.getObservacionesMedicas() : "—");
                    ((TextView) findViewById(R.id.tv_alergias)).setText(
                            atleta.getAlergias() != null ? atleta.getAlergias() : "—");
                }
            }

            @Override
            public void onError(Exception e) {
                ErrorHandler.showError(AtletaHomeActivity.this, e);
            }
        });
    }
}
