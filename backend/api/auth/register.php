<?php
// POST /api/auth/register.php
// Body JSON: name, email, phone, password, address (opsional)
// Registrasi selalu membuat akun customer.
require_once '../../helpers/bootstrap.php';
requireMethod('POST');

$input = getInput();
requireFields($input, ['name', 'email', 'phone', 'password']);

$name     = trim($input['name']);
$email    = strtolower(trim($input['email']));
$phone    = trim($input['phone']);
$password = $input['password'];
$address  = trim($input['address'] ?? '');

if (!filter_var($email, FILTER_VALIDATE_EMAIL)) {
    sendResponse(false, "Format email tidak valid", null, 422);
}
if (!preg_match('/^[0-9]{10,14}$/', $phone)) {
    sendResponse(false, "Nomor HP harus 10-14 digit angka", null, 422);
}
if (strlen($password) < 6) {
    sendResponse(false, "Password minimal 6 karakter", null, 422);
}

$db = getDb();

$stmt = $db->prepare("SELECT id FROM users WHERE email = ?");
$stmt->execute([$email]);
if ($stmt->fetch()) {
    sendResponse(false, "Email sudah terdaftar", null, 409);
}

$db->beginTransaction();
$stmt = $db->prepare(
    "INSERT INTO users (name, email, phone, password, address, role)
     VALUES (?, ?, ?, ?, ?, 'customer')"
);
$stmt->execute([$name, $email, $phone, password_hash($password, PASSWORD_BCRYPT), $address]);
$userId = (int)$db->lastInsertId();

$db->prepare("INSERT INTO carts (user_id) VALUES (?)")->execute([$userId]);
$db->commit();

sendResponse(true, "Registrasi berhasil, silakan login", ["user_id" => $userId], 201);
