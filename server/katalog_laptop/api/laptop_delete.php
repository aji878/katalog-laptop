<?php
// POST {token, id} -> hapus laptop (khusus admin)
require __DIR__ . '/helpers.php';
only_post();
$in = input();
require_admin($in);

$id  = (int)($in['id'] ?? 0);
$pdo = db();
$st = $pdo->prepare('SELECT foto FROM laptop WHERE id = ?');
$st->execute([$id]);
$foto = (string)$st->fetchColumn();
if ($foto !== '' && preg_match('#^uploads/[A-Za-z0-9_]+\.(jpg|png|webp)$#', $foto)) {
    @unlink(__DIR__ . '/../' . $foto);
}
$pdo->prepare('DELETE FROM peminat_stok WHERE laptop_id = ?')->execute([$id]);
$pdo->prepare('DELETE FROM laptop WHERE id = ?')->execute([$id]);
out(['ok' => true]);
