package com.example.kataloglaptop;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.Locale;

/** Layar 8 - Admin: kelola laptop. */
public class AdminLaptopsActivity extends AppCompatActivity {

    private static final int F_ALL = 0;
    private static final int F_LOW = 1;
    private static final int F_OUT = 2;

    private final TextView[] chips = new TextView[3];
    private int filter = F_ALL;
    private String query = "";
    private LinearLayout box;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_laptops);
        AdminNav.setup(this, AdminNav.LAPTOP);

        box = findViewById(R.id.box_list);
        tvEmpty = findViewById(R.id.tv_empty);

        findViewById(R.id.btn_add).setOnClickListener(
                v -> startActivity(new Intent(this, AdminFormActivity.class)));

        ((EditText) findViewById(R.id.et_search)).addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                query = s.toString().trim().toLowerCase(Locale.ROOT);
                render();
            }
        });

        chips[F_ALL] = findViewById(R.id.chip_all);
        chips[F_LOW] = findViewById(R.id.chip_low);
        chips[F_OUT] = findViewById(R.id.chip_out);
        for (int i = 0; i < chips.length; i++) {
            final int f = i;
            chips[i].setOnClickListener(v -> {
                filter = f;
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
        if (!LaptopRepository.isLoaded()) return;
        for (int i = 0; i < chips.length; i++) Ui.setChip(chips[i], i == filter);
        box.removeAllViews();

        int shown = 0;
        for (final Laptop l : LaptopRepository.getAll()) {
            if (!query.isEmpty() && !l.name.toLowerCase(Locale.ROOT).contains(query)) continue;
            if (filter == F_LOW && !AdminStore.isLow(l)) continue;
            if (filter == F_OUT && l.stock != 0) continue;

            View row = LayoutInflater.from(this).inflate(R.layout.item_admin_laptop, box, false);
            ImageView thumb = row.findViewById(R.id.iv_thumb);
            Ui.tintThumb(thumb, l.thumbColor);
            Ui.bindPhoto(thumb, l, 8);
            ((TextView) row.findViewById(R.id.tv_name)).setText(l.name);
            ((TextView) row.findViewById(R.id.tv_price)).setText(Format.rupiah(l.price));
            AdminNav.bindStockBadge((TextView) row.findViewById(R.id.tv_stock), l);

            row.findViewById(R.id.btn_edit).setOnClickListener(v -> {
                Intent intent = new Intent(this, AdminFormActivity.class);
                intent.putExtra(AdminFormActivity.EXTRA_LAPTOP_ID, l.id);
                startActivity(intent);
            });
            ImageButton del = row.findViewById(R.id.btn_delete);
            del.setColorFilter(ContextCompat.getColor(this, R.color.orange));
            del.setOnClickListener(v -> confirmDelete(l));
            box.addView(row);
            shown++;
        }
        tvEmpty.setVisibility(shown == 0 ? View.VISIBLE : View.GONE);
    }

    private void confirmDelete(final Laptop l) {
        new AlertDialog.Builder(this)
                .setTitle("Hapus laptop?")
                .setMessage(l.name + " akan dihapus dari katalog.")
                .setNegativeButton("Batal", null)
                .setPositiveButton("Hapus", (d, w) -> {
                    AdminStore.deleteLaptop(l.id);
                    Toast.makeText(this, l.name + " dihapus", Toast.LENGTH_SHORT).show();
                    render();
                })
                .show();
    }
}
