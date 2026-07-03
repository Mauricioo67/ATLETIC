package com.atleatas.proyecto.adapter;

import android.widget.TextView;

import com.atleatas.proyecto.model.ObservacionTecnica;

import java.util.List;

public class ObservacionTecnicaAdapter extends BaseTwoLineAdapter<ObservacionTecnica> {

    public ObservacionTecnicaAdapter(List<ObservacionTecnica> items, OnItemClickListener<ObservacionTecnica> listener) {
        super(items, listener);
    }

    @Override
    protected void bindText(ObservacionTecnica item, TextView text1, TextView text2) {
        text1.setText(item.getAspecto());
        text2.setText(item.getFecha());
    }
}
