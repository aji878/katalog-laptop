<?php
// POST {action: add|remove|notify, laptopId, buyer, token}
//  add    : pembeli minta dikabari saat stok datang
//  remove : pembeli membatalkan
//  notify : admin mengabari semua peminat laptop itu (butuh token admin)
require __DIR__ . '/helpers.php';
only_post();
$in  = input();
$pdo = db();

$action   = (string)($in['action'] ?? '');
$laptopId = (int)($in['laptopId'] ?? 0);
$buyer    = trim((string)($in['buyer'] ?? ''));

if ($action === 'add') {
    $st = $pdo->prepare('SELECT id FROM peminat_stok WHERE laptop_id = ? AND nama_pembeli = ?');
    $st->execute([$laptopId, $buyer]);
    if (!$st->fetch()) {
        $pdo->prepare('INSERT INTO peminat_stok (laptop_id, nama_pembeli) VALUES (?, ?)')
            ->execute([$laptopId, $buyer]);
    }
    out(['ok' => true]);
}
if ($action === 'remove') {
    $pdo->prepare('DELETE FROM peminat_stok WHERE laptop_id = ? AND nama_pembeli = ?')
        ->execute([$laptopId, $buyer]);
    out(['ok' => true]);
}
if ($action === 'notify') {
    require_admin($in);
    $pdo->prepare('DELETE FROM peminat_stok WHERE laptop_id = ?')->execute([$laptopId]);
    out(['ok' => true]);
}
out(['ok' => false, 'message' => 'Aksi tidak dikenal'], 400);
