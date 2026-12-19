# Katalog Laptop (Android, Java) - Layar 1 sampai 11

Aplikasi pencari laptop berdasarkan kebutuhan dan budget, sesuai mockup.

## Cara membuka di Android Studio
1. Ekstrak zip, hasilnya folder `KatalogLaptop`.
2. Android Studio: **File > Open** lalu pilih folder `KatalogLaptop`.
3. Tunggu Gradle Sync selesai (butuh internet untuk mengunduh Gradle 8.7 dan library).
4. Jalankan di emulator / HP (minSdk 24 = Android 7.0).

## Layar yang sudah ada
| No | Layar | File |
|----|-------|------|
| 1 | Masuk | `LoginActivity` + `activity_login.xml` |
| 2 | Cari | `NeedActivity` + `activity_need.xml` |
| 3 | Hasil | `ResultActivity`, `LaptopAdapter` + `activity_result.xml` |
| 4 | Detail | `DetailActivity` + `activity_detail.xml` |
| 5 | Bandingkan | `CompareActivity` + `activity_compare.xml` |
| 6 | Favorit & Permintaan (pembeli) | `FavoriteActivity` + `activity_favorite.xml` |
| 7 | Admin: Ringkasan toko | `AdminDashboardActivity` + `activity_admin_dashboard.xml` |
| 8 | Admin: Kelola laptop | `AdminLaptopsActivity` + `activity_admin_laptops.xml` |
| 9 | Admin: Tambah / ubah laptop | `AdminFormActivity` + `activity_admin_form.xml` |
| 10 | Admin: Permintaan pembeli | `AdminRequestsActivity` + `activity_admin_requests.xml` |
| 11 | Admin: Stok & notifikasi | `AdminStockActivity` + `activity_admin_stock.xml` |

## Server PHP native + MySQL (database di server)
Aplikasi mengambil dan menyimpan data lewat API PHP ke database MySQL. Kodenya ada di
`server/katalog_laptop/`.

### Menjalankan di laptop dengan XAMPP
1. Pasang XAMPP, lalu **Start** modul **Apache** dan **MySQL** di XAMPP Control Panel.
2. Salin folder `server/katalog_laptop` ke `C:\xampp\htdocs\` sehingga alamatnya
   `C:\xampp\htdocs\katalog_laptop`.
3. Buka `http://localhost/phpmyadmin`, pilih tab **Import**, pilih file
   `server/katalog_laptop/database.sql`, lalu klik **Import**. Database `katalog_laptop`
   berisi 5 tabel dan 64 laptop contoh.
4. Cek di browser: `http://localhost/katalog_laptop/` harus menampilkan
   "Server aktif. Database terhubung, 64 laptop tersimpan."
5. Jalankan aplikasi di **emulator** Android Studio. Alamat bawaan `AppState.API_BASE` sudah
   `http://10.0.2.2/katalog_laptop/api/` (10.0.2.2 = laptop yang menjalankan emulator).

### Memakai HP asli
- HP dan laptop harus satu WiFi. Cari IP laptop (`ipconfig` di Command Prompt, baris IPv4,
  misalnya 192.168.1.5), lalu ubah `AppState.API_BASE` menjadi
  `http://192.168.1.5/katalog_laptop/api/`.
- Jika tidak tersambung, izinkan Apache lewat Windows Firewall (Private network).

### Hosting online
Unggah folder `katalog_laptop` ke hosting PHP/MySQL, impor `database.sql`, sesuaikan
`api/config.php` (nama database, user, sandi), lalu isi `AppState.API_BASE` dengan
`https://domainmu.com/katalog_laptop/api/`.

### Akun contoh
| Peran | Email | Sandi |
|-------|-------|-------|
| Admin | admin@toko.com | admin123 |
| Pembeli | pembeli@email.com | pembeli123 |
Pembeli baru bisa mendaftar lewat tautan "Daftar dulu" di layar Masuk.

### Tabel database
`users`, `laptop` (termasuk kolom `foto`), `permintaan`, `peminat_stok`, `pengaturan`.
Bila database sudah terlanjur diimpor dari versi lama, jalankan `tambah_kolom_foto.sql` sekali di phpMyAdmin (tab SQL).

### Daftar API (folder `api/`)
| File | Fungsi |
|------|--------|
| `laptops.php` | GET daftar laptop |
| `data.php` | GET permintaan, peminat stok, jumlah dilihat, batas stok menipis |
| `login.php`, `register.php` | masuk dan daftar (sandi disimpan sebagai hash) |
| `laptop_save.php`, `laptop_delete.php` | tambah/ubah/hapus laptop (khusus admin, pakai token) |
| `request_add.php` | pembeli mengirim permintaan |
| `request_status.php` | admin mengubah status permintaan (khusus admin) |
| `waiting.php` | pembeli minta dikabari saat stok datang; admin mengabari (notify) |
| `upload.php` | admin mengunggah foto laptop ke folder `uploads/` (khusus admin) |
| `view.php` | menambah hitungan "dilihat" |
| `threshold.php` | admin mengatur batas stok menipis (khusus admin) |

### Bila server mati
Aplikasi menampilkan pesan "Server tidak terhubung" dan memakai data bawaan di
`app/src/main/assets/laptops.json` (mode offline; perubahan admin hanya tersimpan di HP).
Untuk mematikan server sepenuhnya, kosongkan `AppState.API_BASE` ("").

### Cadangan: JSON dari GitHub
Bila `API_BASE` dikosongkan, data dibaca dari `AppState.API_URL` (alamat https file JSON,
misalnya GitHub raw), atau dari file bawaan di assets bila `API_URL` juga kosong.

## Yang perlu kamu ubah
- `AppState.API_URL`    : kosong = pakai assets/laptops.json; isi https untuk JSON online
- `AppState.STORE_NAME` : sudah "Katalog Laptop"
- `AppState.WA_NUMBER`  : sudah 6283875980681

## Mode admin
- Masuk dengan akun admin (tabel di atas). Server memberi token admin, dan perubahan laptop,
  status permintaan, serta pengaturan stok hanya diterima server bila token itu valid.
- Semua perubahan admin tersimpan di database MySQL, jadi terlihat juga di HP pembeli.
- Mode offline (server mati): akun demo `admin@toko.com` / `admin123` tetap bisa masuk, dan
  perubahan hanya tersimpan di HP itu (SharedPreferences lewat `AdminStore`).
- "Kabari pembeli" / "Kabari peminat" saat ini menandai status dan menghapus daftar peminat.
  Notifikasi sungguhan ke HP pembeli butuh Firebase Cloud Messaging.
- Di layar Stok, perubahan stok disimpan dengan tombol "Simpan perubahan stok".
- Foto laptop: di form tambah/ubah, tekan "Unggah foto laptop", pilih gambar dari galeri. Foto dikecilkan (maks. 900 px), dikirim ke server dan tersimpan di folder `uploads/`. Tampil di katalog, detail, favorit, dan daftar admin. Laptop tanpa foto memakai ikon berwarna. Unggah foto butuh server aktif.

## Catatan
- Login pembeli masih mode demo: hanya memeriksa format email dan sandi minimal 6 karakter.
- Maksimal 2 laptop bisa dibandingkan.
- Server PHP sudah diuji lewat HTTP, tetapi kode Android belum dikompilasi di lingkungan pembuatnya; jika Gradle Sync/Build menampilkan error, kirim pesan errornya.
- Keamanan sengaja disederhanakan untuk tugas kuliah (tanpa HTTPS di XAMPP, token admin sederhana).
