package com.atleatas.proyecto.adapter;

import android.widget.TextView;

import com.atleatas.proyecto.model.PlanEntrenamiento;

import java.util.List;

public class PlanEntrenamientoAdapter extends BaseTwoLineAdapter<PlanEntrenamiento> {

    public PlanEntrenamientoAdapter(List<PlanEntrenamiento> items, OnItemClickListener<PlanEntrenamiento> listener) {
        super(items, listener);
    }

    @Override
    protected void bindText(PlanEntrenamiento item, TextView text1, TextView text2) {
        text1.setText(item.getNombre());
        text2.setText((item.getEtapa() != null ? item.getEtapa().toString() : "") + " - " + item.getFechaInicio());
    }
}
