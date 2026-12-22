<?php
// POST /api/admin/update_product.php?id=1   (khusus admin)
// Body form-data: category_id, product_name, description, price, stock,
//                 is_available (1/0), image (file, opsional - kalau dikirim, gambar diganti)
//
// Catatan: endpoint ini memakai POST, bukan PUT, karena PHP tidak bisa
// membaca file upload (multipart/form-data) pada request PUT.
require_once '../../helpers/bootstrap.php';
requireMethod('POST');

requireAdmin();
$id    = getIdParam();
$input = $_POST;
requireFields($input, ['category_id', 'product_name', 'price', 'stock']);

if (!is_numeric($input['price']) || $input['price'] <= 0) {
    sendResponse(false, "Harga harus angka lebih dari 0", null, 422);
}
if (!ctype_digit((string)$input['stock'])) {
    sendResponse(false, "Stok harus angka bulat 0 atau lebih", null, 422);
}

$db = getDb();
$stmt = $db->prepare("SELECT * FROM products WHERE id = ?");
$stmt->execute([$id]);
$old = $stmt->fetch();
if (!$old) {
    sendResponse(false, "Menu tidak ditemukan", null, 404);
}

$stmt = $db->prepare("SELECT id FROM categories WHERE id = ?");
$stmt->execute([(int)$input['category_id']]);
if (!$stmt->fetch()) {
    sendResponse(false, "Kategori tidak ditemukan", null, 404);
}

$newImage = uploadImage('image', 'products');
$image = $newImage ?? $old['image'];

$stmt = $db->prepare(
    "UPDATE products
     SET category_id = ?, product_name = ?, description = ?, price = ?, stock = ?,
         is_available = ?, image = ?
     WHERE id = ?"
);
$stmt->execute([
    (int)$input['category_id'],
    trim($input['product_name']),
    trim($input['description'] ?? ''),
    $input['price'],
    (int)$input['stock'],
    isset($input['is_available']) ? (int)(bool)$input['is_available'] : (int)$old['is_available'],
    $image,
    $id,
]);

if ($newImage) {
    deleteImage('products', $old['image']);
}

$stmt = $db->prepare(
    "SELECT p.*, c.category_name FROM products p JOIN categories c ON p.category_id = c.id WHERE p.id = ?"
);
$stmt->execute([$id]);

sendResponse(true, "Menu berhasil diperbarui", formatProduct($stmt->fetch()));
