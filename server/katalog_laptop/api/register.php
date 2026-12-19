<?php
// POST {name, email, password} -> akun pembeli baru
require __DIR__ . '/helpers.php';
only_post();
$in = input();

$name  = trim((string)($in['name'] ?? ''));
$email = strtolower(trim((string)($in['email'] ?? '')));
$pass  = (string)($in['password'] ?? '');

if ($name === '' || !filter_var($email, FILTER_VALIDATE_EMAIL) || strlen($pass) < 6) {
    out(['ok' => false, 'message' => 'Isi nama, email yang valid, dan sandi minimal 6 karakter'], 400);
}
$st = db()->prepare('SELECT id FROM users WHERE email = ?');
$st->execute([$email]);
if ($st->fetch()) out(['ok' => false, 'message' => 'Email sudah terdaftar'], 409);

db()->prepare("INSERT INTO users (nama, email, password_hash, role) VALUES (?, ?, ?, 'pembeli')")
    ->execute([$name, $email, password_hash($pass, PASSWORD_DEFAULT)]);
out(['ok' => true]);
