<?php
// GET /api/orders/orders.php   (khusus customer)
// Riwayat pesanan milik customer yang login. Query opsional: status
require_once '../../helpers/bootstrap.php';
requireMethod('GET');

$user = requireCustomer();

$sql = "SELECT o.*, pay.payment_status,
               (SELECT SUM(quantity) FROM order_items WHERE order_id = o.id) AS item_count
        FROM orders o
        LEFT JOIN payments pay ON pay.order_id = o.id
        WHERE o.user_id = ?";
$params = [$user['id']];

if (!empty($_GET['status'])) {
    $sql .= " AND o.order_status = ?";
    $params[] = $_GET['status'];
}
$sql .= " ORDER BY o.id DESC";

$stmt = getDb()->prepare($sql);
$stmt->execute($params);

sendResponse(true, "Berhasil mengambil riwayat pesanan", array_map('formatOrder', $stmt->fetchAll()));
