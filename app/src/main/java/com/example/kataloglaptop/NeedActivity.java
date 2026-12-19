package com.example.kataloglaptop;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

/** Layar 2 - Cari: pilih kebutuhan, budget, dan prioritas. */
public class NeedActivity extends AppCompatActivity {

    private static final int BUDGET_MIN = 3000000;
    private static final int BUDGET_STEP = 500000;

    private static final String[] NEED_SUBS = {
            "Ringan, baterai awet",
            "Grafis kuat, layar mulus",
            "RAM besar, warna akurat",
            "Dokumen, zoom, browsing"
    };
    private static final int[] NEED_ICONS = {
            R.drawable.ic_school, R.drawable.ic_gamepad, R.drawable.ic_brush, R.drawable.ic_work
    };

    private final View[] needCards = new View[4];
    private final TextView[] chips = new TextView[4];
    private TextView tvBudget;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_need);
        BottomNavHelper.setup(this, BottomNavHelper.HOME);

        ((TextView) findViewById(R.id.tv_greeting)).setText("Halo, " + AppState.buyerName);

        buildNeedCards();
        setupBudget();
        setupChips();

        Button btnShow = findViewById(R.id.btn_show);
        btnShow.setOnClickListener(v ->
                startActivity(new Intent(this, ResultActivity.class)));
    }

    private void buildNeedCards() {
        LinearLayout container = findViewById(R.id.need_container);
        for (int row = 0; row < 2; row++) {
            LinearLayout rowLayout = new LinearLayout(this);
            rowLayout.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (row > 0) rowParams.topMargin = Ui.dp(this, 10);
            container.addView(rowLayout, rowParams);

            for (int col = 0; col < 2; col++) {
                final int index = row * 2 + col;
                View card = getLayoutInflater().inflate(R.layout.item_need_card, rowLayout, false);

                ((TextView) card.findViewById(R.id.need_title)).setText(AppState.NEEDS[index]);
                ((TextView) card.findViewById(R.id.need_sub)).setText(NEED_SUBS[index]);
                ((ImageView) card.findViewById(R.id.need_icon)).setImageResource(NEED_ICONS[index]);

                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
                if (col == 1) lp.leftMargin = Ui.dp(this, 10);
                rowLayout.addView(card, lp);

                card.setOnClickListener(v -> {
                    AppState.needIndex = index;
                    updateNeedSelection();
                });
                needCards[index] = card;
            }
        }
        updateNeedSelection();
    }

    private void updateNeedSelection() {
        for (int i = 0; i < needCards.length; i++) {
            boolean selected = (i == AppState.needIndex);
            View card = needCards[i];
            card.setBackgroundResource(selected
                    ? R.drawable.bg_need_card_selected : R.drawable.bg_need_card);

            TextView title = card.findViewById(R.id.need_title);
            TextView sub = card.findViewById(R.id.need_sub);
            ImageView icon = card.findViewById(R.id.need_icon);

            title.setTextColor(ContextCompat.getColor(this,
                    selected ? R.color.white : R.color.text_dark));
            sub.setTextColor(ContextCompat.getColor(this,
                    selected ? R.color.green_soft : R.color.text_muted));
            icon.setColorFilter(ContextCompat.getColor(this,
                    selected ? R.color.yellow : R.color.orange));
        }
    }

    private void setupBudget() {
        tvBudget = findViewById(R.id.tv_budget);
        SeekBar seek = findViewById(R.id.seek_budget);
        seek.setProgress((AppState.budget - BUDGET_MIN) / BUDGET_STEP);
        tvBudget.setText(Format.rupiah(AppState.budget));

        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                AppState.budget = BUDGET_MIN + progress * BUDGET_STEP;
                tvBudget.setText(Format.rupiah(AppState.budget));
            }

            @Override
            public void onStartTrackingTouch(SeekBar bar) {}

            @Override
            public void onStopTrackingTouch(SeekBar bar) {}
        });
    }

    private void setupChips() {
        int[] ids = {R.id.chip_battery, R.id.chip_light, R.id.chip_screen, R.id.chip_perf};
        for (int i = 0; i < ids.length; i++) {
            final String name = AppState.PRIORITIES[i];
            final TextView chip = findViewById(ids[i]);
            chips[i] = chip;
            Ui.setChip(chip, AppState.priorities.contains(name));

            chip.setOnClickListener(v -> {
                if (AppState.priorities.contains(name)) {
                    AppState.priorities.remove(name);
                } else {
                    AppState.priorities.add(name);
                }
                Ui.setChip(chip, AppState.priorities.contains(name));
            });
        }
    }
}
