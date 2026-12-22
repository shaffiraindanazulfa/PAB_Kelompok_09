<?php
// GET /api/admin/orders.php   (khusus admin)
// Query opsional: status (contoh: menunggu_verifikasi), keyword (no. pesanan / nama customer)
require_once '../../helpers/bootstrap.php';
requireMethod('GET');

requireAdmin();

$sql = "SELECT o.*, u.name AS customer_name, u.phone AS customer_phone, pay.payment_status,
               (SELECT SUM(quantity) FROM order_items WHERE order_id = o.id) AS item_count
        FROM orders o
        JOIN users u ON o.user_id = u.id
        LEFT JOIN payments pay ON pay.order_id = o.id
        WHERE 1=1";
$params = [];

if (!empty($_GET['status'])) {
    $sql .= " AND o.order_status = ?";
    $params[] = $_GET['status'];
}
$keyword = trim($_GET['keyword'] ?? '');
if ($keyword !== '') {
    $sql .= " AND (o.order_number LIKE ? OR u.name LIKE ?)";
    $params[] = "%$keyword%";
    $params[] = "%$keyword%";
}
$sql .= " ORDER BY o.id DESC";

$stmt = getDb()->prepare($sql);
$stmt->execute($params);

sendResponse(true, "Berhasil mengambil daftar pesanan", array_map('formatOrder', $stmt->fetchAll()));
