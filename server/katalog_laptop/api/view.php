<?php
// POST {id} -> tambah hitungan "dilihat" saat pembeli membuka detail laptop
require __DIR__ . '/helpers.php';
only_post();
$in = input();
db()->prepare('UPDATE laptop SET dilihat = dilihat + 1 WHERE id = ?')->execute([(int)($in['id'] ?? 0)]);
out(['ok' => true]);
