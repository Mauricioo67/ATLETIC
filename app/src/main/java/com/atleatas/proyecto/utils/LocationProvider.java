package com.atleatas.proyecto.utils;

import android.location.LocationManager;

public interface LocationProvider {
    boolean estaDisponible(LocationManager locationManager);
    String getProveedor();
}
