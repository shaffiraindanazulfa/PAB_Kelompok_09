<?php
// PUT /api/admin/verify_payment.php?order_id=1   (khusus admin)
// Body JSON:
//   action     : "terima" atau "tolak"
//   admin_note : wajib kalau ditolak (alasan, misal "nominal kurang")
// terima -> pembayaran diterima, pesanan diproses
// tolak  -> pembayaran ditolak, pesanan kembali menunggu_pembayaran (customer upload ulang)
require_once '../../helpers/bootstrap.php';
requireMethod('PUT');

$admin   = requireAdmin();
$orderId = getIdParam('order_id');
$input   = getInput();
requireFields($input, ['action']);

$action = $input['action'];
$note   = trim($input['admin_note'] ?? '');

if (!in_array($action, ['terima', 'tolak'])) {
    sendResponse(false, "action harus 'terima' atau 'tolak'", null, 422);
}
if ($action === 'tolak' && $note === '') {
    sendResponse(false, "Alasan penolakan wajib diisi", null, 422);
}

$db = getDb();
$stmt = $db->prepare(
    "SELECT o.order_status, pay.payment_status
     FROM orders o JOIN payments pay ON pay.order_id = o.id
     WHERE o.id = ?"
);
$stmt->execute([$orderId]);
$row = $stmt->fetch();

if (!$row) {
    sendResponse(false, "Pembayaran untuk pesanan ini tidak ditemukan", null, 404);
}
if ($row['order_status'] !== 'menunggu_verifikasi' || $row['payment_status'] !== 'menunggu') {
    sendResponse(false, "Pembayaran ini sudah diverifikasi sebelumnya", null, 409);
}

$paymentStatus = $action === 'terima' ? 'diterima' : 'ditolak';
$orderStatus   = $action === 'terima' ? 'diproses' : 'menunggu_pembayaran';

$db->beginTransaction();
$stmt = $db->prepare(
    "UPDATE payments SET payment_status = ?, admin_note = ?, verified_by = ?, verified_at = NOW()
     WHERE order_id = ?"
);
$stmt->execute([$paymentStatus, $note ?: null, $admin['id'], $orderId]);
$db->prepare("UPDATE orders SET order_status = ? WHERE id = ?")->execute([$orderStatus, $orderId]);
$db->commit();

$message = $action === 'terima' ? "Pembayaran diterima, pesanan diproses" : "Pembayaran ditolak";
sendResponse(true, $message, getOrderDetail($orderId));
