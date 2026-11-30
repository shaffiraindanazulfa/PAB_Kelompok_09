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

if (!empty($data->delivery_address) && !empty($data->payment_method)) {
    $deliveryAddress = trim($data->delivery_address);
    $paymentMethod = trim($data->payment_method);
    $notes = isset($data->notes) ? trim($data->notes) : '';

    try {
        $db->beginTransaction();

        $cartQuery = "SELECT id FROM carts WHERE user_id = :user_id LIMIT 1";
        $cartStmt = $db->prepare($cartQuery);
        $cartStmt->bindParam(":user_id", $user['id']);
        $cartStmt->execute();

        if ($cartStmt->rowCount() == 0) {
            throw new Exception("Keranjang belanja kosong");
        }
        $cartRow = $cartStmt->fetch(PDO::FETCH_ASSOC);
        $cartId = $cartRow['id'];

        $itemQuery = "SELECT ci.product_id, ci.quantity, p.product_name, p.price
                      FROM cart_items ci
                      JOIN products p ON ci.product_id = p.id
                      WHERE ci.cart_id = :cart_id";
        $itemStmt = $db->prepare($itemQuery);
        $itemStmt->bindParam(":cart_id", $cartId);
        $itemStmt->execute();

        $items = $itemStmt->fetchAll(PDO::FETCH_ASSOC);
        if (empty($items)) {
            throw new Exception("Keranjang belanja kosong");
        }

        $totalPrice = 0;
        foreach ($items as $item) {
            $totalPrice += $item['price'] * $item['quantity'];
        }

        $orderNumber = "MAM-" . date('Ymd') . "-" . rand(1000, 9999);

        $orderQuery = "INSERT INTO orders (user_id, order_number, total_price, delivery_address, payment_method, order_status, notes)
                       VALUES (:user_id, :order_number, :total_price, :delivery_address, :payment_method, 'Menunggu Konfirmasi', :notes)";
        $orderStmt = $db->prepare($orderQuery);
        $orderStmt->bindParam(":user_id", $user['id']);
        $orderStmt->bindParam(":order_number", $orderNumber);
        $orderStmt->bindParam(":total_price", $totalPrice);
        $orderStmt->bindParam(":delivery_address", $deliveryAddress);
        $orderStmt->bindParam(":payment_method", $paymentMethod);
        $orderStmt->bindParam(":notes", $notes);
        $orderStmt->execute();

        $orderId = $db->lastInsertId();

        $orderItemQuery = "INSERT INTO order_items (order_id, product_id, product_name, price, quantity, subtotal)
                           VALUES (:order_id, :product_id, :product_name, :price, :quantity, :subtotal)";
        $orderItemStmt = $db->prepare($orderItemQuery);

        foreach ($items as $item) {
            $subtotal = $item['price'] * $item['quantity'];
            $orderItemStmt->execute([
                ':order_id' => $orderId,
                ':product_id' => $item['product_id'],
                ':product_name' => $item['product_name'],
                ':price' => $item['price'],
                ':quantity' => $item['quantity'],
                ':subtotal' => $subtotal
            ]);
        }

        $clearCart = "DELETE FROM cart_items WHERE cart_id = :cart_id";
        $clearStmt = $db->prepare($clearCart);
        $clearStmt->bindParam(":cart_id", $cartId);
        $clearStmt->execute();

        $db->commit();

        sendResponse(true, "Pesanan berhasil dibuat", [
            "order_id" => $orderId,
            "order_number" => $orderNumber,
            "total_price" => $totalPrice
        ], 201);

    } catch (Exception $e) {
        $db->rollBack();
        sendResponse(false, $e->getMessage(), null, 400);
    }
} else {
    sendResponse(false, "Alamat pengantaran dan metode pembayaran wajib diisi", null, 400);
}
?>
