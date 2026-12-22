<?php
// DELETE /api/admin/delete_category.php?id=1   (khusus admin)
// Kategori yang masih berisi menu tidak boleh dihapus.
require_once '../../helpers/bootstrap.php';
requireMethod('DELETE');

requireAdmin();
$id = getIdParam();

$db = getDb();
$stmt = $db->prepare("SELECT id FROM categories WHERE id = ?");
$stmt->execute([$id]);
if (!$stmt->fetch()) {
    sendResponse(false, "Kategori tidak ditemukan", null, 404);
}

$stmt = $db->prepare("SELECT COUNT(*) AS total FROM products WHERE category_id = ?");
$stmt->execute([$id]);
if ($stmt->fetch()['total'] > 0) {
    sendResponse(false, "Kategori masih berisi menu, pindahkan atau hapus menunya dulu", null, 409);
}

$db->prepare("DELETE FROM categories WHERE id = ?")->execute([$id]);
sendResponse(true, "Kategori berhasil dihapus");
