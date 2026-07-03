package com.atleatas.proyecto.utils;

import androidx.activity.ComponentActivity;

public class LocationHelper {

    public interface LocationCallback {
        void onLocationObtained(double lat, double lng, String direccion);
        void onError(String error);
    }

    public static Thread ejecutarGps(ComponentActivity activity, LocationCallback callback) {
        final Thread[] hilo = new Thread[1];
        GpsLocator.obtenerUbicacion(activity, new GpsLocator.GpsCallback() {
            @Override
            public void onLocationObtained(double lat, double lng) {
                if (hilo[0] != null && hilo[0].isInterrupted()) return;
                hilo[0] = new Thread(() -> {
                    String direccion = GeocoderService.direccionDesdeLatLng(activity, lat, lng);
                    if (Thread.interrupted()) return;
                    activity.runOnUiThread(() -> {
                        if (activity.isFinishing()) return;
                        callback.onLocationObtained(lat, lng, direccion);
                    });
                });
                hilo[0].start();
            }

            @Override
            public void onError(String error) {
                callback.onError(error);
            }
        });
        return hilo[0];
    }
}
