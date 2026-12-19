package com.example.kataloglaptop;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

/** Helper kecil untuk urusan tampilan. */
public final class Ui {

    private Ui() {}

    public static int dp(Context c, int value) {
        return Math.round(value * c.getResources().getDisplayMetrics().density);
    }

    /** Beri latar kotak membulat dengan warna tertentu (untuk thumbnail laptop). */
    public static void tintThumb(View view, int color) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(color);
        gd.setCornerRadius(dp(view.getContext(), 10));
        view.setBackground(gd);
    }

    /** Alamat lengkap foto laptop, atau null bila tidak ada / server tidak dipakai. */
    public static String photoUrl(Laptop l) {
        if (l.photo == null || l.photo.isEmpty() || !ServerApi.isConfigured()) return null;
        return AppState.API_BASE.replaceAll("api/?$", "") + l.photo;
    }

    /** Tampilkan foto laptop bila ada; kalau tidak, ikon laptop berwarna. */
    public static void bindPhoto(ImageView iv, Laptop l, int paddingDp) {
        String url = photoUrl(l);
        if (url == null) {
            int p = dp(iv.getContext(), paddingDp);
            iv.setTag(null);
            iv.setPadding(p, p, p, p);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            iv.setImageResource(R.drawable.ic_laptop);
        } else {
            iv.setPadding(0, 0, 0, 0);
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            iv.setOutlineProvider(ViewOutlineProvider.BACKGROUND);
            iv.setClipToOutline(true);
            ImageLoader.load(iv, url);
        }
    }

    /** Ubah tampilan chip antara terpilih / tidak terpilih. */
    public static void setChip(TextView chip, boolean selected) {
        Context c = chip.getContext();
        chip.setBackgroundResource(selected ? R.drawable.bg_chip_selected : R.drawable.bg_chip);
        chip.setTextColor(ContextCompat.getColor(c, selected ? R.color.white : R.color.text_dark));
    }
}
