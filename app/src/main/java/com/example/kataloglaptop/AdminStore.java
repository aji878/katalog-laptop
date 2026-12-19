package com.example.kataloglaptop;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Penyimpanan data admin di perangkat (SharedPreferences, isi berupa JSON).
 *
 * Katalog dasar tetap dibaca dari JSON online (read-only). Perubahan admin
 * (tambah / ubah / hapus laptop, stok) disimpan sebagai "lapisan" di atas katalog itu.
 * Permintaan pembeli, peminat stok, jumlah dilihat, dan batas stok menipis juga
 * disimpan di sini. CATATAN: semuanya hanya ada di HP ini. Untuk toko sungguhan data ini
 * harus dipindah ke server (lihat README).
 */
public final class AdminStore {

    public static final int STATUS_BARU = 0;
    public static final int STATUS_DIPROSES = 1;
    public static final int STATUS_SELESAI = 2;

    public static final String[] BRANDS = {"Apple", "ASUS", "Acer", "Lenovo", "HP", "Dell", "MSI", "Samsung", "Axioo", "Lainnya"};

    private static final String PREFS = "admin_store";
    private static final String K_DELETED = "deleted";
    private static final String K_CUSTOM = "custom";
    private static final String K_REQUESTS = "requests";
    private static final String K_WAITING = "waiting";
    private static final String K_VIEWS = "views";
    private static final String K_THRESHOLD = "threshold";
    private static final String K_SEEDED = "seeded";

    private static SharedPreferences prefs;
    /** Katalog dasar terakhir (dari server atau data contoh). */
    private static List<Laptop> base = new ArrayList<>();

    private AdminStore() {}

    public static void init(Context context) {
        if (prefs == null) {
            prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            seedOnce();
        }
    }

    public static boolean isReady() {
        return prefs != null;
    }

    // --------------------------------------------------------------- server

    /** Hapus perubahan lokal; dipanggil saat katalog berhasil dimuat dari server. */
    public static void clearOverlay() {
        if (prefs == null) return;
        prefs.edit().remove(K_CUSTOM).remove(K_DELETED).apply();
    }

    /** Muat permintaan, peminat, dilihat, dan batas stok dari server ke penyimpanan lokal. */
    public static void syncFromServer(final Runnable done) {
        if (prefs == null || !AppState.serverOnline) {
            done.run();
            return;
        }
        ServerApi.EXEC.execute(() -> {
            try {
                JSONObject d = ServerApi.request("data.php", null);
                prefs.edit()
                        .putString(K_REQUESTS, d.optJSONArray("requests") == null ? "[]"
                                : d.optJSONArray("requests").toString())
                        .putString(K_WAITING, d.optJSONArray("waiting") == null ? "[]"
                                : d.optJSONArray("waiting").toString())
                        .putString(K_VIEWS, d.optJSONObject("views") == null ? "{}"
                                : d.optJSONObject("views").toString())
                        .putInt(K_THRESHOLD, d.optInt("threshold", 2))
                        .putBoolean("waiting_seeded", true)
                        .apply();
            } catch (Exception ignored) {
                // tetap pakai data lokal terakhir
            }
            new Handler(Looper.getMainLooper()).post(done);
        });
    }

    private static JSONObject body() {
        JSONObject o = new JSONObject();
        try {
            o.put("token", AppState.adminToken);
        } catch (JSONException ignored) {
        }
        return o;
    }

    private static void push(String file, JSONObject o) {
        ServerApi.postAsync(file, o);
    }

    // ------------------------------------------------------------------ katalog

    /** Gabungkan katalog dasar dengan perubahan admin. Dipanggil dari LaptopRepository.setAll. */
    public static List<Laptop> applyOverlay(List<Laptop> source) {
        base = new ArrayList<>(source);
        if (prefs == null) return new ArrayList<>(source);

        JSONArray deleted = readArray(K_DELETED);
        JSONObject custom = readObject(K_CUSTOM);
        List<Laptop> out = new ArrayList<>();
        List<Integer> used = new ArrayList<>();

        for (Laptop l : source) {
            if (contains(deleted, l.id)) continue;
            JSONObject c = custom.optJSONObject(String.valueOf(l.id));
            out.add(c != null ? fromJson(c) : l);
            used.add(l.id);
        }
        java.util.Iterator<String> keys = custom.keys();
        while (keys.hasNext()) {
            String key = keys.next();
            int id;
            try {
                id = Integer.parseInt(key);
            } catch (NumberFormatException e) {
                continue;
            }
            if (used.contains(id) || contains(deleted, id)) continue;
            JSONObject c = custom.optJSONObject(key);
            if (c != null) out.add(fromJson(c));
        }
        java.util.Collections.sort(out, (a, b) -> Integer.compare(a.id, b.id));
        return out;
    }

