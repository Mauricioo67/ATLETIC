package com.atleatas.proyecto.utils;

import android.location.LocationManager;
import android.os.CancellationSignal;

import androidx.activity.ComponentActivity;

import java.util.Arrays;
import java.util.List;

public class GpsLocator {

    public interface GpsCallback {
        void onLocationObtained(double lat, double lng);
        void onError(String error);
    }

    private final List<LocationProvider> providers;
    private CancellationSignal cancellationSignal;

    public GpsLocator() {
        this(Arrays.asList(new FusedLocationProvider(), new GpsLocationProvider()));
    }

    public GpsLocator(List<LocationProvider> providers) {
        this.providers = providers;
    }

    public static void obtenerUbicacion(ComponentActivity activity, GpsCallback callback) {
        new GpsLocator().obtenerUbicacionInterna(activity, callback);
    }

    private void obtenerUbicacionInterna(ComponentActivity activity, GpsCallback callback) {
        LocationManager locationManager = activity.getSystemService(LocationManager.class);
        if (locationManager == null) {
            callback.onError("LocationManager no disponible");
            return;
        }

        for (LocationProvider provider : providers) {
            if (provider.estaDisponible(locationManager)) {
                solicitarUbicacion(activity, locationManager, provider, callback);
                return;
            }
        }

        callback.onError("No hay proveedores de ubicación disponibles. Active el GPS o la ubicación en red.");
    }

    private void solicitarUbicacion(ComponentActivity activity, LocationManager locationManager, LocationProvider provider, GpsCallback callback) {
        CancellationSignal cs = new CancellationSignal();

        try {
            locationManager.getCurrentLocation(
                    provider.getProveedor(),
                    cs,
                    activity.getMainExecutor(),
                    ubicacion -> {
                        if (ubicacion == null) {
                            callback.onError("No se pudo obtener ubicación. ¿GPS desactivado?");
                            return;
                        }
                        callback.onLocationObtained(ubicacion.getLatitude(), ubicacion.getLongitude());
                    }
            );
        } catch (SecurityException e) {
            callback.onError("Error de permisos: " + e.getMessage());
        } catch (Exception e) {
            callback.onError("Error de ubicación: " + e.getMessage());
        }
    }
}
