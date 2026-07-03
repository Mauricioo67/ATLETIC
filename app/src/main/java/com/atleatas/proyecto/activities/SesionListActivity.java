package com.atleatas.proyecto.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.atleatas.proyecto.R;
import com.atleatas.proyecto.adapter.SesionEntrenamientoAdapter;
import com.atleatas.proyecto.model.SesionEntrenamiento;
import com.atleatas.proyecto.utils.BaseActivity;
import com.atleatas.proyecto.utils.ErrorHandler;
import com.atleatas.proyecto.utils.FirestoreCallback;

import java.util.List;

public class SesionListActivity extends BaseActivity {
    private RecyclerView recyclerView;
    private SesionEntrenamientoAdapter adapter;
    private String atletaId;
    private boolean readOnly;
    private SwipeRefreshLayout swipeRefresh;
    private ProgressBar progressBar;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sesion_list);

        setSupportActionBar(findViewById(R.id.toolbar));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        atletaId = getIntent().getStringExtra("atleta_id");
        readOnly = getIntent().getBooleanExtra("read_only", false);

        recyclerView = findViewById(R.id.recycler_sesiones);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        if (readOnly || atletaId == null) {
            findViewById(R.id.fab_add).setVisibility(android.view.View.GONE);
        } else {
            findViewById(R.id.fab_add).setOnClickListener(v -> {
                Intent intent = new Intent(this, SesionFormActivity.class);
                intent.putExtra("atleta_id", atletaId);
                startActivity(intent);
            });
        }

        swipeRefresh = findViewById(R.id.swipe_refresh);
        progressBar = findViewById(R.id.progress_bar);
        tvEmpty = findViewById(R.id.tv_empty);
        swipeRefresh.setOnRefreshListener(() -> cargarSesiones());
        progressBar.setVisibility(android.view.View.VISIBLE);

        cargarSesiones();
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarSesiones();
    }

    private void cargarSesiones() {
        FirestoreCallback<List<SesionEntrenamiento>> callback = new FirestoreCallback<List<SesionEntrenamiento>>() {
            @Override
            public void onSuccess(List<SesionEntrenamiento> result) {
                if (isFinishing()) return;
                progressBar.setVisibility(android.view.View.GONE);
                swipeRefresh.setRefreshing(false);
                if (result.isEmpty()) {
                    tvEmpty.setVisibility(android.view.View.VISIBLE);
                } else {
                    tvEmpty.setVisibility(android.view.View.GONE);
                }
                if (adapter == null) {
                    adapter = new SesionEntrenamientoAdapter(result, sesion -> {
                        if (readOnly) {
                            new AlertDialog.Builder(SesionListActivity.this)
                                    .setTitle("Sesión del " + sesion.getFecha())
                                    .setMessage("Descripción: " + sesion.getDescripcion()
                                            + "\nDuración: " + sesion.getDuracionMinutos() + " min"
                                            + "\nUbicación: " + sesion.getDireccion()
                                            + "\nNotas: " + sesion.getNotas())
                                    .setPositiveButton("Cerrar", null)
                                    .show();
                        } else {
                            Intent intent = new Intent(SesionListActivity.this, SesionFormActivity.class);
                            intent.putExtra("id", sesion.getId());
                            startActivity(intent);
                        }
                    });
                    recyclerView.setAdapter(adapter);
                } else {
                    adapter.actualizarDatos(result);
                }
            }

            @Override
            public void onError(Exception e) {
                progressBar.setVisibility(android.view.View.GONE);
                swipeRefresh.setRefreshing(false);
                ErrorHandler.showError(SesionListActivity.this, e);
            }
        };

        String uid = getAuthManager().getCurrentUserId();
        getContainer().sesionService.listarConFiltro(atletaId, uid, callback);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
