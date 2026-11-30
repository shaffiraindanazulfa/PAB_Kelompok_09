<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: PUT, POST");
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

if (!empty($data->cart_item_id) && isset($data->quantity)) {
    $cartItemId = $data->cart_item_id;
    $quantity = $data->quantity;

    if ($quantity <= 0) {
        $query = "DELETE FROM cart_items WHERE id = :id";
        $stmt = $db->prepare($query);
        $stmt->bindParam(":id", $cartItemId);
    } else {
        $query = "UPDATE cart_items SET quantity = :quantity WHERE id = :id";
        $stmt = $db->prepare($query);
        $stmt->bindParam(":quantity", $quantity);
        $stmt->bindParam(":id", $cartItemId);
    }

    if ($stmt->execute()) {
        sendResponse(true, "Keranjang berhasil diperbarui", null, 200);
    } else {
        sendResponse(false, "Gagal memperbarui keranjang", null, 500);
    }
} else {
    sendResponse(false, "Parameter tidak lengkap", null, 400);
}
?>
