<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: GET");
header("Access-Control-Allow-Headers: Content-Type, Access-Control-Allow-Headers, Authorization, X-Requested-With");

require_once '../../config/database.php';
require_once '../../helpers/auth_middleware.php';
require_once '../../helpers/response.php';

$user = authenticate();
$database = new Database();
$db = $database->getConnection();

$query = "SELECT * FROM orders WHERE user_id = :user_id ORDER BY id DESC";
$stmt = $db->prepare($query);
$stmt->bindParam(":user_id", $user['id']);
$stmt->execute();

$orders = [];
while ($row = $stmt->fetch(PDO::FETCH_ASSOC)) {
    $orders[] = $row;
}

sendResponse(true, "Berhasil mengambil riwayat pesanan", $orders, 200);
?>