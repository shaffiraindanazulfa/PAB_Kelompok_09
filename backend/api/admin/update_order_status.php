<?php
// PUT /api/admin/update_order_status.php?id=1   (khusus admin)
// Body JSON: order_status
// Perubahan yang diizinkan:
//   diproses -> siap        (pesanan siap diambil / diantar)
//   siap     -> selesai
//   menunggu_pembayaran / menunggu_verifikasi / diproses -> dibatalkan (stok dikembalikan)
// (menunggu_verifikasi -> diproses hanya lewat verify_payment.php)
require_once '../../helpers/bootstrap.php';
requireMethod('PUT');

requireAdmin();
$orderId = getIdParam();
$input   = getInput();
requireFields($input, ['order_status']);
$newStatus = $input['order_status'];

$allowed = [
    'menunggu_pembayaran' => ['dibatalkan'],
    'menunggu_verifikasi' => ['dibatalkan'],
    'diproses'            => ['siap', 'dibatalkan'],
    'siap'                => ['selesai'],
    'selesai'             => [],
    'dibatalkan'          => [],
];

$db = getDb();
$stmt = $db->prepare("SELECT order_status FROM orders WHERE id = ?");
$stmt->execute([$orderId]);
$order = $stmt->fetch();

if (!$order) {
    sendResponse(false, "Pesanan tidak ditemukan", null, 404);
}
$current = $order['order_status'];
if (!in_array($newStatus, $allowed[$current] ?? [])) {
    sendResponse(false, "Status '$current' tidak bisa diubah menjadi '$newStatus'", null, 409);
}

$db->beginTransaction();
$db->prepare("UPDATE orders SET order_status = ? WHERE id = ?")->execute([$newStatus, $orderId]);
if ($newStatus === 'dibatalkan') {
    restoreStock($orderId);
}
$db->commit();

sendResponse(true, "Status pesanan diperbarui", getOrderDetail($orderId));
