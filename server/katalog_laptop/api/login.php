<?php
// POST {email, password} -> {ok, name, role, token}
require __DIR__ . '/helpers.php';
only_post();
$in = input();

$email = strtolower(trim((string)($in['email'] ?? '')));
$pass  = (string)($in['password'] ?? '');

$st = db()->prepare('SELECT * FROM users WHERE email = ?');
$st->execute([$email]);
$u = $st->fetch();

if (!$u || !password_verify($pass, $u['password_hash'])) {
    out(['ok' => false, 'message' => 'Email atau kata sandi salah'], 401);
}

$token = '';
if ($u['role'] === 'admin') {
    $token = bin2hex(random_bytes(16));
    db()->prepare('UPDATE users SET token = ? WHERE id = ?')->execute([$token, $u['id']]);
}
out(['ok' => true, 'name' => $u['nama'], 'role' => $u['role'], 'token' => $token]);
