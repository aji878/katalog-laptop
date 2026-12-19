package com.example.kataloglaptop;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

/** Layar 10 - Admin: permintaan pembeli (Baru / Diproses / Selesai) dan menunggu stok. */
public class AdminRequestsActivity extends AppCompatActivity {

    private final TextView[] segs = new TextView[3];
    private int tab = AdminStore.STATUS_BARU;
    private LinearLayout boxRequests;
    private LinearLayout boxWaiting;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_requests);
        AdminNav.setup(this, AdminNav.REQUEST);

        boxRequests = findViewById(R.id.box_requests);
        boxWaiting = findViewById(R.id.box_waiting);
        tvEmpty = findViewById(R.id.tv_empty);

        segs[0] = findViewById(R.id.seg_new);
        segs[1] = findViewById(R.id.seg_process);
        segs[2] = findViewById(R.id.seg_done);
        for (int i = 0; i < 3; i++) {
            final int t = i;
            segs[i].setOnClickListener(v -> {
                tab = t;
                render();
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        AdminNav.withData(this, this::render);
    }

    private void render() {
        for (int i = 0; i < 3; i++) {
            boolean on = i == tab;
            segs[i].setBackgroundResource(on ? R.drawable.bg_segment_active : 0);
            segs[i].setTextColor(ContextCompat.getColor(this,
                    on ? R.color.text_dark : R.color.text_muted));
        }

        boxRequests.removeAllViews();
        boxWaiting.removeAllViews();
        int shown = 0;

        for (final AdminStore.Request r : AdminStore.getRequests()) {
            if (r.status != tab) continue;
            View row = LayoutInflater.from(this).inflate(R.layout.item_request, boxRequests, false);
            ((TextView) row.findViewById(R.id.tv_req_title)).setText(r.text);
            TextView badge = (TextView) row.findViewById(R.id.tv_req_badge);
            badge.setText(r.status == AdminStore.STATUS_BARU ? "Baru"
                    : r.status == AdminStore.STATUS_DIPROSES ? "Diproses" : "Selesai");
            ((TextView) row.findViewById(R.id.tv_req_sub)).setText(
                    r.buyer + " · " + AdminNav.ago(r.time));

            Button left = row.findViewById(R.id.btn_req_left);
            Button right = row.findViewById(R.id.btn_req_right);
            if (r.status == AdminStore.STATUS_BARU) {
                left.setText("Tambah laptop");
                left.setOnClickListener(v -> {
                    AdminStore.setRequestStatus(r.id, AdminStore.STATUS_DIPROSES);
                    startActivity(new Intent(this, AdminFormActivity.class));
                });
                right.setText("Kabari pembeli");
                right.setOnClickListener(v -> {
                    AdminStore.setRequestStatus(r.id, AdminStore.STATUS_DIPROSES);
                    Toast.makeText(this, r.buyer + " ditandai sudah dikabari",
                            Toast.LENGTH_SHORT).show();
                    render();
                });
            } else if (r.status == AdminStore.STATUS_DIPROSES) {
                left.setText("Kembalikan ke Baru");
                left.setOnClickListener(v -> {
                    AdminStore.setRequestStatus(r.id, AdminStore.STATUS_BARU);
                    render();
                });
                right.setText("Tandai selesai");
                right.setOnClickListener(v -> {
                    AdminStore.setRequestStatus(r.id, AdminStore.STATUS_SELESAI);
                    render();
                });
            } else {
                left.setVisibility(View.GONE);
                right.setText("Buka lagi");
                right.setOnClickListener(v -> {
                    AdminStore.setRequestStatus(r.id, AdminStore.STATUS_BARU);
                    render();
                });
            }
            boxRequests.addView(row);
            shown++;
        }

        // Kartu "Menunggu stok" ditampilkan di tab Baru
        if (tab == AdminStore.STATUS_BARU) {
            for (int id : AdminStore.waitingLaptopIds()) {
                final Laptop l = LaptopRepository.getById(id);
                if (l == null) continue;
                boxWaiting.addView(buildWaitingCard(l));
                shown++;
            }
        }
        tvEmpty.setVisibility(shown == 0 ? View.VISIBLE : View.GONE);
    }

    private View buildWaitingCard(final Laptop l) {
        View card = LayoutInflater.from(this).inflate(R.layout.item_request, boxWaiting, false);
        card.setBackgroundResource(R.drawable.bg_card_dark);
        TextView title = card.findViewById(R.id.tv_req_title);
        title.setText("Menunggu stok: " + l.name);
        title.setTextColor(ContextCompat.getColor(this, R.color.white));
        TextView badge = card.findViewById(R.id.tv_req_badge);
        badge.setText(l.stock == 0 ? "Stok habis" : "Stok ada: " + l.stock);
        TextView sub = card.findViewById(R.id.tv_req_sub);
        sub.setText(AdminStore.waitingCount(l.id) + " pembeli minta dikabari");
        sub.setTextColor(ContextCompat.getColor(this, R.color.white));

        Button left = card.findViewById(R.id.btn_req_left);
        left.setBackgroundResource(R.drawable.bg_button_dark_outline);
        left.setTextColor(ContextCompat.getColor(this, R.color.yellow));
        left.setText("Atur stok");
        left.setOnClickListener(v -> startActivity(new Intent(this, AdminStockActivity.class)));

        Button right = card.findViewById(R.id.btn_req_right);
        right.setBackgroundResource(R.drawable.bg_button_yellow_soft);
        right.setTextColor(ContextCompat.getColor(this, R.color.text_dark));
        right.setText("Kabari semua peminat");
        right.setOnClickListener(v -> {
            if (l.stock == 0) {
                Toast.makeText(this, "Stok masih habis. Atur stok dulu.", Toast.LENGTH_SHORT).show();
                return;
            }
            int n = AdminStore.notifyAllWaiting(l.id);
            Toast.makeText(this, n + " peminat ditandai sudah dikabari", Toast.LENGTH_SHORT).show();
            render();
        });
        return card;
    }
}
