<?php
// GET /api/products/categories.php   (butuh token)
// product_count = jumlah menu di kategori tersebut
require_once '../../helpers/bootstrap.php';
requireMethod('GET');

authenticate();

$stmt = getDb()->query(
    "SELECT c.*, COUNT(p.id) AS product_count
     FROM categories c LEFT JOIN products p ON p.category_id = c.id
     GROUP BY c.id
     ORDER BY c.id"
);

sendResponse(true, "Berhasil mengambil data kategori", array_map('formatCategory', $stmt->fetchAll()));
