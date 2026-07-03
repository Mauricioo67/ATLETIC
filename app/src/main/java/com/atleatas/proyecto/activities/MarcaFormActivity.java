package com.atleatas.proyecto.activities;

import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;

import com.atleatas.proyecto.R;
import com.atleatas.proyecto.enums.TipoMarca;
import com.atleatas.proyecto.model.Marca;
import com.atleatas.proyecto.utils.BaseActivity;
import com.atleatas.proyecto.utils.DatePickerHelper;
import com.atleatas.proyecto.utils.ErrorHandler;
import com.atleatas.proyecto.utils.FirestoreCallback;
import com.atleatas.proyecto.utils.LocationHelper;
import com.atleatas.proyecto.utils.PermissionChecker;

public class MarcaFormActivity extends BaseActivity {
    private EditText etPrueba, etMarca, etFecha, etUbicacion, etNotas;
    private Spinner spTipo;
    private String editingId, atletaId;
    private double latitud, longitud;
    private Thread hiloGps;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_marca_form);

        setSupportActionBar(findViewById(R.id.toolbar));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        etPrueba = findViewById(R.id.et_prueba);
        etMarca = findViewById(R.id.et_marca);
        etFecha = findViewById(R.id.et_fecha);
        etUbicacion = findViewById(R.id.et_ubicacion);
        etNotas = findViewById(R.id.et_notas);
        spTipo = findViewById(R.id.sp_tipo);

        spTipo.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, TipoMarca.values()));

        DatePickerHelper.setup(this, etFecha);

        String tiempoCronometro = getIntent().getStringExtra("tiempo_cronometro");
        if (tiempoCronometro != null) {
            etMarca.setText(tiempoCronometro);
        }

        editingId = getIntent().getStringExtra("id");
        atletaId = getIntent().getStringExtra("atleta_id");

        if (editingId != null) {
            cargarMarca();
        }

        findViewById(R.id.btn_obtener_ubicacion).setOnClickListener(v -> obtenerUbicacion());
        findViewById(R.id.btn_guardar).setOnClickListener(v -> guardarMarca());
        findViewById(R.id.btn_cancelar).setOnClickListener(v -> finish());
    }

    private void cargarMarca() {
        getContainer().marcaService.obtenerMarca(editingId, new FirestoreCallback<Marca>() {
            @Override
            public void onSuccess(Marca marca) {
                etPrueba.setText(marca.getPrueba());
                etMarca.setText(marca.getMarca());
                etFecha.setText(marca.getFecha());
                etUbicacion.setText(marca.getUbicacion());
                etNotas.setText(marca.getNotas());
                if (marca.getTipo() != null)
                    spTipo.setSelection(marca.getTipo().ordinal());
                latitud = marca.getUbicacionLatitud();
                longitud = marca.getUbicacionLongitud();
                atletaId = marca.getAtletaId();
            }

            @Override
            public void onError(Exception e) {
                ErrorHandler.showError(MarcaFormActivity.this, e);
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
                Toast.makeText(MarcaFormActivity.this, error, Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (hiloGps != null) hiloGps.interrupt();
    }

    private void guardarMarca() {
        Marca marca = new Marca();
        marca.setPrueba(etPrueba.getText().toString().trim());
        marca.setMarca(etMarca.getText().toString().trim());
        marca.setFecha(etFecha.getText().toString().trim());
        marca.setUbicacion(etUbicacion.getText().toString().trim());
        marca.setNotas(etNotas.getText().toString().trim());
        marca.setTipo((TipoMarca) spTipo.getSelectedItem());
        marca.setUbicacionLatitud(latitud);
        marca.setUbicacionLongitud(longitud);
        marca.setAtletaId(atletaId != null ? atletaId : "");
        String coachId = getAuthManager().getCurrentUserId();
        if (coachId == null) { Toast.makeText(this, "Sesión expirada", Toast.LENGTH_SHORT).show(); return; }
        marca.setEntrenadorId(coachId);

        if (editingId != null) {
            marca.setId(editingId);
            getContainer().marcaService.actualizarMarca(marca, new FirestoreCallback<Void>() {
                @Override
                public void onSuccess(Void result) {
                    Toast.makeText(MarcaFormActivity.this, R.string.marca_actualizada, Toast.LENGTH_SHORT).show();
                    finish();
                }

                @Override
                public void onError(Exception e) {
                    ErrorHandler.showError(MarcaFormActivity.this, e);
                }
            });
        } else {
            getContainer().marcaService.crearMarca(marca, new FirestoreCallback<String>() {
                @Override
                public void onSuccess(String result) {
                    Toast.makeText(MarcaFormActivity.this, R.string.marca_creada, Toast.LENGTH_SHORT).show();
                    finish();
                }

                @Override
                public void onError(Exception e) {
                    ErrorHandler.showError(MarcaFormActivity.this, e);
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
