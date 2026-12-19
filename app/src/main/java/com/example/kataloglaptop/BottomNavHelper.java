package com.example.kataloglaptop;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Typeface;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

/** Mengatur navigasi bawah (Beranda, Katalog, Bandingkan, Favorit). */
public final class BottomNavHelper {

    public static final int HOME = 0;
    public static final int CATALOG = 1;
    public static final int COMPARE = 2;
    public static final int FAVORITE = 3;

    private BottomNavHelper() {}

    public static void setup(final Activity activity, final int active) {
        int[] ids = {R.id.nav_home, R.id.nav_catalog, R.id.nav_compare, R.id.nav_favorite};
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
            case HOME:
                destination = NeedActivity.class;
                break;
            case CATALOG:
                destination = ResultActivity.class;
                break;
            case COMPARE:
                destination = CompareActivity.class;
                break;
            default:
                destination = FavoriteActivity.class;
                break;
        }
        Intent intent = new Intent(activity, destination);
        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        activity.startActivity(intent);
        activity.overridePendingTransition(0, 0);
    }
}
