package com.example.kataloglaptop;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** Layar 3 - Hasil: daftar laptop yang cocok. */
public class ResultActivity extends AppCompatActivity implements LaptopAdapter.Listener {

    private static final int SORT_BEST = 0;
    private static final int SORT_CHEAP = 1;
    private static final int SORT_RAM = 2;

    private LaptopAdapter adapter;
    private TextView tvEmpty;
    private View progress;
    private View boxError;
    private TextView tvError;
    private View barSelection;
    private TextView tvSelectedCount;
    private final TextView[] chips = new TextView[3];
    private int sortMode = SORT_BEST;
    private String query = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);
        BottomNavHelper.setup(this, BottomNavHelper.CATALOG);

        tvEmpty = findViewById(R.id.tv_empty);
        progress = findViewById(R.id.progress_loading);
        boxError = findViewById(R.id.box_error);
        tvError = findViewById(R.id.tv_error);
        findViewById(R.id.btn_retry).setOnClickListener(v -> loadData());
        barSelection = findViewById(R.id.bar_selection);
        tvSelectedCount = findViewById(R.id.tv_selected_count);

        bindHeader();

        RecyclerView rv = findViewById(R.id.rv_laptops);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new LaptopAdapter(this);
        rv.setAdapter(adapter);

        EditText etSearch = findViewById(R.id.et_search);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                query = s.toString().trim();
                refresh();
            }
        });

        chips[SORT_BEST] = findViewById(R.id.chip_best);
        chips[SORT_CHEAP] = findViewById(R.id.chip_cheap);
        chips[SORT_RAM] = findViewById(R.id.chip_ram);
        for (int i = 0; i < chips.length; i++) {
            final int mode = i;
            chips[i].setOnClickListener(v -> {
                sortMode = mode;
                updateChips();
                refresh();
            });
        }
        updateChips();

        Button btnCompare = findViewById(R.id.btn_compare_bar);
        btnCompare.setOnClickListener(v -> {
            if (AppState.compareIds.size() < 2) {
                Toast.makeText(this, "Pilih 2 laptop dulu untuk dibandingkan",
                        Toast.LENGTH_SHORT).show();
            } else {
                startActivity(new Intent(this, CompareActivity.class));
            }
        });

        loadData();
        updateBar();
    }

    /** Ambil data dari JSON di internet (sekali saja; berikutnya pakai data di memori). */
    private void loadData() {
        if (LaptopRepository.isLoaded()) {
            progress.setVisibility(View.GONE);
            boxError.setVisibility(View.GONE);
            refresh();
            return;
        }

        progress.setVisibility(View.VISIBLE);
        boxError.setVisibility(View.GONE);
        tvEmpty.setVisibility(View.GONE);

        LaptopApi.fetchLaptops(new LaptopApi.Callback() {
            @Override
            public void onSuccess(List<Laptop> laptops) {
                if (isFinishing() || isDestroyed()) return;
                LaptopRepository.setAll(laptops);
                progress.setVisibility(View.GONE);
                refresh();
            }

            @Override
            public void onError(String message) {
                if (isFinishing() || isDestroyed()) return;
                progress.setVisibility(View.GONE);
                tvError.setText(message);
                boxError.setVisibility(View.VISIBLE);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Pilihan banding bisa berubah dari layar Detail
        adapter.notifyDataSetChanged();
        updateBar();
    }

    private void bindHeader() {
        ((TextView) findViewById(R.id.tv_result_title))
                .setText("Cocok untuk " + Format.lower(AppState.NEEDS[AppState.needIndex]));

        StringBuilder sub = new StringBuilder("Budget sampai Rp ")
                .append(Format.juta(AppState.budget)).append(" jt");
        if (!AppState.priorities.isEmpty()) {
            List<String> names = new ArrayList<>();
            for (String p : AppState.priorities) names.add(Format.lower(p));
            sub.append(" · ").append(String.join(", ", names));
        }
        ((TextView) findViewById(R.id.tv_result_sub)).setText(sub.toString());
    }

    private void updateChips() {
        for (int i = 0; i < chips.length; i++) {
            Ui.setChip(chips[i], i == sortMode);
        }
    }

    private void refresh() {
        if (!LaptopRepository.isLoaded()) return;
        final int need = AppState.needIndex;
        final int mode = sortMode;
        final String q = query.toLowerCase(Locale.ROOT);

        List<Laptop> list = new ArrayList<>();
        for (Laptop l : LaptopRepository.getAll()) {
            if (l.price > AppState.budget) continue;
            if (!q.isEmpty() && !l.name.toLowerCase(Locale.ROOT).contains(q)) continue;
            list.add(l);
        }

        Collections.sort(list, (a, b) -> {
            int scoreA = LaptopRepository.matchScore(a, need, AppState.priorities);
            int scoreB = LaptopRepository.matchScore(b, need, AppState.priorities);
            if (mode == SORT_CHEAP) {
                return Integer.compare(a.price, b.price);
            } else if (mode == SORT_RAM) {
                int byRam = Integer.compare(b.ramGb, a.ramGb);
                return byRam != 0 ? byRam : Integer.compare(scoreB, scoreA);
            }
            return Integer.compare(scoreB, scoreA);
        });

        adapter.submit(list, need);
        tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void updateBar() {
        int count = AppState.compareIds.size();
        barSelection.setVisibility(count > 0 ? View.VISIBLE : View.GONE);
        tvSelectedCount.setText(count + " laptop dipilih");
    }

    @Override
    public void onOpen(Laptop laptop) {
        Intent intent = new Intent(this, DetailActivity.class);
        intent.putExtra(DetailActivity.EXTRA_LAPTOP_ID, laptop.id);
        startActivity(intent);
    }

    @Override
    public void onCompareChanged() {
        updateBar();
    }
}
