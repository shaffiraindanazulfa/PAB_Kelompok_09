<?php
// GET /api/orders/order_detail.php?id=1   (butuh token)
// Customer hanya bisa melihat pesanannya sendiri, admin bisa melihat semua.
require_once '../../helpers/bootstrap.php';
requireMethod('GET');

$user  = authenticate();
$order = getOrderDetail(getIdParam());

if (!$order || ($user['role'] === 'customer' && $order['user_id'] !== (int)$user['id'])) {
    sendResponse(false, "Pesanan tidak ditemukan", null, 404);
}
sendResponse(true, "Berhasil mengambil detail pesanan", $order);
