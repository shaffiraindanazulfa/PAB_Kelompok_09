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

$data = json_decode(file_get_contents("php://input"));
if (!$data) {
    $data = (object) $_POST;
}

if (!empty($data->product_id) && !empty($data->quantity)) {
    $productId = $data->product_id;
    $quantity = $data->quantity;
    $notes = isset($data->notes) ? trim($data->notes) : '';

    $cartQuery = "SELECT id FROM carts WHERE user_id = :user_id LIMIT 1";
    $cartStmt = $db->prepare($cartQuery);
    $cartStmt->bindParam(":user_id", $user['id']);
    $cartStmt->execute();
    $cartRow = $cartStmt->fetch(PDO::FETCH_ASSOC);
    $cartId = $cartRow['id'];

    $checkQuery = "SELECT id, quantity FROM cart_items WHERE cart_id = :cart_id AND product_id = :product_id LIMIT 1";
    $checkStmt = $db->prepare($checkQuery);
    $checkStmt->bindParam(":cart_id", $cartId);
    $checkStmt->bindParam(":product_id", $productId);
    $checkStmt->execute();

    if ($checkStmt->rowCount() > 0) {
        $existing = $checkStmt->fetch(PDO::FETCH_ASSOC);
        $newQty = $existing['quantity'] + $quantity;

        $updateQuery = "UPDATE cart_items SET quantity = :quantity, notes = :notes WHERE id = :id";
        $updateStmt = $db->prepare($updateQuery);
        $updateStmt->bindParam(":quantity", $newQty);
        $updateStmt->bindParam(":notes", $notes);
        $updateStmt->bindParam(":id", $existing['id']);
        $updateStmt->execute();
    } else {
        $insertQuery = "INSERT INTO cart_items (cart_id, product_id, quantity, notes) VALUES (:cart_id, :product_id, :quantity, :notes)";
        $insertStmt = $db->prepare($insertQuery);
        $insertStmt->bindParam(":cart_id", $cartId);
        $insertStmt->bindParam(":product_id", $productId);
        $insertStmt->bindParam(":quantity", $quantity);
        $insertStmt->bindParam(":notes", $notes);
        $insertStmt->execute();
    }

    sendResponse(true, "Produk berhasil ditambahkan ke keranjang", null, 200);
} else {
    sendResponse(false, "Data produk atau jumlah tidak valid", null, 400);
}
?>
