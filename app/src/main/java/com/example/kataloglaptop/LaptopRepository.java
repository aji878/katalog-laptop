package com.example.kataloglaptop;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * Penyimpan data laptop di memori. Isinya diisi dari JSON remote lewat LaptopApi,
 * lalu logika skor kecocokan ada di sini.
 */
public final class LaptopRepository {

    private LaptopRepository() {}

    private static final List<Laptop> DATA = new ArrayList<>();
    private static boolean loaded = false;

    public static boolean isLoaded() {
        return loaded;
    }

    public static void setAll(List<Laptop> laptops) {
        DATA.clear();
        DATA.addAll(AdminStore.applyOverlay(laptops));
        loaded = true;
    }

    public static List<Laptop> getAll() {
        return Collections.unmodifiableList(DATA);
    }

    public static Laptop getById(int id) {
        for (Laptop l : DATA) {
            if (l.id == id) return l;
        }
        return null;
    }

    /** Skor kecocokan 0-99 berdasarkan kebutuhan dan prioritas yang dipilih pembeli. */
    public static int matchScore(Laptop l, int needIndex, Set<String> priorities) {
        int score = l.needScores[needIndex];
        for (String p : priorities) {
            score += satisfies(l, p) ? 3 : -3;
        }
        return Math.max(0, Math.min(99, score));
    }

    private static boolean satisfies(Laptop l, String priority) {
        if (priority.equals(AppState.PRIORITIES[0])) return l.batteryHours >= 8;
        if (priority.equals(AppState.PRIORITIES[1])) return l.weightKg <= 1.4;
        if (priority.equals(AppState.PRIORITIES[2])) return l.goodScreen;
        if (priority.equals(AppState.PRIORITIES[3])) return l.ramGb >= 16;
        return false;
    }
}
