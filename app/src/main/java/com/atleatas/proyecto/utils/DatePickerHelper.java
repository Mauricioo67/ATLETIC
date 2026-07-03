package com.atleatas.proyecto.utils;

import android.app.DatePickerDialog;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class DatePickerHelper {

    public static void setup(AppCompatActivity activity, EditText field) {
        field.setFocusable(false);
        field.setClickable(true);
        field.setOnClickListener(v -> mostrarDatePicker(activity, field));
        field.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) mostrarDatePicker(activity, field);
        });
    }

    private static void mostrarDatePicker(AppCompatActivity activity, EditText field) {
        Calendar cal = Calendar.getInstance();
        String fechaActual = field.getText().toString().trim();
        if (!fechaActual.isEmpty()) {
            try {
                String[] partes = fechaActual.split("/");
                cal.set(Calendar.DAY_OF_MONTH, Integer.parseInt(partes[0]));
                cal.set(Calendar.MONTH, Integer.parseInt(partes[1]) - 1);
                cal.set(Calendar.YEAR, Integer.parseInt(partes[2]));
            } catch (Exception e) {
                android.util.Log.w("DatePicker", "Error parsing date", e);
            }
        }

        DatePickerDialog picker = new DatePickerDialog(activity,
                (view, year, month, dayOfMonth) -> {
                    Calendar selected = Calendar.getInstance();
                    selected.set(Calendar.YEAR, year);
                    selected.set(Calendar.MONTH, month);
                    selected.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                    field.setText(sdf.format(selected.getTime()));
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH));
        picker.show();
    }
}
