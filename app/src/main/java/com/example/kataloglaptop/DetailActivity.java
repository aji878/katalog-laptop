package com.example.kataloglaptop;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

/** Layar 4 - Detail laptop. */
public class DetailActivity extends AppCompatActivity {

    public static final String EXTRA_LAPTOP_ID = "laptop_id";

    private Laptop laptop;
    private TextView tvInstallment;
    private final TextView[] tabs = new TextView[3];
    private final int[] months = {6, 12, 24};
    private int selectedMonths = 12;
    private ImageView btnFavorite;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        laptop = LaptopRepository.getById(getIntent().getIntExtra(EXTRA_LAPTOP_ID, -1));
        if (laptop == null) {
            Toast.makeText(this, "Laptop tidak ditemukan", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        AdminStore.addView(laptop.id);
        bindBasicInfo();
        bindSpecs();
        setupInstallment();
        setupFavorite();
        setupActions();
    }

    private void bindBasicInfo() {
        Ui.tintThumb(findViewById(R.id.hero_area), ContextCompat.getColor(this, R.color.cream_dark));

        android.widget.ImageView hero = findViewById(R.id.iv_hero);
        if (Ui.photoUrl(laptop) != null) {
            android.view.ViewGroup.LayoutParams lp = hero.getLayoutParams();
            lp.width = android.view.ViewGroup.LayoutParams.MATCH_PARENT;
            lp.height = android.view.ViewGroup.LayoutParams.MATCH_PARENT;
            hero.setLayoutParams(lp);
            View area = findViewById(R.id.hero_area);
            area.setOutlineProvider(android.view.ViewOutlineProvider.BACKGROUND);
            area.setClipToOutline(true);
        }
        Ui.bindPhoto(hero, laptop, 0);

        ((TextView) findViewById(R.id.tv_name)).setText(laptop.name);
        ((TextView) findViewById(R.id.tv_price)).setText(Format.rupiah(laptop.price));

        TextView tvStock = findViewById(R.id.tv_stock);
        if (laptop.stock > 0) {
            tvStock.setText("Stok: " + laptop.stock + " unit");
        } else {
            tvStock.setText("Stok habis");
            tvStock.setTextColor(ContextCompat.getColor(this, R.color.orange));
        }

        int score = LaptopRepository.matchScore(laptop, AppState.needIndex, AppState.priorities);
        ((TextView) findViewById(R.id.tv_badge)).setText(
                score + "% cocok untuk " + Format.lower(AppState.NEEDS[AppState.needIndex]));

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
    }

    private void bindSpecs() {
        LinearLayout container = findViewById(R.id.spec_container);
        addSpecRow(container, "Prosesor", laptop.processor, "RAM", laptop.ramGb + " GB");
        addSpecRow(container, "Penyimpanan", laptop.storageLabel,
                "Layar", Format.inci(laptop.screenInch));
        addSpecRow(container, "Baterai", "± " + laptop.batteryHours + " jam",
                "Berat", Format.kg(laptop.weightKg));
    }

    private void addSpecRow(LinearLayout container, String label1, String value1,
                            String label2, String value2) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        if (container.getChildCount() > 0) rowParams.topMargin = Ui.dp(this, 10);
        container.addView(row, rowParams);

        addSpecCell(row, label1, value1, false);
        addSpecCell(row, label2, value2, true);
    }

    private void addSpecCell(LinearLayout row, String label, String value, boolean second) {
        View cell = getLayoutInflater().inflate(R.layout.item_spec, row, false);
        ((TextView) cell.findViewById(R.id.spec_label)).setText(label);
        ((TextView) cell.findViewById(R.id.spec_value)).setText(value);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        if (second) lp.leftMargin = Ui.dp(this, 10);
        row.addView(cell, lp);
    }

    private void setupInstallment() {
        tvInstallment = findViewById(R.id.tv_installment);
        tabs[0] = findViewById(R.id.tab_6);
        tabs[1] = findViewById(R.id.tab_12);
        tabs[2] = findViewById(R.id.tab_24);

        for (int i = 0; i < tabs.length; i++) {
            final int m = months[i];
            tabs[i].setOnClickListener(v -> {
                selectedMonths = m;
                updateInstallment();
            });
        }
        updateInstallment();
    }

    private void updateInstallment() {
        for (int i = 0; i < tabs.length; i++) {
            Ui.setChip(tabs[i], months[i] == selectedMonths);
        }
        // Dibulatkan ke ribuan terdekat, contoh: 7.499.000 / 12 = Rp 625.000
        int perMonth = Math.round(laptop.price / (float) selectedMonths / 1000f) * 1000;
        tvInstallment.setText("± " + Format.rupiah(perMonth));
    }

    private void setupFavorite() {
        btnFavorite = findViewById(R.id.btn_favorite);
        updateFavoriteIcon();
        btnFavorite.setOnClickListener(v -> {
            if (AppState.favoriteIds.contains(laptop.id)) {
                AppState.favoriteIds.remove(laptop.id);
            } else {
                AppState.favoriteIds.add(laptop.id);
            }
            updateFavoriteIcon();
        });
    }

    private void updateFavoriteIcon() {
        boolean fav = AppState.favoriteIds.contains(laptop.id);
        if (fav) {
            btnFavorite.setBackgroundResource(R.drawable.bg_circle_orange);
            btnFavorite.setImageResource(R.drawable.ic_favorite);
            btnFavorite.setColorFilter(ContextCompat.getColor(this, R.color.white));
        } else {
            btnFavorite.setBackgroundResource(R.drawable.bg_circle_white);
            btnFavorite.setImageResource(R.drawable.ic_favorite_border);
            btnFavorite.setColorFilter(ContextCompat.getColor(this, R.color.orange));
        }
    }

    private void setupActions() {
        findViewById(R.id.btn_compare).setOnClickListener(v -> addToCompare());
        findViewById(R.id.btn_wa).setOnClickListener(v -> openWhatsApp());
    }

    private void addToCompare() {
        if (!AppState.compareIds.contains(laptop.id)) {
            if (AppState.compareIds.size() >= 2) {
                Toast.makeText(this,
                        "Sudah ada 2 laptop di perbandingan. Lepas salah satu di daftar hasil.",
                        Toast.LENGTH_LONG).show();
                return;
            }
            AppState.compareIds.add(laptop.id);
        }
        if (AppState.compareIds.size() == 2) {
            startActivity(new Intent(this, CompareActivity.class));
        } else {
            Toast.makeText(this,
                    "Ditambahkan. Pilih 1 laptop lagi untuk dibandingkan.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void openWhatsApp() {
        String message = "Halo " + AppState.STORE_NAME + ", saya tertarik dengan laptop "
                + laptop.name + " (" + Format.rupiah(laptop.price) + "). Apakah masih tersedia?";
        Uri uri = Uri.parse("https://wa.me/" + AppState.WA_NUMBER + "?text=" + Uri.encode(message));
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, uri));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "Tidak ada aplikasi untuk membuka WhatsApp",
                    Toast.LENGTH_SHORT).show();
        }
    }
}
