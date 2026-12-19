<?php
// POST {token, value} -> atur batas stok menipis (khusus admin)
require __DIR__ . '/helpers.php';
only_post();
$in = input();
require_admin($in);

$v   = max(1, min(20, (int)($in['value'] ?? 2)));
$pdo = db();
$st  = $pdo->prepare("SELECT kunci FROM pengaturan WHERE kunci = 'batas_stok_menipis'");
$st->execute();
if ($st->fetch()) {
    $pdo->prepare("UPDATE pengaturan SET nilai = ? WHERE kunci = 'batas_stok_menipis'")->execute([$v]);
} else {
    $pdo->prepare("INSERT INTO pengaturan (kunci, nilai) VALUES ('batas_stok_menipis', ?)")->execute([$v]);
}
out(['ok' => true]);
