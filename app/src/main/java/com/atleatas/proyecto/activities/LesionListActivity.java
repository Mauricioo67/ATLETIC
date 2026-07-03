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
import com.atleatas.proyecto.adapter.LesionAdapter;
import com.atleatas.proyecto.model.Lesion;
import com.atleatas.proyecto.utils.BaseActivity;
import com.atleatas.proyecto.utils.ErrorHandler;
import com.atleatas.proyecto.utils.FirestoreCallback;

import java.util.List;

public class LesionListActivity extends BaseActivity {
    private RecyclerView recyclerView;
    private LesionAdapter adapter;
    private String atletaId;
    private boolean readOnly;
    private SwipeRefreshLayout swipeRefresh;
    private ProgressBar progressBar;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lesion_list);

        setSupportActionBar(findViewById(R.id.toolbar));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        atletaId = getIntent().getStringExtra("atleta_id");
        readOnly = getIntent().getBooleanExtra("read_only", false);

        recyclerView = findViewById(R.id.recycler_lesiones);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        if (readOnly || atletaId == null) {
            findViewById(R.id.fab_add).setVisibility(android.view.View.GONE);
        } else {
            findViewById(R.id.fab_add).setOnClickListener(v -> {
                Intent intent = new Intent(this, LesionFormActivity.class);
                intent.putExtra("atleta_id", atletaId);
                startActivity(intent);
            });
        }

        swipeRefresh = findViewById(R.id.swipe_refresh);
        progressBar = findViewById(R.id.progress_bar);
        tvEmpty = findViewById(R.id.tv_empty);
        swipeRefresh.setOnRefreshListener(() -> cargarLesiones());
        progressBar.setVisibility(android.view.View.VISIBLE);

        cargarLesiones();
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarLesiones();
    }

    private void cargarLesiones() {
        FirestoreCallback<List<Lesion>> callback = new FirestoreCallback<List<Lesion>>() {
            @Override
            public void onSuccess(List<Lesion> result) {
                if (isFinishing()) return;
                progressBar.setVisibility(android.view.View.GONE);
                swipeRefresh.setRefreshing(false);
                if (result.isEmpty()) {
                    tvEmpty.setVisibility(android.view.View.VISIBLE);
                } else {
                    tvEmpty.setVisibility(android.view.View.GONE);
                }
                if (adapter == null) {
                    adapter = new LesionAdapter(result, lesion -> {
                        if (readOnly) {
                            new AlertDialog.Builder(LesionListActivity.this)
                                    .setTitle(lesion.getTipo())
                                    .setMessage("Zona: " + lesion.getZonaCorporal()
                                            + "\nGravedad: " + lesion.getGravedad()
                                            + "\nEstado: " + lesion.getEstado()
                                            + "\nFecha: " + lesion.getFechaLesion()
                                            + "\nDescripción: " + lesion.getDescripcion())
                                    .setPositiveButton("Cerrar", null)
                                    .show();
                        } else {
                            Intent intent = new Intent(LesionListActivity.this, LesionFormActivity.class);
                            intent.putExtra("id", lesion.getId());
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
                ErrorHandler.showError(LesionListActivity.this, e);
            }
        };

        String uid = getAuthManager().getCurrentUserId();
        getContainer().lesionService.listarConFiltro(atletaId, uid, callback);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
