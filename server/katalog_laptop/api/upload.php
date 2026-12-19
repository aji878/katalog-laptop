<?php
// POST {token, image: <base64>} -> simpan foto laptop ke folder uploads/ (khusus admin)
require __DIR__ . '/helpers.php';
only_post();
$in = input();
require_admin($in);

$bin = base64_decode((string)($in['image'] ?? ''), true);
if ($bin === false || $bin === '') out(['ok' => false, 'message' => 'Gambar kosong'], 400);
if (strlen($bin) > 4 * 1024 * 1024) out(['ok' => false, 'message' => 'Gambar terlalu besar (maks. 4 MB)'], 413);

$info = @getimagesizefromstring($bin);
$ext  = ['image/jpeg' => 'jpg', 'image/png' => 'png', 'image/webp' => 'webp'][$info['mime'] ?? ''] ?? null;
if ($ext === null) out(['ok' => false, 'message' => 'Hanya JPG, PNG, atau WEBP'], 415);

$dir = __DIR__ . '/../uploads';
if (!is_dir($dir) && !mkdir($dir, 0755, true)) {
    out(['ok' => false, 'message' => 'Folder uploads tidak bisa dibuat'], 500);
}
$name = bin2hex(random_bytes(8));
if (file_put_contents("$dir/$name.$ext", $bin) === false) {
    out(['ok' => false, 'message' => 'Foto gagal disimpan di server'], 500);
}
out(['ok' => true, 'photo' => "uploads/$name.$ext"]);
