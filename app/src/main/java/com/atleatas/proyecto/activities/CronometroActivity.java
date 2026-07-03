package com.atleatas.proyecto.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.TextView;

import com.atleatas.proyecto.R;
import com.atleatas.proyecto.utils.BaseActivity;

import java.util.Locale;

public class CronometroActivity extends BaseActivity {
    private TextView tvTiempo;
    private Button btnIniciar, btnReiniciar, btnGuardar;
    private Handler handler;
    private Runnable runnable;
    private long startTime, elapsedTime;
    private boolean running;
    private boolean readOnly;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cronometro);

        setSupportActionBar(findViewById(R.id.toolbar));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        readOnly = getIntent().getBooleanExtra("read_only", false);

        tvTiempo = findViewById(R.id.tv_tiempo);
        btnIniciar = findViewById(R.id.btn_iniciar);
        btnReiniciar = findViewById(R.id.btn_reiniciar);
        btnGuardar = findViewById(R.id.btn_guardar);

        if (readOnly) {
            btnGuardar.setVisibility(android.view.View.GONE);
        }

        handler = new Handler(Looper.getMainLooper());

        btnIniciar.setOnClickListener(v -> {
            if (running) {
                pausar();
            } else {
                iniciar();
            }
        });

        btnReiniciar.setOnClickListener(v -> reiniciar());
        btnGuardar.setOnClickListener(v -> guardarMarca());
    }

    private void iniciar() {
        if (!running) {
            startTime = System.currentTimeMillis() - elapsedTime;
            runnable = new Runnable() {
                @Override
                public void run() {
                    elapsedTime = System.currentTimeMillis() - startTime;
                    actualizarDisplay();
                    handler.postDelayed(this, 10);
                }
            };
            handler.post(runnable);
            running = true;
            btnIniciar.setText(R.string.pausar);
        }
    }

    private void pausar() {
        if (running) {
            handler.removeCallbacks(runnable);
            running = false;
            btnIniciar.setText(R.string.continuar);
        }
    }

    private void reiniciar() {
        handler.removeCallbacks(runnable);
        running = false;
        elapsedTime = 0;
        actualizarDisplay();
        btnIniciar.setText(R.string.iniciar);
    }

    private void actualizarDisplay() {
        int minutos = (int) (elapsedTime / 60000);
        int segundos = (int) ((elapsedTime % 60000) / 1000);
        int centesimas = (int) ((elapsedTime % 1000) / 10);
        tvTiempo.setText(String.format(Locale.getDefault(), "%02d:%02d.%02d", minutos, segundos, centesimas));
    }

    private void guardarMarca() {
        if (elapsedTime == 0) return;
        Intent intent = new Intent(this, MarcaFormActivity.class);
        intent.putExtra("tiempo_cronometro", tvTiempo.getText().toString());
        String atletaId = getIntent().getStringExtra("atleta_id");
        if (atletaId != null) {
            intent.putExtra("atleta_id", atletaId);
        }
        startActivity(intent);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (running) {
            pausar();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
