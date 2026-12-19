package com.example.kataloglaptop;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;

/** Penyimpan state sederhana yang dipakai bersama antar layar. */
public final class AppState {

    private AppState() {}

    /**
     * Alamat JSON data laptop di internet (wajib https).
     * Dikosongkan = aplikasi membaca file bawaan app/src/main/assets/laptops.json,
     * jadi langsung jalan tanpa hosting. Isi alamat https bila data mau dipasang online.
     */
    public static final String API_URL = "";

    /**
     * Alamat API server PHP (harus diakhiri "/"). Kosong = mode offline (data dari assets).
     *  - Emulator Android + XAMPP di laptop yang sama : http://192.168.1.7/katalog_laptop/api/
     *  - HP asli (satu WiFi dengan laptop)             : http://192.168.x.x/katalog_laptop/api/
     *  - Hosting online                                : https://domainmu.com/katalog_laptop/api/
     */
    public static final String API_BASE = "http://192.168.1.7/katalog_laptop/api/";

    /** True bila server berhasil dihubungi (diisi otomatis). */
    public static volatile boolean serverOnline = false;
    /** Token admin dari login.php (kosong untuk pembeli / mode offline). */
    public static String adminToken = "";

    /** Context aplikasi (diisi di LoginActivity), dipakai untuk membaca assets. */
    public static android.content.Context appContext;

    /** Akun admin DEMO (hanya untuk tugas; server sungguhan harus memeriksa peran admin). */
    public static final String ADMIN_EMAIL = "admin@toko.com";
    public static final String ADMIN_PASSWORD = "admin123";

    public static final String STORE_NAME = "Katalog Laptop";
    /** Nomor WhatsApp toko: 0838-7598-0681 (format internasional tanpa +). */
    public static final String WA_NUMBER = "6283875980681";

    public static final String[] NEEDS = {"Kuliah", "Gaming", "Desain & Video", "Kantor"};
    public static final String[] PRIORITIES = {
            "Baterai awet", "Ringan dibawa", "Layar bagus", "Performa kencang"
    };

    public static String buyerName = "Pembeli";
    public static int needIndex = 0;
    public static int budget = 8000000;

    public static final Set<String> priorities = new LinkedHashSet<>();
    /** Id laptop yang dicentang untuk dibandingkan (maksimal 2). */
    public static final Set<Integer> compareIds = new LinkedHashSet<>();
    public static final Set<Integer> favoriteIds = new HashSet<>();
}
