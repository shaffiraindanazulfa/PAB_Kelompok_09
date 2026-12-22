<?php
// PUT /api/orders/cancel_order.php?id=1   (khusus customer)
// Pesanan hanya bisa dibatalkan selama belum diproses warung. Stok dikembalikan.
require_once '../../helpers/bootstrap.php';
requireMethod('PUT');

$user    = requireCustomer();
$orderId = getIdParam();

$db = getDb();
$stmt = $db->prepare("SELECT order_status FROM orders WHERE id = ? AND user_id = ?");
$stmt->execute([$orderId, $user['id']]);
$order = $stmt->fetch();

if (!$order) {
    sendResponse(false, "Pesanan tidak ditemukan", null, 404);
}
if (!in_array($order['order_status'], ['menunggu_pembayaran', 'menunggu_verifikasi'])) {
    sendResponse(false, "Pesanan yang sudah diproses tidak bisa dibatalkan", null, 409);
}

$db->beginTransaction();
$db->prepare("UPDATE orders SET order_status = 'dibatalkan' WHERE id = ?")->execute([$orderId]);
restoreStock($orderId);
$db->commit();

sendResponse(true, "Pesanan dibatalkan", getOrderDetail($orderId));
