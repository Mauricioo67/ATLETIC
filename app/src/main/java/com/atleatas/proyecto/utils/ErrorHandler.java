package com.atleatas.proyecto.utils;

import android.content.Context;
import android.widget.Toast;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ErrorHandler {

    private static final List<Map.Entry<String, String>> ERROR_MAP = new ArrayList<>();
    static {
        add("USER_NOT_FOUND", "Credenciales incorrectas o cuenta no encontrada.");
        add("Network|network|UNKNOWN", "Sin conexión a Internet. Verifica tu conexión.");
        add("PERMISSION_DENIED", "No tienes permisos para esta acción.");
        add("NOT_FOUND", "El recurso no fue encontrado.");
        add("UNAUTHENTICATED", "Sesión expirada. Inicia sesión nuevamente.");
        add("ALREADY_EXISTS", "Este registro ya existe.");
        add("The email address is badly formatted", "El correo electrónico no tiene un formato válido.");
        add("The password is invalid|There is no user record", "Credenciales incorrectas.");
        add("The email address is already in use", "Este correo ya está registrado.");
    }

    private static void add(String pattern, String message) {
        ERROR_MAP.add(new AbstractMap.SimpleEntry<>(pattern, message));
    }

    public static void showError(Context context, Exception e) {
        String msg = mensajeAmigable(e);
        Toast.makeText(context, msg, Toast.LENGTH_LONG).show();
    }

    private static String mensajeAmigable(Exception e) {
        if (e == null) return "Error desconocido";

        String msg = e.getMessage();
        if (msg == null) return "Error desconocido";

        for (Map.Entry<String, String> entry : ERROR_MAP) {
            for (String pattern : entry.getKey().split("\\|")) {
                if (msg.contains(pattern)) {
                    return entry.getValue();
                }
            }
        }

        return "Error: " + msg;
    }
}
