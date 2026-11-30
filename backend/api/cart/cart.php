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

// Get cart ID for user
$cartQuery = "SELECT id FROM carts WHERE user_id = :user_id LIMIT 1";
$cartStmt = $db->prepare($cartQuery);
$cartStmt->bindParam(":user_id", $user['id']);
$cartStmt->execute();

if ($cartStmt->rowCount() == 0) {
    $createCart = "INSERT INTO carts (user_id) VALUES (:user_id)";
    $createStmt = $db->prepare($createCart);
    $createStmt->bindParam(":user_id", $user['id']);
    $createStmt->execute();
    $cartId = $db->lastInsertId();
} else {
    $cartRow = $cartStmt->fetch(PDO::FETCH_ASSOC);
    $cartId = $cartRow['id'];
}

// Get cart items with product details
$itemQuery = "SELECT ci.id as cart_item_id, ci.quantity, ci.notes, p.id as product_id, p.product_name, p.price, p.image, p.stock
              FROM cart_items ci
              JOIN products p ON ci.product_id = p.id
              WHERE ci.cart_id = :cart_id";
$itemStmt = $db->prepare($itemQuery);
$itemStmt->bindParam(":cart_id", $cartId);
$itemStmt->execute();

$items = [];
$totalPrice = 0;
while ($row = $itemStmt->fetch(PDO::FETCH_ASSOC)) {
    $row['subtotal'] = $row['price'] * $row['quantity'];
    $totalPrice += $row['subtotal'];
    $items[] = $row;
}

sendResponse(true, "Berhasil mengambil data keranjang", [
    "cart_id" => $cartId,
    "items" => $items,
    "total_price" => $totalPrice
], 200);
?>