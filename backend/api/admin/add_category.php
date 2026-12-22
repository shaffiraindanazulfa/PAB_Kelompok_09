<?php
// POST /api/admin/add_category.php   (khusus admin)
// Body JSON: category_name, description (opsional)
require_once '../../helpers/bootstrap.php';
requireMethod('POST');

requireAdmin();
$input = getInput();
requireFields($input, ['category_name']);

$db = getDb();
$stmt = $db->prepare("INSERT INTO categories (category_name, description) VALUES (?, ?)");
$stmt->execute([trim($input['category_name']), trim($input['description'] ?? '')]);

$stmt = $db->prepare("SELECT * FROM categories WHERE id = ?");
$stmt->execute([$db->lastInsertId()]);

sendResponse(true, "Kategori berhasil ditambahkan", formatCategory($stmt->fetch()), 201);
