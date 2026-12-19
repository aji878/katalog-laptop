package com.example.kataloglaptop;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Layar 7 - Admin: ringkasan toko. */
public class AdminDashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);
        AdminNav.setup(this, AdminNav.SUMMARY);

        findViewById(R.id.btn_add).setOnClickListener(
                v -> startActivity(new Intent(this, AdminFormActivity.class)));
        findViewById(R.id.tv_logout).setOnClickListener(v -> {
            Intent intent = new Intent(this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        AdminNav.withData(this, this::bind);
    }

    private void bind() {
        List<Laptop> all = LaptopRepository.getAll();
        ((TextView) findViewById(R.id.tv_stat_total)).setText(String.valueOf(all.size()));
        ((TextView) findViewById(R.id.tv_stat_low)).setText(String.valueOf(AdminStore.countLow()));
        ((TextView) findViewById(R.id.tv_stat_new)).setText(
                String.valueOf(AdminStore.countRequests(AdminStore.STATUS_BARU)));

        bindViews(all);
        bindRequests();
    }

    /** Empat laptop yang paling sering dilihat. */
    private void bindViews(List<Laptop> all) {
        LinearLayout box = findViewById(R.id.box_views);
        box.removeAllViews();

        List<Laptop> sorted = new ArrayList<>(all);
        Collections.sort(sorted, (a, b) ->
                Integer.compare(AdminStore.getViews(b.id), AdminStore.getViews(a.id)));

        int max = 0;
        for (Laptop l : sorted) max = Math.max(max, AdminStore.getViews(l.id));
        int shown = 0;
        for (Laptop l : sorted) {
            int views = AdminStore.getViews(l.id);
            if (views == 0 || shown == 4) continue;
            View row = LayoutInflater.from(this).inflate(R.layout.item_view_bar, box, false);
            ((TextView) row.findViewById(R.id.tv_bar_name)).setText(l.name);
            ((TextView) row.findViewById(R.id.tv_bar_count)).setText(String.valueOf(views));
            View fill = row.findViewById(R.id.bar_fill);
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) fill.getLayoutParams();
            lp.weight = Math.max(4f, views * 100f / max);
            fill.setLayoutParams(lp);
            box.addView(row);
            shown++;
        }
        findViewById(R.id.tv_views_empty).setVisibility(shown == 0 ? View.VISIBLE : View.GONE);
    }

    /** Dua permintaan terbaru yang masih baru. */
    private void bindRequests() {
        LinearLayout box = findViewById(R.id.box_requests);
        box.removeAllViews();
        int shown = 0;
        for (AdminStore.Request r : AdminStore.getRequests()) {
            if (r.status != AdminStore.STATUS_BARU || shown == 2) continue;
            View row = LayoutInflater.from(this).inflate(R.layout.item_request, box, false);
            ((TextView) row.findViewById(R.id.tv_req_title)).setText(r.text);
            row.findViewById(R.id.tv_req_badge).setVisibility(View.GONE);
            ((TextView) row.findViewById(R.id.tv_req_sub)).setText(
                    r.buyer + " · " + AdminNav.ago(r.time));
            // di dasbor hanya ada tombol "Lihat"
            Button left = row.findViewById(R.id.btn_req_left);
            Button right = row.findViewById(R.id.btn_req_right);
            right.setVisibility(View.GONE);
            left.setText("Lihat");
            left.setOnClickListener(v -> startActivity(
                    new Intent(this, AdminRequestsActivity.class)));
            box.addView(row);
            shown++;
        }
        findViewById(R.id.tv_requests_empty).setVisibility(shown == 0 ? View.VISIBLE : View.GONE);
    }
}
