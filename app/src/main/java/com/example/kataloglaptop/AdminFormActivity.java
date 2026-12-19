package com.example.kataloglaptop;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.util.Base64;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Layar 9 - Admin: tambah / ubah laptop. */
public class AdminFormActivity extends AppCompatActivity {

    public static final String EXTRA_LAPTOP_ID = "laptop_id";

    private static final int[] THUMBS = {
            Color.parseColor("#E3D5BE"), Color.parseColor("#CFE0D0"),
            Color.parseColor("#EBCFC3"), Color.parseColor("#F6DE8D")};
    private static final Pattern NUMBER = Pattern.compile("\\d+(?:[.,]\\d+)?");

    private Laptop editing;     // null = mode tambah
    private EditText etName, etPrice, etCpu, etRam, etStorage, etScreen, etBattery, etWeight;
    private Spinner spBrand;
    private TextView tvQty;
    private final TextView[] needChips = new TextView[4];
    private final boolean[] needOn = new boolean[4];
    private int stock = 1;
    private static final int REQ_PICK_PHOTO = 41;
    private String photoPath = "";   // lokasi foto di server (relatif)
    private ImageView ivPhoto;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_form);

        etName = findViewById(R.id.et_name);
        etPrice = findViewById(R.id.et_price);
        etCpu = findViewById(R.id.et_cpu);
        etRam = findViewById(R.id.et_ram);
        etStorage = findViewById(R.id.et_storage);
        etScreen = findViewById(R.id.et_screen);
        etBattery = findViewById(R.id.et_battery);
        etWeight = findViewById(R.id.et_weight);
        spBrand = findViewById(R.id.sp_brand);
        tvQty = findViewById(R.id.tv_qty);

        String[] brands = new String[AdminStore.BRANDS.length + 1];
        brands[0] = "Pilih merek";
        System.arraycopy(AdminStore.BRANDS, 0, brands, 1, AdminStore.BRANDS.length);
        ArrayAdapter<String> brandAdapter =
                new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, brands);
        spBrand.setAdapter(brandAdapter);

        needChips[0] = findViewById(R.id.chip_need0);
        needChips[1] = findViewById(R.id.chip_need1);
        needChips[2] = findViewById(R.id.chip_need2);
        needChips[3] = findViewById(R.id.chip_need3);
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            needChips[i].setOnClickListener(v -> {
                needOn[idx] = !needOn[idx];
                updateNeedChips();
            });
        }

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        findViewById(R.id.btn_minus).setOnClickListener(v -> setStock(stock - 1));
        findViewById(R.id.btn_plus).setOnClickListener(v -> setStock(stock + 1));
        ivPhoto = findViewById(R.id.iv_photo_preview);
        findViewById(R.id.btn_photo).setOnClickListener(v -> pickPhoto());
        findViewById(R.id.btn_save).setOnClickListener(v -> save());
        findViewById(R.id.btn_delete).setOnClickListener(v -> confirmDelete());

        AdminNav.withData(this, this::prefill);
    }

    private void prefill() {
        int id = getIntent().getIntExtra(EXTRA_LAPTOP_ID, -1);
        editing = LaptopRepository.getById(id);
        if (editing != null) {
            photoPath = editing.photo;
            showPreview();
        }

        if (editing == null) {
            ((TextView) findViewById(R.id.tv_form_title)).setText("Tambah laptop");
            findViewById(R.id.btn_delete).setVisibility(View.GONE);
            setStock(1);
            updateNeedChips();
            return;
        }

        ((TextView) findViewById(R.id.tv_form_title)).setText("Ubah laptop");
        etName.setText(editing.name);
        etPrice.setText(String.valueOf(editing.price));
        etCpu.setText(editing.processor);
        etRam.setText(editing.ramGb + " GB");
        etStorage.setText(editing.storageLabel);
        etScreen.setText(trimNumber(editing.screenInch) + " inci");
        etBattery.setText(editing.batteryHours + " jam");
        etWeight.setText(trimNumber(editing.weightKg).replace('.', ',') + " kg");
        for (int i = 0; i < AdminStore.BRANDS.length; i++) {
            if (AdminStore.BRANDS[i].equals(editing.brand)) spBrand.setSelection(i + 1);
        }
        for (int i = 0; i < 4; i++) needOn[i] = editing.needScores[i] >= 70;
        setStock(editing.stock);
        updateNeedChips();
    }

    private static String trimNumber(double v) {
        return v == Math.floor(v) ? String.valueOf((long) v) : String.valueOf(v);
    }

    private void updateNeedChips() {
        for (int i = 0; i < 4; i++) Ui.setChip(needChips[i], needOn[i]);
    }

    private void setStock(int value) {
        stock = Math.max(0, Math.min(999, value));
        tvQty.setText(String.valueOf(stock));
    }

    /** Ambil angka pertama dari teks, mis. "± 9 jam" -> 9, "1,3 kg" -> 1.3. */
    private static double firstNumber(String text) {
        Matcher m = NUMBER.matcher(text);
        if (!m.find()) return Double.NaN;
        return Double.parseDouble(m.group().replace(',', '.'));
    }

    private void save() {
        String name = etName.getText().toString().trim();
        String cpu = etCpu.getText().toString().trim();
        String storageLabel = etStorage.getText().toString().trim();
        String priceDigits = etPrice.getText().toString().replaceAll("[^0-9]", "");
        double ram = firstNumber(etRam.getText().toString());
        double screen = firstNumber(etScreen.getText().toString());
        double battery = firstNumber(etBattery.getText().toString());
        double weight = firstNumber(etWeight.getText().toString());
        double storageNum = firstNumber(storageLabel);

        if (name.isEmpty()) { fail(etName, "Nama laptop wajib diisi"); return; }
        if (priceDigits.isEmpty() || priceDigits.length() > 9 || Long.parseLong(priceDigits) <= 0) {
            fail(etPrice, "Isi harga dengan angka"); return;
        }
        if (cpu.isEmpty()) { fail(etCpu, "Prosesor wajib diisi"); return; }
        if (Double.isNaN(ram)) { fail(etRam, "Isi RAM, contoh: 8 GB"); return; }
        if (storageLabel.isEmpty() || Double.isNaN(storageNum)) {
            fail(etStorage, "Contoh: SSD 512 GB"); return;
        }
        if (Double.isNaN(screen)) { fail(etScreen, "Contoh: 14 inci"); return; }
        if (Double.isNaN(battery)) { fail(etBattery, "Contoh: 9 jam"); return; }
        if (Double.isNaN(weight)) { fail(etWeight, "Contoh: 1,3 kg"); return; }

        int storageGb = (int) Math.round(storageNum);
        if (storageLabel.toLowerCase().contains("tb")) storageGb = (int) Math.round(storageNum * 1000);

        int id = editing != null ? editing.id : AdminStore.nextId();
        int pos = spBrand.getSelectedItemPosition();
        String brand = pos > 0 ? AdminStore.BRANDS[pos - 1] : "";

        // Skor kecocokan: pertahankan angka lama bila pilihannya tidak berubah.
        int[] scores = new int[4];
        for (int i = 0; i < 4; i++) {
            int old = editing != null ? editing.needScores[i] : (needOn[i] ? 85 : 45);
            if (needOn[i] && old < 70) scores[i] = 85;
            else if (!needOn[i] && old >= 70) scores[i] = 45;
            else scores[i] = old;
        }

        boolean goodScreen = editing != null && editing.goodScreen;
        String photo = photoPath;
        int thumb = editing != null ? editing.thumbColor : THUMBS[id % THUMBS.length];

        Laptop l = new Laptop(id, name, brand, cpu, (int) Math.round(ram), storageLabel, storageGb,
                screen, (int) Math.round(battery), weight, Integer.parseInt(priceDigits), stock,
                goodScreen, thumb, scores, photo);
        AdminStore.saveLaptop(l);
        Toast.makeText(this, name + " disimpan", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void fail(EditText field, String message) {
        field.setError(message);
        field.requestFocus();
    }

    private void confirmDelete() {
        if (editing == null) return;
        new AlertDialog.Builder(this)
                .setTitle("Hapus laptop?")
                .setMessage(editing.name + " akan dihapus dari katalog.")
                .setNegativeButton("Batal", null)
                .setPositiveButton("Hapus", (d, w) -> {
                    AdminStore.deleteLaptop(editing.id);
                    finish();
                })
                .show();
    }

    // --------------------------------------------------------------- foto

    private void pickPhoto() {
        if (!AppState.serverOnline || AppState.adminToken.isEmpty()) {
            Toast.makeText(this, "Unggah foto butuh koneksi ke server. Masuk sebagai admin saat server aktif.",
                    Toast.LENGTH_LONG).show();
            return;
        }
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        startActivityForResult(Intent.createChooser(intent, "Pilih foto laptop"), REQ_PICK_PHOTO);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_PICK_PHOTO && resultCode == RESULT_OK && data != null
                && data.getData() != null) {
            uploadPhoto(data.getData());
        }
    }

    /** Kecilkan foto (maks. 900 px, JPEG) lalu kirim ke server. */
    private void uploadPhoto(final Uri uri) {
        Toast.makeText(this, "Mengunggah foto...", Toast.LENGTH_SHORT).show();
        ServerApi.EXEC.execute(() -> {
            try {
                BitmapFactory.Options bounds = new BitmapFactory.Options();
                bounds.inJustDecodeBounds = true;
                try (InputStream in = getContentResolver().openInputStream(uri)) {
                    BitmapFactory.decodeStream(in, null, bounds);
                }
                int sample = 1;
                while (bounds.outWidth / sample > 1800 || bounds.outHeight / sample > 1800) sample *= 2;
                BitmapFactory.Options opts = new BitmapFactory.Options();
                opts.inSampleSize = sample;
                Bitmap bmp;
                try (InputStream in = getContentResolver().openInputStream(uri)) {
                    bmp = BitmapFactory.decodeStream(in, null, opts);
                }
                if (bmp == null) throw new IllegalStateException("Gambar tidak bisa dibaca");

                int max = 900;
                float scale = Math.min(1f, (float) max / Math.max(bmp.getWidth(), bmp.getHeight()));
                if (scale < 1f) {
                    bmp = Bitmap.createScaledBitmap(bmp, Math.round(bmp.getWidth() * scale),
                            Math.round(bmp.getHeight() * scale), true);
                }
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                bmp.compress(Bitmap.CompressFormat.JPEG, 82, out);

                JSONObject body = new JSONObject();
                body.put("token", AppState.adminToken);
                body.put("image", Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP));
                final JSONObject res = ServerApi.request("upload.php", body);
                ServerApi.MAIN.post(() -> {
                    if (res.optBoolean("ok", false)) {
                        photoPath = res.optString("photo", "");
                        showPreview();
                        Toast.makeText(this, "Foto terunggah. Tekan Simpan untuk menyimpan laptop.",
                                Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(this, res.optString("message", "Unggah foto gagal"),
                                Toast.LENGTH_LONG).show();
                    }
                });
            } catch (final Exception e) {
                ServerApi.MAIN.post(() -> Toast.makeText(this,
                        "Unggah foto gagal: " + (e.getMessage() == null ? "periksa koneksi" : e.getMessage()),
                        Toast.LENGTH_LONG).show());
            }
        });
    }

    private void showPreview() {
        if (photoPath.isEmpty() || !ServerApi.isConfigured()) {
            ivPhoto.setVisibility(View.GONE);
            return;
        }
        ivPhoto.setVisibility(View.VISIBLE);
        ivPhoto.setBackgroundResource(R.drawable.bg_card);
        ivPhoto.setOutlineProvider(android.view.ViewOutlineProvider.BACKGROUND);
        ivPhoto.setClipToOutline(true);
        ImageLoader.load(ivPhoto, AppState.API_BASE.replaceAll("api/?$", "") + photoPath);
        ((android.widget.TextView) findViewById(R.id.btn_photo)).setText("Ganti foto laptop");
    }
}
