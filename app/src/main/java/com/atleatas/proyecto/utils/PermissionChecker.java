package com.atleatas.proyecto.utils;

import android.Manifest;
import android.content.pm.PackageManager;

import androidx.activity.ComponentActivity;
import androidx.core.content.ContextCompat;

public class PermissionChecker {

    public static boolean hasLocationPermission(ComponentActivity activity) {
        return ContextCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }
}
