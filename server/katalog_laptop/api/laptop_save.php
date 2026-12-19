<?php
// POST {token, laptop:{...}} -> tambah laptop baru atau ubah yang sudah ada (khusus admin)
require __DIR__ . '/helpers.php';
only_post();
$in = input();
require_admin($in);

$l = $in['laptop'] ?? null;
if (!is_array($l) || empty($l['id']) || trim((string)($l['name'] ?? '')) === '') {
    out(['ok' => false, 'message' => 'Data laptop tidak lengkap'], 400);
}
$s = $l['needScores'] ?? [50, 50, 50, 50];

$vals = [
    (string)$l['name'], (string)($l['brand'] ?? ''), (string)($l['processor'] ?? ''),
    (int)($l['ramGb'] ?? 0), (string)($l['storageLabel'] ?? ''), (int)($l['storageGb'] ?? 0),
    (float)($l['screenInch'] ?? 0), (int)($l['batteryHours'] ?? 0), (float)($l['weightKg'] ?? 0),
    (int)($l['price'] ?? 0), max(0, (int)($l['stock'] ?? 0)), !empty($l['goodScreen']) ? 1 : 0,
    (string)($l['thumbColor'] ?? '#E3D5BE'),
    (int)($s[0] ?? 50), (int)($s[1] ?? 50), (int)($s[2] ?? 50), (int)($s[3] ?? 50),
];
$id  = (int)$l['id'];
$pdo = db();

$st = $pdo->prepare('SELECT id FROM laptop WHERE id = ?');
$st->execute([$id]);

if ($st->fetch()) {
    $sql = 'UPDATE laptop SET nama=?, merek=?, prosesor=?, ram_gb=?, simpan_label=?, simpan_gb=?,
            layar_inci=?, baterai_jam=?, berat_kg=?, harga=?, stok=?, layar_bagus=?, warna_thumb=?,
            skor_kuliah=?, skor_gaming=?, skor_desain=?, skor_kantor=? WHERE id=?';
    $pdo->prepare($sql)->execute(array_merge($vals, [$id]));
} else {
    $sql = 'INSERT INTO laptop (nama, merek, prosesor, ram_gb, simpan_label, simpan_gb, layar_inci,
            baterai_jam, berat_kg, harga, stok, layar_bagus, warna_thumb,
            skor_kuliah, skor_gaming, skor_desain, skor_kantor, id)
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)';
    $pdo->prepare($sql)->execute(array_merge($vals, [$id]));
}
// Foto: hanya diubah bila aplikasi mengirim kolom "photo" (hasil upload.php)
if (array_key_exists('photo', $l)) {
    $photo = (string)$l['photo'];
    if ($photo === '' || preg_match('#^uploads/[A-Za-z0-9_]+\.(jpg|png|webp)$#', $photo)) {
        $pdo->prepare('UPDATE laptop SET foto = ? WHERE id = ?')->execute([$photo, $id]);
    }
}
out(['ok' => true, 'id' => $id]);