    /** Pasang ulang katalog ke repository setelah admin mengubah sesuatu. */
    public static void refreshRepository() {
        LaptopRepository.setAll(base);
    }

    public static int nextId() {
        int max = 0;
        for (Laptop l : base) max = Math.max(max, l.id);
        for (Laptop l : LaptopRepository.getAll()) max = Math.max(max, l.id);
        JSONObject custom = readObject(K_CUSTOM);
        java.util.Iterator<String> keys = custom.keys();
        while (keys.hasNext()) {
            try {
                max = Math.max(max, Integer.parseInt(keys.next()));
            } catch (NumberFormatException ignored) {
            }
        }
        return max + 1;
    }

    /** Simpan laptop baru atau hasil ubahan. */
    public static void saveLaptop(Laptop l) {
        JSONObject custom = readObject(K_CUSTOM);
        try {
            custom.put(String.valueOf(l.id), toJson(l));
        } catch (JSONException ignored) {
        }
        prefs.edit().putString(K_CUSTOM, custom.toString()).apply();
        // kalau sebelumnya dihapus, batalkan penghapusan
        JSONArray deleted = readArray(K_DELETED);
        JSONArray kept = new JSONArray();
        for (int i = 0; i < deleted.length(); i++) {
            if (deleted.optInt(i) != l.id) kept.put(deleted.optInt(i));
        }
        prefs.edit().putString(K_DELETED, kept.toString()).apply();
        refreshRepository();
        try {
            JSONObject o = body();
            JSONObject lj = toJson(l);
            lj.put("thumbColor", String.format("#%06X", 0xFFFFFF & l.thumbColor));
            o.put("laptop", lj);
            push("laptop_save.php", o);
        } catch (JSONException ignored) {
        }
    }

    public static void deleteLaptop(int id) {
        JSONArray deleted = readArray(K_DELETED);
        if (!contains(deleted, id)) deleted.put(id);
        JSONObject custom = readObject(K_CUSTOM);
        custom.remove(String.valueOf(id));
        prefs.edit()
                .putString(K_DELETED, deleted.toString())
                .putString(K_CUSTOM, custom.toString())
                .apply();
        AppState.favoriteIds.remove(id);
        AppState.compareIds.remove(id);
        refreshRepository();
        try {
            JSONObject o = body();
            o.put("id", id);
            push("laptop_delete.php", o);
        } catch (JSONException ignored) {
        }
    }

    public static void setStock(Laptop l, int stock) {
        saveLaptop(l.withStock(stock));
    }

    // -------------------------------------------------------------- batas stok

    public static int getThreshold() {
        return prefs == null ? 2 : prefs.getInt(K_THRESHOLD, 2);
    }

    public static void setThreshold(int value) {
        int v = Math.max(1, Math.min(20, value));
        prefs.edit().putInt(K_THRESHOLD, v).apply();
        try {
            JSONObject o = body();
            o.put("value", v);
            push("threshold.php", o);
        } catch (JSONException ignored) {
        }
    }

    /** Stok menipis = masih ada tapi sudah di bawah / sama dengan batas. */
    public static boolean isLow(Laptop l) {
        return l.stock > 0 && l.stock <= getThreshold();
    }

    public static int countLow() {
        int n = 0;
        for (Laptop l : LaptopRepository.getAll()) if (isLow(l)) n++;
        return n;
    }

    // ------------------------------------------------------------ dilihat

    public static void addView(int laptopId) {
        if (prefs == null) return;
        JSONObject v = readObject(K_VIEWS);
        try {
            v.put(String.valueOf(laptopId), v.optInt(String.valueOf(laptopId), 0) + 1);
        } catch (JSONException ignored) {
        }
        prefs.edit().putString(K_VIEWS, v.toString()).apply();
        try {
            JSONObject o = new JSONObject();
            o.put("id", laptopId);
            push("view.php", o);
        } catch (JSONException ignored) {
        }
    }

    public static int getViews(int laptopId) {
        return readObject(K_VIEWS).optInt(String.valueOf(laptopId), 0);
    }

    // -------------------------------------------------------------- permintaan

    public static final class Request {
        public final int id;
        public final String text;
        public final String buyer;
        public final long time;
        public final int status;

        Request(int id, String text, String buyer, long time, int status) {
            this.id = id;
            this.text = text;
            this.buyer = buyer;
            this.time = time;
            this.status = status;
        }
    }

    public static void addRequest(String buyer, String text) {
        addRequestAt(buyer, text, System.currentTimeMillis(), STATUS_BARU);
        try {
            JSONObject o = new JSONObject();
            o.put("buyer", buyer);
            o.put("text", text);
            push("request_add.php", o);
        } catch (JSONException ignored) {
        }
    }

