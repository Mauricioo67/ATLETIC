package com.atleatas.proyecto.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.atleatas.proyecto.R;

import java.util.List;

public abstract class BaseTwoLineAdapter<T> extends RecyclerView.Adapter<BaseTwoLineAdapter.ViewHolder> {
    protected final List<T> items;
    protected final OnItemClickListener<T> listener;

    public interface OnItemClickListener<T> {
        void onItemClick(T item);
    }

    public BaseTwoLineAdapter(List<T> items, OnItemClickListener<T> listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(getLayoutResId(), parent, false);
        return createViewHolder(view);
    }

    protected int getLayoutResId() {
        return R.layout.item_card_two_line;
    }

    protected ViewHolder createViewHolder(View view) {
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        T item = items.get(position);
        bindText(item, holder.text1, holder.text2);
        holder.itemView.setOnClickListener(v -> { if (listener != null) listener.onItemClick(item); });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public void actualizarDatos(List<T> nuevosItems) {
        items.clear();
        items.addAll(nuevosItems);
        notifyDataSetChanged();
    }

    protected abstract void bindText(T item, TextView text1, TextView text2);

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView text1;
        final TextView text2;

        ViewHolder(View view) {
            super(view);
            text1 = view.findViewById(R.id.text1);
            text2 = view.findViewById(R.id.text2);
        }
    }
}
