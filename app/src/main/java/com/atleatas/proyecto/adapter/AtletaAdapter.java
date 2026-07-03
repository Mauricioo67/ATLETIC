package com.atleatas.proyecto.adapter;

import android.widget.TextView;

import com.atleatas.proyecto.model.Atleta;

import java.util.List;

public class AtletaAdapter extends BaseTwoLineAdapter<Atleta> {

    public AtletaAdapter(List<Atleta> items, OnItemClickListener<Atleta> listener) {
        super(items, listener);
    }

    @Override
    protected void bindText(Atleta item, TextView text1, TextView text2) {
        text1.setText(item.getNombre() + " " + item.getApellido());
        String cat = item.getCategoria() != null ? item.getCategoria().toString() : "";
        String niv = item.getNivel() != null ? item.getNivel().toString() : "";
        text2.setText(cat + " - " + niv);
    }
}
