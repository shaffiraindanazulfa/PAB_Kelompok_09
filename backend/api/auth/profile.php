<?php
// GET /api/auth/profile.php   (butuh token)
require_once '../../helpers/bootstrap.php';
requireMethod('GET');

$user = authenticate();
sendResponse(true, "Berhasil mengambil profil", formatUser($user));
