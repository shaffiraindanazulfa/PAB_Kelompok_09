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

$orderId = isset($_GET['id']) ? $_GET['id'] : die();

// Get order
$orderQuery = "SELECT * FROM orders WHERE id = :id AND user_id = :user_id LIMIT 1";
$orderStmt = $db->prepare($orderQuery);
$orderStmt->bindParam(":id", $orderId);
$orderStmt->bindParam(":user_id", $user['id']);
$orderStmt->execute();

if ($orderStmt->rowCount() == 0) {
    sendResponse(false, "Pesanan tidak ditemukan", null, 404);
}

$order = $orderStmt->fetch(PDO::FETCH_ASSOC);

// Get order items
$itemQuery = "SELECT * FROM order_items WHERE order_id = :order_id";
$itemStmt = $db->prepare($itemQuery);
$itemStmt->bindParam(":order_id", $orderId);
$itemStmt->execute();

$items = $itemStmt->fetchAll(PDO::FETCH_ASSOC);
$order['items'] = $items;

sendResponse(true, "Berhasil mengambil detail pesanan", $order, 200);
?>