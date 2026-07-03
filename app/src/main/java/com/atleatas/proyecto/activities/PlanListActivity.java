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
import com.atleatas.proyecto.adapter.PlanEntrenamientoAdapter;
import com.atleatas.proyecto.model.PlanEntrenamiento;
import com.atleatas.proyecto.utils.BaseActivity;
import com.atleatas.proyecto.utils.ErrorHandler;
import com.atleatas.proyecto.utils.FirestoreCallback;

import java.util.List;

public class PlanListActivity extends BaseActivity {
    private RecyclerView recyclerView;
    private PlanEntrenamientoAdapter adapter;
    private String atletaId;
    private boolean readOnly;
    private SwipeRefreshLayout swipeRefresh;
    private ProgressBar progressBar;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_plan_list);

        setSupportActionBar(findViewById(R.id.toolbar));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        atletaId = getIntent().getStringExtra("atleta_id");
        readOnly = getIntent().getBooleanExtra("read_only", false);

        recyclerView = findViewById(R.id.recycler_planes);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        if (readOnly || atletaId == null) {
            findViewById(R.id.fab_add).setVisibility(android.view.View.GONE);
        } else {
            findViewById(R.id.fab_add).setOnClickListener(v -> {
                Intent intent = new Intent(this, PlanFormActivity.class);
                intent.putExtra("atleta_id", atletaId);
                startActivity(intent);
            });
        }

        swipeRefresh = findViewById(R.id.swipe_refresh);
        progressBar = findViewById(R.id.progress_bar);
        tvEmpty = findViewById(R.id.tv_empty);
        swipeRefresh.setOnRefreshListener(() -> cargarPlanes());
        progressBar.setVisibility(android.view.View.VISIBLE);

        cargarPlanes();
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarPlanes();
    }

    private void cargarPlanes() {
        FirestoreCallback<List<PlanEntrenamiento>> callback = new FirestoreCallback<List<PlanEntrenamiento>>() {
            @Override
            public void onSuccess(List<PlanEntrenamiento> result) {
                if (isFinishing()) return;
                progressBar.setVisibility(android.view.View.GONE);
                swipeRefresh.setRefreshing(false);
                if (result.isEmpty()) {
                    tvEmpty.setVisibility(android.view.View.VISIBLE);
                } else {
                    tvEmpty.setVisibility(android.view.View.GONE);
                }
                if (adapter == null) {
                    adapter = new PlanEntrenamientoAdapter(result, plan -> {
                        if (readOnly) {
                            new AlertDialog.Builder(PlanListActivity.this)
                                    .setTitle(plan.getNombre())
                                    .setMessage("Descripción: " + plan.getDescripcion()
                                            + "\nFecha inicio: " + plan.getFechaInicio()
                                            + "\nFecha fin: " + plan.getFechaFin()
                                            + "\nEtapa: " + plan.getEtapa())
                                    .setPositiveButton("Cerrar", null)
                                    .show();
                        } else {
                            Intent intent = new Intent(PlanListActivity.this, PlanFormActivity.class);
                            intent.putExtra("id", plan.getId());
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
                ErrorHandler.showError(PlanListActivity.this, e);
            }
        };

        String uid = getAuthManager().getCurrentUserId();
        getContainer().planService.listarConFiltro(atletaId, uid, callback);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
