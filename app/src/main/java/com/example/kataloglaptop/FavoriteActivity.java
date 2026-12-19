package com.example.kataloglaptop;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

/** Layar 6 - Pembeli: Favorit & Permintaan. */
public class FavoriteActivity extends AppCompatActivity {

    private TextView segFav;
    private TextView segMine;
    private LinearLayout box;
    private TextView tvEmpty;
    private EditText etRequest;
    private boolean showMine = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorite);
        AdminStore.init(getApplicationContext());
        BottomNavHelper.setup(this, BottomNavHelper.FAVORITE);

        segFav = findViewById(R.id.seg_fav);
        segMine = findViewById(R.id.seg_mine);
        box = findViewById(R.id.box_items);
        tvEmpty = findViewById(R.id.tv_empty);
        etRequest = findViewById(R.id.et_request);

        segFav.setOnClickListener(v -> {
            showMine = false;
            render();
        });
        segMine.setOnClickListener(v -> {
            showMine = true;
            render();
        });

        findViewById(R.id.btn_send).setOnClickListener(v -> {
            String text = etRequest.getText().toString().trim();
            if (text.length() < 3) {
                etRequest.setError("Tulis laptop yang kamu cari");
                return;
            }
            String buyer = AppState.buyerName == null || AppState.buyerName.isEmpty()
                    ? "Pembeli" : AppState.buyerName;
            AdminStore.addRequest(buyer, text);
            etRequest.setText("");
            Toast.makeText(this, "Permintaan terkirim ke toko", Toast.LENGTH_SHORT).show();
            showMine = true;
            render();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        AdminNav.withData(this, this::render);
    }

    private void render() {
        segFav.setBackgroundResource(showMine ? 0 : R.drawable.bg_segment_active);
        segMine.setBackgroundResource(showMine ? R.drawable.bg_segment_active : 0);
        segFav.setTextColor(ContextCompat.getColor(this,
                showMine ? R.color.text_muted : R.color.text_dark));
        segMine.setTextColor(ContextCompat.getColor(this,
                showMine ? R.color.text_dark : R.color.text_muted));

        box.removeAllViews();
        int shown = showMine ? renderMine() : renderFavorites();
        tvEmpty.setVisibility(shown == 0 ? View.VISIBLE : View.GONE);
        tvEmpty.setText(showMine ? "Kamu belum mengirim permintaan."
                : "Belum ada favorit. Tekan ikon hati di halaman detail laptop.");
    }

    private int renderFavorites() {
        final String buyer = AppState.buyerName == null ? "Pembeli" : AppState.buyerName;
        int shown = 0;
        for (final Laptop l : LaptopRepository.getAll()) {
            if (!AppState.favoriteIds.contains(l.id)) continue;
            View row = LayoutInflater.from(this).inflate(R.layout.item_favorite, box, false);
            ImageView thumb = row.findViewById(R.id.iv_thumb);
            Ui.tintThumb(thumb, l.thumbColor);
            Ui.bindPhoto(thumb, l, 8);
            ((TextView) row.findViewById(R.id.tv_name)).setText(l.name);
            ((TextView) row.findViewById(R.id.tv_price)).setText(Format.rupiah(l.price));
            TextView stock = row.findViewById(R.id.tv_stock);
            stock.setText(l.stock > 0 ? "Stok " + l.stock + " unit" : "Stok habis");
            if (l.stock == 0) stock.setTextColor(ContextCompat.getColor(this, R.color.orange));

            row.findViewById(R.id.row_main).setOnClickListener(v -> {
                Intent intent = new Intent(this, DetailActivity.class);
                intent.putExtra(DetailActivity.EXTRA_LAPTOP_ID, l.id);
                startActivity(intent);
            });

            if (l.stock == 0) {
                row.findViewById(R.id.row_notify).setVisibility(View.VISIBLE);
                CheckBox cb = row.findViewById(R.id.cb_notify);
                cb.setChecked(AdminStore.isWaiting(l.id, buyer));
                cb.setOnCheckedChangeListener((b, checked) -> {
                    if (checked) AdminStore.addWaiting(l.id, buyer);
                    else AdminStore.removeWaiting(l.id, buyer);
                });
            }
            box.addView(row);
            shown++;
        }
        return shown;
    }

    private int renderMine() {
        String buyer = AppState.buyerName == null ? "Pembeli" : AppState.buyerName;
        int shown = 0;
        for (AdminStore.Request r : AdminStore.getRequests()) {
            if (!r.buyer.equals(buyer)) continue;
            View row = LayoutInflater.from(this).inflate(R.layout.item_request, box, false);
            ((TextView) row.findViewById(R.id.tv_req_title)).setText(r.text);
            ((TextView) row.findViewById(R.id.tv_req_badge)).setText(
                    r.status == AdminStore.STATUS_BARU ? "Menunggu"
                            : r.status == AdminStore.STATUS_DIPROSES ? "Diproses" : "Selesai");
            ((TextView) row.findViewById(R.id.tv_req_sub)).setText(AdminNav.ago(r.time));
            row.findViewById(R.id.row_req_actions).setVisibility(View.GONE);
            box.addView(row);
            shown++;
        }
        return shown;
    }
}
