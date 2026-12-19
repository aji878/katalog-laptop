package com.example.kataloglaptop;

import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Pemanggil API server PHP (AppState.API_BASE). Semua permintaan lewat SATU thread
 * latar yang berurutan, jadi "simpan" selalu selesai sebelum "muat ulang" berikutnya.
 */
public final class ServerApi {

    public interface Callback {
        /** Dipanggil di thread utama. body = JSON balasan server. */
        void onResult(boolean networkOk, JSONObject body, String errorMessage);
    }

    static final ExecutorService EXEC = Executors.newSingleThreadExecutor();
    static final Handler MAIN = new Handler(Looper.getMainLooper());

    private ServerApi() {}

    public static boolean isConfigured() {
        return !AppState.API_BASE.isEmpty();
    }

    /** Lakukan GET/POST di thread latar (dipakai juga oleh LaptopApi). */
    static JSONObject request(String file, JSONObject postBody) throws Exception {
        URL url = new URL(AppState.API_BASE + file);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        try {
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(10000);
            conn.setRequestProperty("Accept", "application/json");
            if (postBody != null) {
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(postBody.toString().getBytes(StandardCharsets.UTF_8));
                }
            } else {
                conn.setRequestMethod("GET");
            }
            int code = conn.getResponseCode();
            InputStream in = code >= 400 ? conn.getErrorStream() : conn.getInputStream();
            String text = in == null ? "" : readAll(in);
            if (text.trim().isEmpty()) throw new IOException("Server membalas kode " + code);
            return new JSONObject(text);   // balasan error server juga berupa JSON {ok:false,message}
        } finally {
            conn.disconnect();
        }
    }

    private static String readAll(InputStream in) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = r.readLine()) != null) sb.append(line).append('\n');
        }
        return sb.toString();
    }

    /** POST dengan callback (untuk login, daftar). */
    public static void post(final String file, final JSONObject body, final Callback cb) {
        EXEC.execute(() -> {
            try {
                final JSONObject res = request(file, body);
                MAIN.post(() -> cb.onResult(true, res, null));
            } catch (final Exception e) {
                MAIN.post(() -> cb.onResult(false, null,
                        e.getMessage() != null ? e.getMessage() : "Gagal terhubung ke server"));
            }
        });
    }

    /** Kirim perubahan ke server tanpa menunggu hasil; kalau gagal, tampilkan pesan. */
    public static void postAsync(final String file, final JSONObject body) {
        if (!AppState.serverOnline) return;
        EXEC.execute(() -> {
            try {
                final JSONObject res = request(file, body);
                if (!res.optBoolean("ok", false)) {
                    toast("Server menolak: " + res.optString("message", "gagal menyimpan")
                            + (res.has("detail") ? " (" + res.optString("detail") + ")" : ""));
                }
            } catch (Exception e) {
                toast("Gagal menyimpan ke server");
            }
        });
    }

    private static void toast(final String message) {
        if (AppState.appContext == null) return;
        MAIN.post(() -> Toast.makeText(AppState.appContext, message, Toast.LENGTH_LONG).show());
    }
}
