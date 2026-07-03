package com.atleatas.proyecto.utils;

import java.util.Calendar;

public class AgeCalculator {

    public static String calcularEdad(String fechaNacimiento) {
        if (fechaNacimiento == null || fechaNacimiento.isEmpty()) return "?";
        try {
            String[] partes = fechaNacimiento.split("/");
            int dia = Integer.parseInt(partes[0]);
            int mes = Integer.parseInt(partes[1]);
            int anio = Integer.parseInt(partes[2]);

            Calendar hoy = Calendar.getInstance();
            int edad = hoy.get(Calendar.YEAR) - anio;
            int mesActual = hoy.get(Calendar.MONTH) + 1;
            int diaActual = hoy.get(Calendar.DAY_OF_MONTH);

            if (mesActual < mes || (mesActual == mes && diaActual < dia)) {
                edad--;
            }
            return String.valueOf(edad);
        } catch (Exception e) {
            return "?";
        }
    }
}
