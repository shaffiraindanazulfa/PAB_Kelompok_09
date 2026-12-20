<?php
// DELETE /api/admin/delete_product.php?id=1   (khusus admin)
// Riwayat pesanan tetap aman karena order_items menyimpan salinan nama & harga.
require_once '../../helpers/bootstrap.php';
requireMethod('DELETE');

requireAdmin();
$id = getIdParam();

$db = getDb();
$stmt = $db->prepare("SELECT image FROM products WHERE id = ?");
$stmt->execute([$id]);
$product = $stmt->fetch();
if (!$product) {
    sendResponse(false, "Menu tidak ditemukan", null, 404);
}

$db->prepare("DELETE FROM products WHERE id = ?")->execute([$id]);
deleteImage('products', $product['image']);

sendResponse(true, "Menu berhasil dihapus");
