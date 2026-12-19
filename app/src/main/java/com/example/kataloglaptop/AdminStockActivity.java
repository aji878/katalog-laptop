package com.example.kataloglaptop;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Layar 11 - Admin: stok & notifikasi.
 * Perubahan stok dan batas menipis ditampung dulu, baru disimpan lewat tombol
 * "Simpan perubahan stok" (sesuai mockup).
 */
public class AdminStockActivity extends AppCompatActivity {

    private LinearLayout box;
    private TextView tvThreshold;
    private final Map<Integer, Integer> pending = new HashMap<>();
    private int threshold;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_stock);
        AdminNav.setup(this, AdminNav.STOCK);

        box = findViewById(R.id.box_stock);
        tvThreshold = findViewById(R.id.tv_threshold);

        findViewById(R.id.btn_thr_minus).setOnClickListener(v -> {
            threshold = Math.max(1, threshold - 1);
            render();
        });
        findViewById(R.id.btn_thr_plus).setOnClickListener(v -> {
            threshold = Math.min(20, threshold + 1);
            render();
        });
        findViewById(R.id.btn_save).setOnClickListener(v -> saveAll());
    }

    @Override
    protected void onResume() {
        super.onResume();
        AdminNav.withData(this, () -> {
            pending.clear();
            threshold = AdminStore.getThreshold();
            render();
        });
    }

    private int stockOf(Laptop l) {
        Integer p = pending.get(l.id);
        return p != null ? p : l.stock;
    }

    private void saveAll() {
        AdminStore.setThreshold(threshold);
        int changed = 0;
        for (Laptop l : new ArrayList<>(LaptopRepository.getAll())) {
            Integer p = pending.get(l.id);
            if (p != null && p != l.stock) {
                AdminStore.setStock(l, p);
                changed++;
            }
        }
        pending.clear();
        Toast.makeText(this, changed == 0 ? "Pengaturan stok disimpan"
                : "Stok " + changed + " laptop disimpan", Toast.LENGTH_SHORT).show();
        render();
    }

    private void render() {
        tvThreshold.setText(String.valueOf(threshold));
        box.removeAllViews();

        List<Laptop> list = new ArrayList<>(LaptopRepository.getAll());
        Collections.sort(list, (a, b) -> {
            int c = Integer.compare(stockOf(a), stockOf(b));
            return c != 0 ? c : Integer.compare(a.id, b.id);
        });

        for (final Laptop l : list) {
            final int stock = stockOf(l);
            View row = LayoutInflater.from(this).inflate(R.layout.item_stock_row, box, false);
            ((TextView) row.findViewById(R.id.tv_name)).setText(l.name);

            TextView badge = row.findViewById(R.id.tv_badge);
            if (stock == 0) {
                badge.setText("Stok habis");
                badge.setBackgroundResource(R.drawable.bg_badge_stock_out);
            } else if (stock <= threshold) {
                badge.setText("Menipis");
                badge.setBackgroundResource(R.drawable.bg_badge_stock_low);
            } else {
                badge.setText("Aman");
                badge.setBackgroundResource(R.drawable.bg_badge_stock_ok);
            }

            ((TextView) row.findViewById(R.id.tv_qty)).setText(String.valueOf(stock));
            row.findViewById(R.id.btn_minus).setOnClickListener(v -> {
                if (stock > 0) {
                    pending.put(l.id, stock - 1);
                    render();
                }
            });
            row.findViewById(R.id.btn_plus).setOnClickListener(v -> {
                pending.put(l.id, stock + 1);
                render();
            });

            final int waiting = AdminStore.waitingCount(l.id);
            if (waiting > 0) {
                row.findViewById(R.id.row_waiting).setVisibility(View.VISIBLE);
                ((TextView) row.findViewById(R.id.tv_waiting)).setText(
                        waiting + " pembeli menunggu");
                row.findViewById(R.id.btn_notify).setOnClickListener(v -> {
                    if (stock == 0) {
                        Toast.makeText(this, "Tambah stok dulu sebelum mengabari",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    saveAll();
                    int n = AdminStore.notifyAllWaiting(l.id);
                    Toast.makeText(this, n + " peminat ditandai sudah dikabari",
                            Toast.LENGTH_SHORT).show();
                    render();
                });
            }
            box.addView(row);
        }
    }
}