    private static void addRequestAt(String buyer, String text, long time, int status) {
        JSONArray arr = readArray(K_REQUESTS);
        int id = 1;
        for (int i = 0; i < arr.length(); i++) id = Math.max(id, arr.optJSONObject(i).optInt("id") + 1);
        try {
            JSONObject o = new JSONObject();
            o.put("id", id);
            o.put("text", text);
            o.put("buyer", buyer);
            o.put("time", time);
            o.put("status", status);
            arr.put(o);
        } catch (JSONException ignored) {
        }
        prefs.edit().putString(K_REQUESTS, arr.toString()).apply();
    }

    public static List<Request> getRequests() {
        JSONArray arr = readArray(K_REQUESTS);
        List<Request> list = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.optJSONObject(i);
            if (o == null) continue;
            list.add(new Request(o.optInt("id"), o.optString("text"), o.optString("buyer"),
                    o.optLong("time"), o.optInt("status")));
        }
        java.util.Collections.sort(list, (a, b) -> Long.compare(b.time, a.time));
        return list;
    }

    public static int countRequests(int status) {
        int n = 0;
        for (Request r : getRequests()) if (r.status == status) n++;
        return n;
    }

    public static void setRequestStatus(int requestId, int status) {
        JSONArray arr = readArray(K_REQUESTS);
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.optJSONObject(i);
            if (o != null && o.optInt("id") == requestId) {
                try {
                    o.put("status", status);
                } catch (JSONException ignored) {
                }
            }
        }
        prefs.edit().putString(K_REQUESTS, arr.toString()).apply();
        try {
            JSONObject o = body();
            o.put("id", requestId);
            o.put("status", status);
            push("request_status.php", o);
        } catch (JSONException ignored) {
        }
    }

    // ------------------------------------------------------- peminat stok habis

    /** Pembeli minta dikabari saat laptop ini tersedia lagi. */
    public static void addWaiting(int laptopId, String buyer) {
        if (isWaiting(laptopId, buyer)) return;
        JSONArray arr = readArray(K_WAITING);
        try {
            JSONObject o = new JSONObject();
            o.put("laptopId", laptopId);
            o.put("buyer", buyer);
            arr.put(o);
        } catch (JSONException ignored) {
        }
        prefs.edit().putString(K_WAITING, arr.toString()).apply();
        pushWaiting("add", laptopId, buyer);
    }

    private static void pushWaiting(String action, int laptopId, String buyer) {
        try {
            JSONObject o = body();
            o.put("action", action);
            o.put("laptopId", laptopId);
            o.put("buyer", buyer);
            push("waiting.php", o);
        } catch (JSONException ignored) {
        }
    }

    public static void removeWaiting(int laptopId, String buyer) {
        JSONArray arr = readArray(K_WAITING);
        JSONArray kept = new JSONArray();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.optJSONObject(i);
            if (o != null && !(o.optInt("laptopId") == laptopId && o.optString("buyer").equals(buyer))) {
                kept.put(o);
            }
        }
        prefs.edit().putString(K_WAITING, kept.toString()).apply();
        pushWaiting("remove", laptopId, buyer);
    }

    public static boolean isWaiting(int laptopId, String buyer) {
        JSONArray arr = readArray(K_WAITING);
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.optJSONObject(i);
            if (o != null && o.optInt("laptopId") == laptopId && o.optString("buyer").equals(buyer)) {
                return true;
            }
        }
        return false;
    }

    public static int waitingCount(int laptopId) {
        JSONArray arr = readArray(K_WAITING);
        int n = 0;
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.optJSONObject(i);
            if (o != null && o.optInt("laptopId") == laptopId) n++;
        }
        return n;
    }

    /** Kabari semua peminat laptop ini; mengembalikan jumlah yang dikabari. */
    public static int notifyAllWaiting(int laptopId) {
        JSONArray arr = readArray(K_WAITING);
        JSONArray kept = new JSONArray();
        int count = 0;
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.optJSONObject(i);
            if (o == null) continue;
            if (o.optInt("laptopId") == laptopId) count++;
            else kept.put(o);
        }
        prefs.edit().putString(K_WAITING, kept.toString()).apply();
        pushWaiting("notify", laptopId, "");
        return count;
    }

    /** Laptop (id) yang punya peminat, untuk daftar "Menunggu stok". */
    public static List<Integer> waitingLaptopIds() {
        JSONArray arr = readArray(K_WAITING);
        List<Integer> ids = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.optJSONObject(i);
            if (o != null && !ids.contains(o.optInt("laptopId"))) ids.add(o.optInt("laptopId"));
        }
        return ids;
    }

    // ---------------------------------------------------------------- data contoh

    /** Isi awal data demo supaya layar admin tidak kosong saat pertama dicoba. */
    private static void seedOnce() {
        if (prefs.getBoolean(K_SEEDED, false)) return;
        long now = System.currentTimeMillis();
        addRequestAt("Dimas", "RAM 16 GB untuk edit video", now - 2L * 3600_000L, STATUS_BARU);
        addRequestAt("Sari", "Laptop ringan di bawah Rp 6 jt", now - 26L * 3600_000L, STATUS_BARU);
        addRequestAt("Rani", "Laptop gaming murah", now - 50L * 3600_000L, STATUS_DIPROSES);
        JSONObject v = new JSONObject();
        try {
            int[] demo = {126, 94, 61, 38, 25, 12};
            for (int i = 0; i < demo.length; i++) v.put(String.valueOf(i + 1), demo[i]);
        } catch (JSONException ignored) {
        }
        prefs.edit().putString(K_VIEWS, v.toString()).putBoolean(K_SEEDED, true).apply();
    }

    /** Beberapa peminat contoh untuk laptop yang stoknya habis (dipanggil sekali). */
    public static void seedWaitingIfEmpty(List<Laptop> all) {
        if (prefs == null || AppState.serverOnline || readArray(K_WAITING).length() > 0
                || prefs.getBoolean("waiting_seeded", false)) return;
        for (Laptop l : all) {
            if (l.stock == 0) {
                String[] names = {"Dimas", "Sari", "Rani", "Budi"};
                for (String n : names) addWaiting(l.id, n);
                break;
            }
        }
        prefs.edit().putBoolean("waiting_seeded", true).apply();
    }

    /** Data contoh bila katalog online tidak bisa dimuat. */
    public static List<Laptop> offlineSample() {
        List<Laptop> l = new ArrayList<>();
        l.add(new Laptop(1, "Nusa Slim 14", "Ryzen 5", 8, "SSD 512 GB", 512, 14, 9, 1.3, 7499000, 3, false, Color.parseColor("#E3D5BE"), new int[]{92, 55, 62, 90}));
        l.add(new Laptop(2, "Garuda Air 15", "Core i5", 8, "SSD 512 GB", 512, 15.6, 7, 1.7, 7899000, 5, true, Color.parseColor("#CFE0D0"), new int[]{85, 60, 66, 88}));
        l.add(new Laptop(3, "Pelajar Lite 14", "Core i3", 8, "SSD 256 GB", 256, 14, 6, 1.4, 4799000, 1, false, Color.parseColor("#EBCFC3"), new int[]{78, 35, 40, 82}));
        l.add(new Laptop(5, "Kriya Pro 16", "Ryzen 7", 16, "SSD 1 TB", 1000, 16, 8, 1.8, 11499000, 0, true, Color.parseColor("#EBCFC3"), new int[]{80, 70, 94, 84}));
        return l;
    }

    // --------------------------------------------------------------------- JSON

    private static JSONObject toJson(Laptop l) throws JSONException {
        JSONObject o = new JSONObject();
        o.put("id", l.id);
        o.put("name", l.name);
        o.put("brand", l.brand);
        o.put("photo", l.photo);
        o.put("processor", l.processor);
        o.put("ramGb", l.ramGb);
        o.put("storageLabel", l.storageLabel);
        o.put("storageGb", l.storageGb);
        o.put("screenInch", l.screenInch);
        o.put("batteryHours", l.batteryHours);
        o.put("weightKg", l.weightKg);
        o.put("price", l.price);
        o.put("stock", l.stock);
        o.put("goodScreen", l.goodScreen);
        o.put("thumbColor", l.thumbColor);
        JSONArray s = new JSONArray();
        for (int v : l.needScores) s.put(v);
        o.put("needScores", s);
        return o;
    }

    private static Laptop fromJson(JSONObject o) {
        int[] scores = new int[4];
        JSONArray s = o.optJSONArray("needScores");
        for (int i = 0; i < 4; i++) scores[i] = s != null ? s.optInt(i, 50) : 50;
        return new Laptop(o.optInt("id"), o.optString("name"), o.optString("brand"),
                o.optString("processor"), o.optInt("ramGb"), o.optString("storageLabel"),
                o.optInt("storageGb"), o.optDouble("screenInch"), o.optInt("batteryHours"),
                o.optDouble("weightKg"), o.optInt("price"), o.optInt("stock"),
                o.optBoolean("goodScreen"), o.optInt("thumbColor", Color.parseColor("#E3D5BE")),
                scores, o.optString("photo", ""));
    }

    private static JSONArray readArray(String key) {
        try {
            return new JSONArray(prefs.getString(key, "[]"));
        } catch (JSONException e) {
            return new JSONArray();
        }
    }

    private static JSONObject readObject(String key) {
        try {
            return new JSONObject(prefs.getString(key, "{}"));
        } catch (JSONException e) {
            return new JSONObject();
        }
    }

    private static boolean contains(JSONArray arr, int id) {
        for (int i = 0; i < arr.length(); i++) if (arr.optInt(i) == id) return true;
        return false;
    }
}
