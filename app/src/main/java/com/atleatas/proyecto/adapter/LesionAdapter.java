package com.atleatas.proyecto.adapter;

import android.widget.TextView;

import com.atleatas.proyecto.model.Lesion;

import java.util.List;

public class LesionAdapter extends BaseTwoLineAdapter<Lesion> {

    public LesionAdapter(List<Lesion> items, OnItemClickListener<Lesion> listener) {
        super(items, listener);
    }

    @Override
    protected void bindText(Lesion item, TextView text1, TextView text2) {
        text1.setText(item.getTipo() + " - " + item.getZonaCorporal());
        text2.setText((item.getEstado() != null ? item.getEstado().toString() : "") + " | " + item.getFechaLesion());
    }
}
