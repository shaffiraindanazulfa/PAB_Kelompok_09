<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: DELETE, POST");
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

$cartItemId = isset($data->cart_item_id) ? $data->cart_item_id : (isset($_GET['cart_item_id']) ? $_GET['cart_item_id'] : null);

if (!empty($cartItemId)) {
    $query = "DELETE FROM cart_items WHERE id = :id";
    $stmt = $db->prepare($query);
    $stmt->bindParam(":id", $cartItemId);

    if ($stmt->execute()) {
        sendResponse(true, "Item berhasil dihapus dari keranjang", null, 200);
    } else {
        sendResponse(false, "Gagal menghapus item", null, 500);
    }
} else {
    sendResponse(false, "ID item keranjang tidak ditemukan", null, 400);
}
?>
