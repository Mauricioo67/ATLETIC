package com.atleatas.proyecto.activities;

import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;

import com.atleatas.proyecto.R;
import com.atleatas.proyecto.model.SesionEntrenamiento;
import com.atleatas.proyecto.utils.BaseActivity;
import com.atleatas.proyecto.utils.DatePickerHelper;
import com.atleatas.proyecto.utils.ErrorHandler;
import com.atleatas.proyecto.utils.FirestoreCallback;
import com.atleatas.proyecto.utils.LocationHelper;
import com.atleatas.proyecto.utils.PermissionChecker;

public class SesionFormActivity extends BaseActivity {
    private EditText etDescripcion, etFecha, etDuracion, etNotas, etUbicacion;
    private String editingId, atletaId;
    private double latitud, longitud;
    private Thread hiloGps;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sesion_form);

        setSupportActionBar(findViewById(R.id.toolbar));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        etDescripcion = findViewById(R.id.et_descripcion);
        etFecha = findViewById(R.id.et_fecha);
        etDuracion = findViewById(R.id.et_duracion);
        etNotas = findViewById(R.id.et_notas);
        etUbicacion = findViewById(R.id.et_ubicacion);

        DatePickerHelper.setup(this, etFecha);

        editingId = getIntent().getStringExtra("id");
        atletaId = getIntent().getStringExtra("atleta_id");

        if (editingId != null) {
            cargarSesion();
        }

        findViewById(R.id.btn_obtener_ubicacion).setOnClickListener(v -> obtenerUbicacion());
        findViewById(R.id.btn_guardar).setOnClickListener(v -> guardarSesion());
        findViewById(R.id.btn_cancelar).setOnClickListener(v -> finish());
    }

    private void cargarSesion() {
        getContainer().sesionService.obtenerSesion(editingId, new FirestoreCallback<SesionEntrenamiento>() {
            @Override
            public void onSuccess(SesionEntrenamiento sesion) {
                etDescripcion.setText(sesion.getDescripcion());
                etFecha.setText(sesion.getFecha());
                etDuracion.setText(String.valueOf(sesion.getDuracionMinutos()));
                etNotas.setText(sesion.getNotas());
                etUbicacion.setText(sesion.getDireccion());
                latitud = sesion.getUbicacionLatitud();
                longitud = sesion.getUbicacionLongitud();
                atletaId = sesion.getAtletaId();
            }

            @Override
            public void onError(Exception e) {
                ErrorHandler.showError(SesionFormActivity.this, e);
            }
        });
    }

    private void obtenerUbicacion() {
        if (!PermissionChecker.hasLocationPermission(this)) {
            ActivityCompat.requestPermissions(this,
                    new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION}, 100);
            return;
        }
        ejecutarGps();
    }

    private void ejecutarGps() {
        hiloGps = LocationHelper.ejecutarGps(this, new LocationHelper.LocationCallback() {
            @Override
            public void onLocationObtained(double lat, double lng, String direccion) {
                latitud = lat;
                longitud = lng;
                etUbicacion.setText(direccion);
            }

            @Override
            public void onError(String error) {
                Toast.makeText(SesionFormActivity.this, error, Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (hiloGps != null) hiloGps.interrupt();
    }

    private void guardarSesion() {
        SesionEntrenamiento sesion = new SesionEntrenamiento();
        sesion.setDescripcion(etDescripcion.getText().toString().trim());
        sesion.setFecha(etFecha.getText().toString().trim());
        try {
            sesion.setDuracionMinutos(Integer.parseInt(etDuracion.getText().toString().trim()));
        } catch (NumberFormatException e) {
            sesion.setDuracionMinutos(0);
        }
        sesion.setNotas(etNotas.getText().toString().trim());
        sesion.setDireccion(etUbicacion.getText().toString().trim());
        sesion.setUbicacionLatitud(latitud);
        sesion.setUbicacionLongitud(longitud);
        sesion.setAtletaId(atletaId != null ? atletaId : "");
        String coachId = getAuthManager().getCurrentUserId();
        if (coachId == null) { Toast.makeText(this, "Sesión expirada", Toast.LENGTH_SHORT).show(); return; }
        sesion.setEntrenadorId(coachId);
        sesion.setCompletada(false);
        sesion.setPlanId("");

        if (editingId != null) {
            sesion.setId(editingId);
            getContainer().sesionService.actualizarSesion(sesion, new FirestoreCallback<Void>() {
                @Override
                public void onSuccess(Void result) {
                    Toast.makeText(SesionFormActivity.this, R.string.sesion_actualizada, Toast.LENGTH_SHORT).show();
                    finish();
                }

                @Override
                public void onError(Exception e) {
                    ErrorHandler.showError(SesionFormActivity.this, e);
                }
            });
        } else {
            getContainer().sesionService.crearSesion(sesion, new FirestoreCallback<String>() {
                @Override
                public void onSuccess(String result) {
                    Toast.makeText(SesionFormActivity.this, R.string.sesion_creada, Toast.LENGTH_SHORT).show();
                    finish();
                }

                @Override
                public void onError(Exception e) {
                    ErrorHandler.showError(SesionFormActivity.this, e);
                }
            });
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        if (requestCode == 100) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                ejecutarGps();
            } else {
                Toast.makeText(this, "Permiso de ubicación necesario", Toast.LENGTH_SHORT).show();
            }
            return;
        }
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
