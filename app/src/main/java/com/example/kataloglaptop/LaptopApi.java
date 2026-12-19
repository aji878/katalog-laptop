package com.example.kataloglaptop;

import android.graphics.Color;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;

/**
 * Mengambil data laptop dari JSON di internet (AppState.API_URL).
 * JSON boleh berupa array langsung, atau objek dengan kunci "laptops".
 */
public final class LaptopApi {

    public interface Callback {
        void onSuccess(List<Laptop> laptops);

        void onError(String message);
    }

    private static final ExecutorService EXECUTOR = ServerApi.EXEC;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final int DEFAULT_THUMB = Color.parseColor("#E3D5BE");

    private LaptopApi() {}

    /** Jalan di thread latar; callback selalu dipanggil di thread utama. */
    public static void fetchLaptops(final Callback callback) {
        EXECUTOR.execute(() -> {
            HttpURLConnection conn = null;
            try {
                if (ServerApi.isConfigured()) {
                    // Mode server: ambil dari database MySQL lewat PHP
                    try {
                        JSONObject res = ServerApi.request("laptops.php", null);
                        final List<Laptop> fromServer = parse(res.toString());
                        AppState.serverOnline = true;
                        AdminStore.clearOverlay();
                        MAIN.post(() -> callback.onSuccess(fromServer));
                        return;
                    } catch (Exception serverError) {
                        AppState.serverOnline = false;
                        MAIN.post(() -> {
                            if (AppState.appContext != null) {
                                android.widget.Toast.makeText(AppState.appContext,
                                        "Server tidak terhubung, memakai data bawaan (offline)",
                                        android.widget.Toast.LENGTH_LONG).show();
                            }
                        });
                        // lanjut ke data bawaan di bawah
                    }
                }
                if (AppState.API_URL.isEmpty()) {
                    // Mode bawaan: baca laptops.json dari assets aplikasi
                    final List<Laptop> local = parse(
                            readAll(AppState.appContext.getAssets().open("laptops.json")));
                    MAIN.post(() -> callback.onSuccess(local));
                    return;
                }
                URL url = new URL(AppState.API_URL);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);
                conn.setRequestProperty("Accept", "application/json");

                int code = conn.getResponseCode();
                if (code != HttpURLConnection.HTTP_OK) {
                    throw new IOException("Server membalas kode " + code);
                }

                final List<Laptop> result = parse(readAll(conn.getInputStream()));
                MAIN.post(() -> callback.onSuccess(result));
            } catch (final Exception e) {
                final String message;
                if (e instanceof UnknownHostException) {
                    message = "Tidak ada koneksi internet";
                } else if (e instanceof JSONException) {
                    message = "Format data JSON tidak sesuai";
                } else {
                    message = e.getMessage() != null ? e.getMessage() : "Gagal memuat data";
                }
                MAIN.post(() -> callback.onError(message));
            } finally {
                if (conn != null) conn.disconnect();
            }
        });
    }

    private static String readAll(InputStream in) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader =
                     new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append('\n');
            }
        }
        return sb.toString();
    }

    private static List<Laptop> parse(String body) throws JSONException {
        Object root = new JSONTokener(body).nextValue();
        JSONArray array;
        if (root instanceof JSONArray) {
            array = (JSONArray) root;
        } else if (root instanceof JSONObject) {
            array = ((JSONObject) root).getJSONArray("laptops");
        } else {
            throw new JSONException("Format tidak dikenali");
        }

        List<Laptop> list = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            JSONObject o = array.getJSONObject(i);

            int[] scores = new int[4];
            JSONArray s = o.optJSONArray("needScores");
            for (int k = 0; k < scores.length; k++) {
                scores[k] = (s != null) ? s.optInt(k, 50) : 50;
            }

            list.add(new Laptop(
                    o.getInt("id"),
                    o.getString("name"),
                    o.optString("brand", ""),
                    o.getString("processor"),
                    o.getInt("ramGb"),
                    o.getString("storageLabel"),
                    o.getInt("storageGb"),
                    o.getDouble("screenInch"),
                    o.getInt("batteryHours"),
                    o.getDouble("weightKg"),
                    o.getInt("price"),
                    o.getInt("stock"),
                    o.optBoolean("goodScreen", false),
                    parseColor(o.optString("thumbColor", "")),
                    scores,
                    o.optString("photo", "")));
        }
        return list;
    }

    private static int parseColor(String hex) {
        try {
            return Color.parseColor(hex);
        } catch (IllegalArgumentException e) {
            return DEFAULT_THUMB;
        }
    }
}
