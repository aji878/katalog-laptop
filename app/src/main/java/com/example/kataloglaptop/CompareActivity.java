package com.example.kataloglaptop;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

/** Layar 5 - Bandingkan 2 laptop secara berdampingan. */
public class CompareActivity extends AppCompatActivity {

    private TextView tvSub;
    private TextView tvEmpty;
    private View content;
    private LinearLayout tableContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_compare);
        BottomNavHelper.setup(this, BottomNavHelper.COMPARE);

        tvSub = findViewById(R.id.tv_compare_sub);
        tvEmpty = findViewById(R.id.tv_compare_empty);
        content = findViewById(R.id.compare_content);
        tableContainer = findViewById(R.id.table_container);
    }

    @Override
    protected void onResume() {
        super.onResume();
        render();
    }

    private void render() {
        List<Laptop> picks = new ArrayList<>();
        for (Integer id : AppState.compareIds) {
            Laptop l = LaptopRepository.getById(id);
            if (l != null) picks.add(l);
        }

        if (picks.size() < 2) {
            tvSub.setText(picks.size() + " laptop dipilih");
            content.setVisibility(View.GONE);
            tvEmpty.setVisibility(View.VISIBLE);
            return;
        }

        tvEmpty.setVisibility(View.GONE);
        content.setVisibility(View.VISIBLE);

        final Laptop a = picks.get(0);
        final Laptop b = picks.get(1);
        final int need = AppState.needIndex;

        tvSub.setText("2 laptop dipilih · untuk " + Format.lower(AppState.NEEDS[need]));

        ((TextView) findViewById(R.id.tv_name_a)).setText(a.name);
        ((TextView) findViewById(R.id.tv_name_b)).setText(b.name);
        Ui.tintThumb(findViewById(R.id.iv_thumb_a), a.thumbColor);
        Ui.tintThumb(findViewById(R.id.iv_thumb_b), b.thumbColor);

        int scoreA = LaptopRepository.matchScore(a, need, AppState.priorities);
        int scoreB = LaptopRepository.matchScore(b, need, AppState.priorities);

        tableContainer.removeAllViews();
        // cmp > 0: laptop A lebih baik, cmp < 0: laptop B lebih baik, 0: tidak ada sorotan
        addRow("Prosesor", a.processor, b.processor, 0);
        addRow("RAM", a.ramGb + " GB", b.ramGb + " GB", Integer.compare(a.ramGb, b.ramGb));
        addRow("Simpan", a.storageLabel, b.storageLabel, Integer.compare(a.storageGb, b.storageGb));
        addRow("Layar", Format.inci(a.screenInch), Format.inci(b.screenInch), 0);
        addRow("Baterai", "± " + a.batteryHours + " jam", "± " + b.batteryHours + " jam",
                Integer.compare(a.batteryHours, b.batteryHours));
        addRow("Berat", Format.kg(a.weightKg), Format.kg(b.weightKg),
                -Double.compare(a.weightKg, b.weightKg));
        addRow("Harga", Format.rupiah(a.price), Format.rupiah(b.price),
                -Integer.compare(a.price, b.price));
        addRow("Cocok", scoreA + "%", scoreB + "%", Integer.compare(scoreA, scoreB));

        ((TextView) findViewById(R.id.tv_tip_title))
                .setText("UNTUK " + AppState.NEEDS[need].toUpperCase());
        ((TextView) findViewById(R.id.tv_tip_body)).setText(buildTip(a, b));
    }

    private void addRow(String label, String valueA, String valueB, int cmp) {
        View row = getLayoutInflater().inflate(R.layout.item_compare_row, tableContainer, false);
        ((TextView) row.findViewById(R.id.row_label)).setText(label);

        TextView tvA = row.findViewById(R.id.row_a);
        TextView tvB = row.findViewById(R.id.row_b);
        tvA.setText(valueA);
        tvB.setText(valueB);
        tvA.setBackgroundResource(cmp > 0 ? R.drawable.bg_compare_hl : 0);
        tvB.setBackgroundResource(cmp < 0 ? R.drawable.bg_compare_hl : 0);

        tableContainer.addView(row);
    }

    /** Menyusun kesimpulan singkat dari keunggulan masing-masing laptop. */
    private String buildTip(Laptop a, Laptop b) {
        List<String> winsA = new ArrayList<>();
        List<String> winsB = new ArrayList<>();

        collect(winsA, winsB, -Double.compare(a.weightKg, b.weightKg), "lebih ringan");
        collect(winsA, winsB, Integer.compare(a.batteryHours, b.batteryHours),
                "baterainya lebih awet");
        int diff = Math.abs(a.price - b.price);
        collect(winsA, winsB, -Integer.compare(a.price, b.price),
                "lebih murah " + Format.rupiah(diff));
        collect(winsA, winsB, Double.compare(a.screenInch, b.screenInch), "layarnya lebih luas");
        collect(winsA, winsB, Integer.compare(a.ramGb, b.ramGb), "RAM-nya lebih besar");
        collect(winsA, winsB, Integer.compare(a.storageGb, b.storageGb),
                "penyimpanannya lebih lega");

        if (winsA.isEmpty() && winsB.isEmpty()) {
            return "Kedua laptop punya spesifikasi yang setara. Pilih sesuai selera dan budget.";
        }

        Laptop lead = winsA.size() >= winsB.size() ? a : b;
        Laptop other = (lead == a) ? b : a;
        List<String> leadWins = (lead == a) ? winsA : winsB;
        List<String> otherWins = (lead == a) ? winsB : winsA;

        StringBuilder sb = new StringBuilder();
        sb.append(lead.name).append(" ").append(join(leadWins)).append(".");
        if (!otherWins.isEmpty()) {
            sb.append(" Namun, ").append(other.name).append(" ").append(join(otherWins)).append(".");
        }
        return sb.toString();
    }

    private void collect(List<String> winsA, List<String> winsB, int cmp, String phrase) {
        if (cmp > 0) winsA.add(phrase);
        else if (cmp < 0) winsB.add(phrase);
    }

    private String join(List<String> items) {
        if (items.size() == 1) return items.get(0);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) sb.append(i == items.size() - 1 ? " dan " : ", ");
            sb.append(items.get(i));
        }
        return sb.toString();
    }
}
