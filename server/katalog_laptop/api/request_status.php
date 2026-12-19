<?php
// POST {token, id, status} -> ubah status permintaan: 0 baru, 1 diproses, 2 selesai (khusus admin)
require __DIR__ . '/helpers.php';
only_post();
$in = input();
require_admin($in);

$status = (int)($in['status'] ?? 0);
if ($status < 0 || $status > 2) out(['ok' => false, 'message' => 'Status tidak valid'], 400);

db()->prepare('UPDATE permintaan SET status = ? WHERE id = ?')->execute([$status, (int)($in['id'] ?? 0)]);
out(['ok' => true]);
