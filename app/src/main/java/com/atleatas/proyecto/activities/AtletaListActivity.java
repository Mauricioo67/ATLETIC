package com.atleatas.proyecto.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.atleatas.proyecto.R;
import com.atleatas.proyecto.adapter.AtletaAdapter;
import com.atleatas.proyecto.model.Atleta;
import com.atleatas.proyecto.utils.ErrorHandler;

import com.atleatas.proyecto.utils.BaseActivity;
import com.atleatas.proyecto.utils.FirestoreCallback;

import java.util.List;

public class AtletaListActivity extends BaseActivity {
    private RecyclerView recyclerView;
    private AtletaAdapter adapter;
    private boolean readOnly;
    private SwipeRefreshLayout swipeRefresh;
    private ProgressBar progressBar;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_atleta_list);

        setSupportActionBar(findViewById(R.id.toolbar));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        readOnly = getIntent().getBooleanExtra("read_only", false);

        recyclerView = findViewById(R.id.recycler_atletas);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        if (readOnly) {
            findViewById(R.id.fab_add).setVisibility(android.view.View.GONE);
        } else {
            findViewById(R.id.fab_add).setOnClickListener(v ->
                    startActivity(new Intent(this, AtletaFormActivity.class)));
        }

        swipeRefresh = findViewById(R.id.swipe_refresh);
        progressBar = findViewById(R.id.progress_bar);
        tvEmpty = findViewById(R.id.tv_empty);
        swipeRefresh.setOnRefreshListener(() -> cargarAtletas());
        progressBar.setVisibility(android.view.View.VISIBLE);

        cargarAtletas();
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarAtletas();
    }

    private void cargarAtletas() {
        String uid = getAuthManager().getCurrentUserId();
        FirestoreCallback<List<Atleta>> callback = new FirestoreCallback<List<Atleta>>() {
            @Override
            public void onSuccess(List<Atleta> result) {
                if (isFinishing()) return;
                progressBar.setVisibility(android.view.View.GONE);
                swipeRefresh.setRefreshing(false);
                if (result.isEmpty()) {
                    tvEmpty.setVisibility(android.view.View.VISIBLE);
                } else {
                    tvEmpty.setVisibility(android.view.View.GONE);
                }
                if (adapter == null) {
                    adapter = new AtletaAdapter(result, atleta -> {
                        if (readOnly) {
                            String info = atleta.getNombre() + " " + atleta.getApellido();
                            if (atleta.getNivel() != null) info += " (" + atleta.getNivel() + ")";
                            Toast.makeText(AtletaListActivity.this, info, Toast.LENGTH_SHORT).show();
                        } else {
                            Intent intent = new Intent(AtletaListActivity.this, AtletaDetailActivity.class);
                            intent.putExtra("atleta_id", atleta.getId());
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
                ErrorHandler.showError(AtletaListActivity.this, e);
            }
        };

        getContainer().atletaService.listarConFiltro(uid, callback);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
