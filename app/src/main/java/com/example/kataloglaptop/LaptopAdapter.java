package com.example.kataloglaptop;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/** Adapter daftar laptop di layar Hasil. */
public class LaptopAdapter extends RecyclerView.Adapter<LaptopAdapter.VH> {

    public interface Listener {
        void onOpen(Laptop laptop);

        void onCompareChanged();
    }

    private final List<Laptop> items = new ArrayList<>();
    private final Listener listener;
    private int needIndex = 0;

    public LaptopAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submit(List<Laptop> newItems, int needIndex) {
        this.needIndex = needIndex;
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_laptop, parent, false);
        return new VH(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        final Laptop laptop = items.get(position);

        h.name.setText(laptop.name);
        String specs = laptop.processor + " · " + laptop.ramGb + " GB · " + laptop.storageLabel;
        h.specs.setText(specs);
        h.price.setText(Format.rupiah(laptop.price));
        AdminNav.bindStockBadge(h.stock, laptop);
        h.match.setText(LaptopRepository.matchScore(laptop, needIndex, AppState.priorities)
                + "% cocok");
        Ui.tintThumb(h.thumb, laptop.thumbColor);
        Ui.bindPhoto(h.thumb, laptop, 8);

        // Lepas listener dulu supaya setChecked() tidak memicu callback lama
        h.check.setOnCheckedChangeListener(null);
        h.check.setChecked(AppState.compareIds.contains(laptop.id));
        h.check.setOnCheckedChangeListener((button, checked) -> {
            if (checked) {
                if (!AppState.compareIds.contains(laptop.id)
                        && AppState.compareIds.size() >= 2) {
                    Toast.makeText(button.getContext(),
                            "Maksimal 2 laptop untuk dibandingkan", Toast.LENGTH_SHORT).show();
                    button.setChecked(false);
                    return;
                }
                AppState.compareIds.add(laptop.id);
            } else {
                AppState.compareIds.remove(laptop.id);
            }
            listener.onCompareChanged();
        });

        h.compareBox.setOnClickListener(v -> h.check.toggle());
        h.itemView.setOnClickListener(v -> listener.onOpen(laptop));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final ImageView thumb;
        final TextView match;
        final TextView name;
        final TextView specs;
        final TextView price;
        final TextView stock;
        final CheckBox check;
        final View compareBox;

        VH(@NonNull View itemView) {
            super(itemView);
            thumb = itemView.findViewById(R.id.iv_thumb);
            match = itemView.findViewById(R.id.tv_match);
            name = itemView.findViewById(R.id.tv_name);
            specs = itemView.findViewById(R.id.tv_specs);
            price = itemView.findViewById(R.id.tv_price);
            stock = itemView.findViewById(R.id.tv_stock);
            check = itemView.findViewById(R.id.cb_compare);
            compareBox = itemView.findViewById(R.id.box_compare);
        }
    }
}
