package com.atleatas.proyecto.utils;

import android.location.LocationManager;

public class GpsLocationProvider implements LocationProvider {
    @Override
    public boolean estaDisponible(LocationManager locationManager) {
        try {
            return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public String getProveedor() {
        return LocationManager.GPS_PROVIDER;
    }
}
