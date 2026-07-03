package com.atleatas.proyecto.adapter;

import android.widget.TextView;

import com.atleatas.proyecto.model.SesionEntrenamiento;

import java.util.List;

public class SesionEntrenamientoAdapter extends BaseTwoLineAdapter<SesionEntrenamiento> {

    public SesionEntrenamientoAdapter(List<SesionEntrenamiento> items, OnItemClickListener<SesionEntrenamiento> listener) {
        super(items, listener);
    }

    @Override
    protected void bindText(SesionEntrenamiento item, TextView text1, TextView text2) {
        text1.setText(item.getDescripcion());
        text2.setText(item.getFecha() + " - " + item.getDuracionMinutos() + " min");
    }
}
