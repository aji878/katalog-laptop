<?php
// GET: daftar semua laptop (dibaca aplikasi saat dibuka).
require __DIR__ . '/helpers.php';

$rows = db()->query('SELECT * FROM laptop ORDER BY id')->fetchAll();
out(['laptops' => array_map('laptop_to_json', $rows)]);
