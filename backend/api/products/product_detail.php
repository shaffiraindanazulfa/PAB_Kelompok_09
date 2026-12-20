<?php
// GET /api/products/product_detail.php?id=1   (butuh token)
require_once '../../helpers/bootstrap.php';
requireMethod('GET');

authenticate();
$id = getIdParam();

$stmt = getDb()->prepare(
    "SELECT p.*, c.category_name
     FROM products p JOIN categories c ON p.category_id = c.id
     WHERE p.id = ?"
);
$stmt->execute([$id]);
$product = $stmt->fetch();

if (!$product) {
    sendResponse(false, "Menu tidak ditemukan", null, 404);
}
sendResponse(true, "Berhasil mengambil detail menu", formatProduct($product));
