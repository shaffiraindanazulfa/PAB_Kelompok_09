<?php
// PUT /api/auth/update_profile.php   (butuh token)
// Body JSON: name, phone, address
require_once '../../helpers/bootstrap.php';
requireMethod('PUT');

$user  = authenticate();
$input = getInput();
requireFields($input, ['name', 'phone']);

$phone = trim($input['phone']);
if (!preg_match('/^[0-9]{10,14}$/', $phone)) {
    sendResponse(false, "Nomor HP harus 10-14 digit angka", null, 422);
}

$db = getDb();
$stmt = $db->prepare("UPDATE users SET name = ?, phone = ?, address = ? WHERE id = ?");
$stmt->execute([trim($input['name']), $phone, trim($input['address'] ?? ''), $user['id']]);

$stmt = $db->prepare("SELECT * FROM users WHERE id = ?");
$stmt->execute([$user['id']]);

sendResponse(true, "Profil berhasil diperbarui", formatUser($stmt->fetch()));
