<?php
// Fungsi bantu yang dipakai semua file API.

header('Content-Type: application/json; charset=utf-8');
header('Access-Control-Allow-Origin: *');
header('Access-Control-Allow-Headers: Content-Type');
if (($_SERVER['REQUEST_METHOD'] ?? '') === 'OPTIONS') { exit; }

// Semua error PHP yang tidak tertangkap dijawab sebagai JSON, bukan halaman HTML.
set_exception_handler(function (Throwable $e) {
    http_response_code(500);
    echo json_encode(['ok' => false, 'message' => 'Kesalahan di server', 'detail' => $e->getMessage()],
        JSON_UNESCAPED_UNICODE);
    exit;
});

function db(): PDO {
    static $pdo = null;
    if ($pdo === null) {
        $cfg = require __DIR__ . '/config.php';
        try {
            $pdo = new PDO($cfg['dsn'], $cfg['user'], $cfg['pass'], [
                PDO::ATTR_ERRMODE            => PDO::ERRMODE_EXCEPTION,
                PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
            ]);
        } catch (Throwable $e) {
            out(['ok' => false, 'message' => 'Database tidak bisa dihubungi',
                 'detail' => $e->getMessage()], 500);   // detail: alasan asli, untuk mencari penyebab
        }
    }
    return $pdo;
}

function out($data, int $status = 200): void {
    http_response_code($status);
    echo json_encode($data, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES);
    exit;
}

/** Baca isi request: JSON body (dari aplikasi) atau form biasa. */
function input(): array {
    $raw = file_get_contents('php://input');
    if ($raw !== false && $raw !== '') {
        $j = json_decode($raw, true);
        if (is_array($j)) return $j;
    }
    return $_POST;
}

function only_post(): void {
    if (($_SERVER['REQUEST_METHOD'] ?? '') !== 'POST') {
        out(['ok' => false, 'message' => 'Gunakan metode POST'], 405);
    }
}

/** Pastikan pemanggil adalah admin (token dikirim saat login admin). */
function require_admin(array $in): void {
    $token = (string)($in['token'] ?? '');
    if ($token === '') out(['ok' => false, 'message' => 'Hanya admin yang boleh'], 403);
    $st = db()->prepare("SELECT id FROM users WHERE token = ? AND role = 'admin'");
    $st->execute([$token]);
    if (!$st->fetch()) out(['ok' => false, 'message' => 'Token admin tidak valid'], 403);
}

/** Baris tabel laptop -> bentuk JSON yang dibaca aplikasi. */
function laptop_to_json(array $r): array {
    return [
        'id'           => (int)$r['id'],
        'name'         => $r['nama'],
        'brand'        => $r['merek'],
        'processor'    => $r['prosesor'],
        'ramGb'        => (int)$r['ram_gb'],
        'storageLabel' => $r['simpan_label'],
        'storageGb'    => (int)$r['simpan_gb'],
        'screenInch'   => (float)$r['layar_inci'],
        'batteryHours' => (int)$r['baterai_jam'],
        'weightKg'     => (float)$r['berat_kg'],
        'price'        => (int)$r['harga'],
        'stock'        => (int)$r['stok'],
        'goodScreen'   => (bool)$r['layar_bagus'],
        'thumbColor'   => $r['warna_thumb'],
        'photo'        => $r['foto'] ?? '',
        'needScores'   => [(int)$r['skor_kuliah'], (int)$r['skor_gaming'],
                           (int)$r['skor_desain'], (int)$r['skor_kantor']],
    ];
}
