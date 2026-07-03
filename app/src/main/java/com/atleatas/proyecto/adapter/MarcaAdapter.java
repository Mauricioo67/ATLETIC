package com.atleatas.proyecto.adapter;

import android.widget.TextView;

import com.atleatas.proyecto.model.Marca;

import java.util.List;

public class MarcaAdapter extends BaseTwoLineAdapter<Marca> {

    public MarcaAdapter(List<Marca> items, OnItemClickListener<Marca> listener) {
        super(items, listener);
    }

    @Override
    protected void bindText(Marca item, TextView text1, TextView text2) {
        text1.setText(item.getPrueba() + ": " + item.getMarca());
        text2.setText((item.getTipo() != null ? item.getTipo().toString() : "") + " - " + item.getFecha());
    }
}
