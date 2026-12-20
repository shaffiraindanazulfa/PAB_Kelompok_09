<?php
// POST /api/payments/upload_payment.php?order_id=1   (khusus customer)
// Body form-data: proof_image (foto/screenshot bukti transfer atau QRIS)
// Setelah upload, status pesanan menjadi menunggu_verifikasi.
// Kalau pembayaran sebelumnya ditolak admin, customer bisa upload ulang.
require_once '../../helpers/bootstrap.php';
requireMethod('POST');

$user    = requireCustomer();
$orderId = getIdParam('order_id');

$db = getDb();
$stmt = $db->prepare("SELECT * FROM orders WHERE id = ? AND user_id = ?");
$stmt->execute([$orderId, $user['id']]);
$order = $stmt->fetch();

if (!$order) {
    sendResponse(false, "Pesanan tidak ditemukan", null, 404);
}
if ($order['order_status'] !== 'menunggu_pembayaran') {
    sendResponse(false, "Pesanan ini tidak sedang menunggu pembayaran", null, 409);
}

$fileName = uploadImage('proof_image', 'payments', true);

$stmt = $db->prepare("SELECT proof_image FROM payments WHERE order_id = ?");
$stmt->execute([$orderId]);
$oldPayment = $stmt->fetch();

$db->beginTransaction();
if ($oldPayment) {
    $stmt = $db->prepare(
        "UPDATE payments
         SET proof_image = ?, amount = ?, payment_status = 'menunggu', admin_note = NULL,
             verified_by = NULL, verified_at = NULL, uploaded_at = NOW()
         WHERE order_id = ?"
    );
    $stmt->execute([$fileName, $order['total_price'], $orderId]);
} else {
    $stmt = $db->prepare("INSERT INTO payments (order_id, amount, proof_image) VALUES (?, ?, ?)");
    $stmt->execute([$orderId, $order['total_price'], $fileName]);
}
$db->prepare("UPDATE orders SET order_status = 'menunggu_verifikasi' WHERE id = ?")->execute([$orderId]);
$db->commit();

if ($oldPayment) {
    deleteImage('payments', $oldPayment['proof_image']);
}

sendResponse(true, "Bukti pembayaran terkirim, menunggu verifikasi admin", getOrderDetail($orderId), 201);
