package com.example.kataloglaptop;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Typeface;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

import java.util.List;

/** Navigasi bawah admin + beberapa helper bersama untuk layar admin. */
public final class AdminNav {

    public static final int SUMMARY = 0;
    public static final int LAPTOP = 1;
    public static final int REQUEST = 2;
    public static final int STOCK = 3;

    private AdminNav() {}

    public static void setup(final Activity activity, final int active) {
        int[] ids = {R.id.anav_summary, R.id.anav_laptop, R.id.anav_request, R.id.anav_stock};
        for (int i = 0; i < ids.length; i++) {
            View item = activity.findViewById(ids[i]);
            ImageView icon = (ImageView) ((ViewGroup) item).getChildAt(0);
            TextView label = (TextView) ((ViewGroup) item).getChildAt(1);
            int color = ContextCompat.getColor(activity,
                    i == active ? R.color.orange : R.color.text_muted);
            icon.setColorFilter(color);
            label.setTextColor(color);
            label.setTypeface(null, i == active ? Typeface.BOLD : Typeface.NORMAL);

            final int target = i;
            item.setOnClickListener(v -> {
                if (target != active) go(activity, target);
            });
        }
    }

    private static void go(Activity activity, int target) {
        Class<?> destination;
        switch (target) {
            case SUMMARY:
                destination = AdminDashboardActivity.class;
                break;
            case LAPTOP:
                destination = AdminLaptopsActivity.class;
                break;
            case REQUEST:
                destination = AdminRequestsActivity.class;
                break;
            default:
                destination = AdminStockActivity.class;
                break;
        }
        Intent intent = new Intent(activity, destination);
        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        activity.startActivity(intent);
        activity.overridePendingTransition(0, 0);
    }

    /** Pastikan katalog sudah ada di memori (dari server; kalau gagal pakai data contoh). */
    public static void withData(final Activity activity, final Runnable onReady) {
        if (ServerApi.isConfigured()) {
            // Mode server: selalu muat ulang agar data terbaru dari database tampil
            LaptopApi.fetchLaptops(new LaptopApi.Callback() {
                @Override
                public void onSuccess(List<Laptop> laptops) {
                    if (activity.isFinishing() || activity.isDestroyed()) return;
                    LaptopRepository.setAll(laptops);
                    AdminStore.syncFromServer(() -> {
                        if (activity.isFinishing() || activity.isDestroyed()) return;
                        if (!AppState.serverOnline) {
                            AdminStore.seedWaitingIfEmpty(LaptopRepository.getAll());
                        }
                        onReady.run();
                    });
                }

                @Override
                public void onError(String message) {
                    if (activity.isFinishing() || activity.isDestroyed()) return;
                    if (!LaptopRepository.isLoaded()) {
                        LaptopRepository.setAll(AdminStore.offlineSample());
                    }
                    onReady.run();
                }
            });
            return;
        }
        if (LaptopRepository.isLoaded()) {
            AdminStore.seedWaitingIfEmpty(LaptopRepository.getAll());
            onReady.run();
            return;
        }
        LaptopApi.fetchLaptops(new LaptopApi.Callback() {
            @Override
            public void onSuccess(List<Laptop> laptops) {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                LaptopRepository.setAll(laptops);
                AdminStore.seedWaitingIfEmpty(LaptopRepository.getAll());
                onReady.run();
            }

            @Override
            public void onError(String message) {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                LaptopRepository.setAll(AdminStore.offlineSample());
                AdminStore.seedWaitingIfEmpty(LaptopRepository.getAll());
                Toast.makeText(activity,
                        "Katalog online gagal dimuat (" + message + "). Memakai data contoh.",
                        Toast.LENGTH_LONG).show();
                onReady.run();
            }
        });
    }

    /** Isi lencana stok: aman (hijau), menipis (kuning), habis (merah muda). */
    public static void bindStockBadge(TextView badge, Laptop l) {
        if (l.stock == 0) {
            badge.setText("Stok habis");
            badge.setBackgroundResource(R.drawable.bg_badge_stock_out);
        } else if (AdminStore.isLow(l)) {
            badge.setText("Stok menipis: " + l.stock);
            badge.setBackgroundResource(R.drawable.bg_badge_stock_low);
        } else {
            badge.setText("Stok " + l.stock);
            badge.setBackgroundResource(R.drawable.bg_badge_stock_ok);
        }
    }

    /** "2 jam lalu", "kemarin", dst. */
    public static String ago(long time) {
        long diff = System.currentTimeMillis() - time;
        long minutes = diff / 60000L;
        if (minutes < 1) return "baru saja";
        if (minutes < 60) return minutes + " menit lalu";
        long hours = minutes / 60;
        if (hours < 24) return hours + " jam lalu";
        long days = hours / 24;
        return days == 1 ? "kemarin" : days + " hari lalu";
    }
}
