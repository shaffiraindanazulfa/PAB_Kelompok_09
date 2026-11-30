<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: GET");
header("Access-Control-Allow-Headers: Content-Type, Access-Control-Allow-Headers, Authorization, X-Requested-With");

require_once '../../helpers/auth_middleware.php';
require_once '../../helpers/response.php';

$user = authenticate();

// Remove sensitive data
unset($user['password']);
unset($user['api_token']);

sendResponse(true, "Berhasil mengambil profil", $user, 200);
?>