<?php
// PUT /api/admin/update_category.php?id=1   (khusus admin)
// Body JSON: category_name, description (opsional)
require_once '../../helpers/bootstrap.php';
requireMethod('PUT');

requireAdmin();
$id    = getIdParam();
$input = getInput();
requireFields($input, ['category_name']);

$db = getDb();
$stmt = $db->prepare("SELECT id FROM categories WHERE id = ?");
$stmt->execute([$id]);
if (!$stmt->fetch()) {
    sendResponse(false, "Kategori tidak ditemukan", null, 404);
}

$stmt = $db->prepare("UPDATE categories SET category_name = ?, description = ? WHERE id = ?");
$stmt->execute([trim($input['category_name']), trim($input['description'] ?? ''), $id]);

$stmt = $db->prepare("SELECT * FROM categories WHERE id = ?");
$stmt->execute([$id]);

sendResponse(true, "Kategori berhasil diperbarui", formatCategory($stmt->fetch()));
