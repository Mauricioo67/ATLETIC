package com.atleatas.proyecto.utils;

import android.location.LocationManager;

public class FusedLocationProvider implements LocationProvider {
    @Override
    public boolean estaDisponible(LocationManager locationManager) {
        try {
            return locationManager.isProviderEnabled(LocationManager.FUSED_PROVIDER);
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public String getProveedor() {
        return LocationManager.FUSED_PROVIDER;
    }
}
