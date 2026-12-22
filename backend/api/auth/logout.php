<?php
// POST /api/auth/logout.php   (butuh token)
require_once '../../helpers/bootstrap.php';
requireMethod('POST');

$user = authenticate();

$stmt = getDb()->prepare("UPDATE users SET api_token = NULL, token_expires_at = NULL WHERE id = ?");
$stmt->execute([$user['id']]);

sendResponse(true, "Logout berhasil");
