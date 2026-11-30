<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: GET");
header("Access-Control-Allow-Headers: Content-Type, Access-Control-Allow-Headers, Authorization, X-Requested-With");

require_once '../../config/database.php';
require_once '../../helpers/auth_middleware.php';
require_once '../../helpers/response.php';

$user = authenticate();

if (!isset($user['role']) || $user['role'] !== 'admin') {
    sendResponse(false, "Akses ditolak: Hanya admin yang dapat melihat semua pesanan", null, 403);
}

$database = new Database();
$db = $database->getConnection();

$query = "SELECT o.*, u.name as customer_name, u.phone as customer_phone
          FROM orders o
          JOIN users u ON o.user_id = u.id
          ORDER BY o.id DESC";
$stmt = $db->prepare($query);
$stmt->execute();

$orders = [];
while ($row = $stmt->fetch(PDO::FETCH_ASSOC)) {
    $itemQuery = "SELECT * FROM order_items WHERE order_id = :order_id";
    $itemStmt = $db->prepare($itemQuery);
    $itemStmt->bindParam(":order_id", $row['id']);
    $itemStmt->execute();
    $row['items'] = $itemStmt->fetchAll(PDO::FETCH_ASSOC);

    $orders[] = $row;
}

sendResponse(true, "Berhasil mengambil semua pesanan untuk admin", $orders, 200);
?>
