<?php
// Halaman cek cepat: buka http://localhost/katalog_laptop/ di browser.
require __DIR__ . '/api/helpers.php';
header('Content-Type: text/html; charset=utf-8');
try {
    $n = (int)db()->query('SELECT COUNT(*) FROM laptop')->fetchColumn();
    $msg = "Server aktif. Database terhubung, $n laptop tersimpan.";
} catch (Throwable $e) {
    $msg = 'Database belum siap. Sudah impor database.sql?';
}
?>
<!doctype html>
<meta charset="utf-8"><title>Katalog Laptop - Server</title>
<body style="font-family:sans-serif;max-width:560px;margin:40px auto;line-height:1.6">
<h2>Katalog Laptop - Server</h2>
<p><?= htmlspecialchars($msg) ?></p>
<ul>
  <li><a href="api/laptops.php">api/laptops.php</a> daftar laptop</li>
  <li><a href="api/data.php">api/data.php</a> permintaan, peminat, dilihat</li>
</ul>
</body>
