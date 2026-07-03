package com.atleatas.proyecto.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import com.atleatas.proyecto.R;
import com.atleatas.proyecto.model.Entrenador;
import com.atleatas.proyecto.utils.BaseActivity;
import com.atleatas.proyecto.utils.ErrorHandler;
import com.atleatas.proyecto.utils.FirestoreCallback;

import java.util.List;

public class MainActivity extends BaseActivity {
    private TextView tvStatAtletas, tvStatPlanes, tvStatSesiones;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        setSupportActionBar(findViewById(R.id.toolbar));

        String uid = getAuthManager().getCurrentUserId();
        if (uid == null) {
            getAuthManager().logout();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        tvStatAtletas = findViewById(R.id.tv_stat_atletas);
        tvStatPlanes = findViewById(R.id.tv_stat_planes);
        tvStatSesiones = findViewById(R.id.tv_stat_sesiones);

        cargarEntrenador(uid);
        cargarStats(uid);

        findViewById(R.id.btn_atletas).setOnClickListener(v ->
                startActivity(new Intent(this, AtletaListActivity.class)));
        findViewById(R.id.btn_planes).setOnClickListener(v ->
                startActivity(new Intent(this, PlanListActivity.class)));
        findViewById(R.id.btn_sesiones).setOnClickListener(v ->
                startActivity(new Intent(this, SesionListActivity.class)));
        findViewById(R.id.btn_marcas).setOnClickListener(v ->
                startActivity(new Intent(this, MarcaListActivity.class)));
        findViewById(R.id.btn_observaciones).setOnClickListener(v ->
                startActivity(new Intent(this, ObservacionListActivity.class)));
        findViewById(R.id.btn_salud).setOnClickListener(v ->
                startActivity(new Intent(this, LesionListActivity.class)));
        findViewById(R.id.btn_cronometro).setOnClickListener(v ->
                startActivity(new Intent(this, CronometroActivity.class)));
        findViewById(R.id.btn_cerrar_sesion).setOnClickListener(v -> {
            getAuthManager().logout();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void cargarEntrenador(String uid) {
        getContainer().entrenadorService.obtenerEntrenador(uid, new FirestoreCallback<Entrenador>() {
            @Override
            public void onSuccess(Entrenador e) {
                if (e != null && !isFinishing()) {
                    ((TextView) findViewById(R.id.tv_saludo)).setText(
                            getString(R.string.saludo_entrenador, e.getNombre()));
                    if (getSupportActionBar() != null)
                        getSupportActionBar().setTitle("Panel de " + e.getNombre());
                }
            }

            @Override
            public void onError(Exception ex) {
                ErrorHandler.showError(MainActivity.this, ex);
            }
        });
    }

    private void cargarStats(String uid) {
        getContainer().atletaService.listarConFiltro(uid, new FirestoreCallback<List<com.atleatas.proyecto.model.Atleta>>() {
            @Override
            public void onSuccess(List<com.atleatas.proyecto.model.Atleta> result) {
                if (!isFinishing()) tvStatAtletas.setText(String.valueOf(result.size()));
            }

            @Override
            public void onError(Exception e) {
                ErrorHandler.showError(MainActivity.this, e);
            }
        });
        getContainer().planService.listarConFiltro(null, uid, new FirestoreCallback<List<com.atleatas.proyecto.model.PlanEntrenamiento>>() {
            @Override
            public void onSuccess(List<com.atleatas.proyecto.model.PlanEntrenamiento> result) {
                if (!isFinishing()) tvStatPlanes.setText(String.valueOf(result.size()));
            }

            @Override
            public void onError(Exception e) {
                ErrorHandler.showError(MainActivity.this, e);
            }
        });
        getContainer().sesionService.listarConFiltro(null, uid, new FirestoreCallback<List<com.atleatas.proyecto.model.SesionEntrenamiento>>() {
            @Override
            public void onSuccess(List<com.atleatas.proyecto.model.SesionEntrenamiento> result) {
                if (!isFinishing()) tvStatSesiones.setText(String.valueOf(result.size()));
            }

            @Override
            public void onError(Exception e) {
                ErrorHandler.showError(MainActivity.this, e);
            }
        });
    }
}
