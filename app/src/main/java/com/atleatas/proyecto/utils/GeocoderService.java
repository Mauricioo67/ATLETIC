package com.atleatas.proyecto.utils;

import android.location.Address;
import android.location.Geocoder;

import android.content.Context;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class GeocoderService {

    public static String direccionDesdeLatLng(Context context, double lat, double lng) {
        Geocoder geocoder = new Geocoder(context, Locale.getDefault());
        try {
            List<Address> direcciones = geocoder.getFromLocation(lat, lng, 1);
            return (direcciones != null && !direcciones.isEmpty())
                    ? direcciones.get(0).getAddressLine(0)
                    : lat + ", " + lng;
        } catch (IOException e) {
            return lat + ", " + lng;
        }
    }
}
