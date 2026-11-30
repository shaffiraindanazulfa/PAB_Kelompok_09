<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type, Access-Control-Allow-Headers, Authorization, X-Requested-With");

require_once '../../config/database.php';
require_once '../../helpers/auth_middleware.php';
require_once '../../helpers/response.php';

$user = authenticate();
$database = new Database();
$db = $database->getConnection();

$query = "UPDATE users SET api_token = NULL WHERE id = :id";
$stmt = $db->prepare($query);
$stmt->bindParam(":id", $user['id']);

if ($stmt->execute()) {
    sendResponse(true, "Logout berhasil", null, 200);
} else {
    sendResponse(false, "Gagal logout", null, 500);
}
?>