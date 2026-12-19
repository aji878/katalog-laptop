<?php
// GET: permintaan pembeli, peminat stok, jumlah dilihat, dan batas stok menipis.
require __DIR__ . '/helpers.php';

$pdo = db();

$requests = [];
foreach ($pdo->query('SELECT * FROM permintaan ORDER BY dibuat_pada DESC') as $r) {
    $requests[] = [
        'id'     => (int)$r['id'],
        'text'   => $r['isi'],
        'buyer'  => $r['nama_pembeli'],
        'time'   => (int)$r['dibuat_pada'],
        'status' => (int)$r['status'],
    ];
}

$waiting = [];
foreach ($pdo->query('SELECT laptop_id, nama_pembeli FROM peminat_stok') as $r) {
    $waiting[] = ['laptopId' => (int)$r['laptop_id'], 'buyer' => $r['nama_pembeli']];
}

$views = new stdClass();
foreach ($pdo->query('SELECT id, dilihat FROM laptop WHERE dilihat > 0') as $r) {
    $views->{(string)$r['id']} = (int)$r['dilihat'];
}

$st = $pdo->query("SELECT nilai FROM pengaturan WHERE kunci = 'batas_stok_menipis'");
$thr = $st->fetchColumn();

out([
    'requests'  => $requests,
    'waiting'   => $waiting,
    'views'     => $views,
    'threshold' => $thr === false ? 2 : (int)$thr,
]);
