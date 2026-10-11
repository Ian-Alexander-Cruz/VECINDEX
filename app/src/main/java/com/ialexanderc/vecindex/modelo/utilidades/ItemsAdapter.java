package com.ialexanderc.vecindex.modelo.utilidades;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ItemsAdapter extends RecyclerView.Adapter<ItemsAdapter.VH> {
    private final List<ItemLista> items;

    public ItemsAdapter(List<ItemLista> items) { this.items = items; }

    @Override
    public int getItemViewType(int p) { return items.get(p).layout(); }
    @Override
    public int getItemCount() { return items.size(); }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup padre, int layout) {
        return new VH(LayoutInflater.from(padre.getContext()).inflate(layout, padre, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int p) { items.get(p).enlazar(h.itemView); }

    static class VH extends RecyclerView.ViewHolder {
        VH(View v) {
            super(v);
        }
    }
}
