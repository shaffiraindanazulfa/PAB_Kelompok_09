<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST, PUT");
header("Access-Control-Allow-Headers: Content-Type, Access-Control-Allow-Headers, Authorization, X-Requested-With");

require_once '../../config/database.php';
require_once '../../helpers/auth_middleware.php';
require_once '../../helpers/response.php';

$user = authenticate();

if (!isset($user['role']) || $user['role'] !== 'admin' ) {
    sendResponse(false, "Akses ditolak: Hanya admin yang dapat mengubah status pesanan", null, 403);
}

$database = new Database();
$db = $database->getConnection();

$data = json_decode(file_get_contents("php://input"));
if (!$data) {
    $data = (object) $_POST;
}

if (!empty($data->order_id) && !empty($data->order_status)) {
    $orderId = $data->order_id;
    $orderStatus = trim($data->order_status);

    $query = "UPDATE orders SET order_status = :order_status WHERE id = :id";
    $stmt = $db->prepare($query);
    $stmt->bindParam(":order_status", $orderStatus);
    $stmt->bindParam(":id", $orderId);

    if ($stmt->execute()) {
        sendResponse(true, "Status pesanan berhasil diperbarui", null, 200);
    } else {
        sendResponse(false, "Gagal memperbarui status pesanan", null, 500);
    }
} else {
    sendResponse(false, "Parameter order_id dan order_status wajib diisi", null, 400);
}
?>
