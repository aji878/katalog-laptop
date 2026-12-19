<?php
// POST {buyer, text} -> pembeli mengirim permintaan ke toko
require __DIR__ . '/helpers.php';
only_post();
$in = input();

$buyer = trim((string)($in['buyer'] ?? ''));
$text  = trim((string)($in['text'] ?? ''));
if ($buyer === '' || strlen($text) < 3) out(['ok' => false, 'message' => 'Data kurang'], 400);

db()->prepare('INSERT INTO permintaan (nama_pembeli, isi, status, dibuat_pada) VALUES (?, ?, 0, ?)')
    ->execute([mb_substr($buyer, 0, 60), mb_substr($text, 0, 255), (int)(microtime(true) * 1000)]);
out(['ok' => true]);
