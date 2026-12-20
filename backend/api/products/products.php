<?php
// GET /api/products/products.php   (butuh token)
// Query opsional: keyword (cari nama/deskripsi), category_id
// Customer hanya melihat menu yang tersedia; admin melihat semua menu.
require_once '../../helpers/bootstrap.php';
requireMethod('GET');

$user = authenticate();

$sql = "SELECT p.*, c.category_name
        FROM products p JOIN categories c ON p.category_id = c.id
        WHERE 1=1";
$params = [];

if ($user['role'] === 'customer') {
    $sql .= " AND p.is_available = 1";
}

$keyword = trim($_GET['keyword'] ?? '');
if ($keyword !== '') {
    $sql .= " AND (p.product_name LIKE ? OR p.description LIKE ?)";
    $params[] = "%$keyword%";
    $params[] = "%$keyword%";
}

$categoryId = $_GET['category_id'] ?? '';
if ($categoryId !== '' && ctype_digit((string)$categoryId)) {
    $sql .= " AND p.category_id = ?";
    $params[] = (int)$categoryId;
}

$sql .= " ORDER BY p.category_id, p.id";

$stmt = getDb()->prepare($sql);
$stmt->execute($params);

sendResponse(true, "Berhasil mengambil data menu", array_map('formatProduct', $stmt->fetchAll()));
