<?php
// POST /api/auth/login.php
// Body JSON: email, password
// Mengembalikan data user + token. Token dipakai di header:
// Authorization: Bearer <token>
require_once '../../helpers/bootstrap.php';
requireMethod('POST');

$input = getInput();
requireFields($input, ['email', 'password']);

$db = getDb();
$stmt = $db->prepare("SELECT * FROM users WHERE email = ? LIMIT 1");
$stmt->execute([strtolower(trim($input['email']))]);
$user = $stmt->fetch();

// Pesan dibuat sama supaya orang lain tidak bisa menebak email yang terdaftar
if (!$user || !password_verify($input['password'], $user['password'])) {
    sendResponse(false, "Email atau password salah", null, 401);
}

$token = bin2hex(random_bytes(32));
$stmt = $db->prepare(
    "UPDATE users SET api_token = ?, token_expires_at = DATE_ADD(NOW(), INTERVAL ? DAY)
     WHERE id = ?"
);
$stmt->execute([$token, TOKEN_LIFETIME_DAYS, $user['id']]);

$data = formatUser($user);
$data["token"] = $token;

sendResponse(true, "Login berhasil", $data);
