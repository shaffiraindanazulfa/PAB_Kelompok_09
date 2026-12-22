<?php
// POST /api/admin/add_product.php   (khusus admin)
// Body form-data: category_id, product_name, description, price, stock,
//                 is_available (1/0, opsional), image (file, opsional)
require_once '../../helpers/bootstrap.php';
requireMethod('POST');

requireAdmin();
$input = $_POST;
requireFields($input, ['category_id', 'product_name', 'price', 'stock']);

if (!is_numeric($input['price']) || $input['price'] <= 0) {
    sendResponse(false, "Harga harus angka lebih dari 0", null, 422);
}
if (!ctype_digit((string)$input['stock'])) {
    sendResponse(false, "Stok harus angka bulat 0 atau lebih", null, 422);
}

$db = getDb();
$stmt = $db->prepare("SELECT id FROM categories WHERE id = ?");
$stmt->execute([(int)$input['category_id']]);
if (!$stmt->fetch()) {
    sendResponse(false, "Kategori tidak ditemukan", null, 404);
}

$image = uploadImage('image', 'products');

$stmt = $db->prepare(
    "INSERT INTO products (category_id, product_name, description, price, stock, is_available, image)
     VALUES (?, ?, ?, ?, ?, ?, ?)"
);
$stmt->execute([
    (int)$input['category_id'],
    trim($input['product_name']),
    trim($input['description'] ?? ''),
    $input['price'],
    (int)$input['stock'],
    isset($input['is_available']) ? (int)(bool)$input['is_available'] : 1,
    $image,
]);
$id = (int)$db->lastInsertId();

$stmt = $db->prepare(
    "SELECT p.*, c.category_name FROM products p JOIN categories c ON p.category_id = c.id WHERE p.id = ?"
);
$stmt->execute([$id]);

sendResponse(true, "Menu berhasil ditambahkan", formatProduct($stmt->fetch()), 201);
