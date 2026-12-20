<?php
// PUT /api/cart/update_cart.php?id=<cart_item_id>   (khusus customer)
// Body JSON: quantity, notes (opsional)
require_once '../../helpers/bootstrap.php';
requireMethod('PUT');

$user   = requireCustomer();
$itemId = getIdParam();
$input  = getInput();
requireFields($input, ['quantity']);

$quantity = (int)$input['quantity'];
if ($quantity < 1) {
    sendResponse(false, "Jumlah minimal 1, gunakan hapus item untuk menghapus", null, 422);
}

$db = getDb();
// Pastikan item ini memang milik keranjang user yang login
$stmt = $db->prepare(
    "SELECT ci.id, ci.notes, p.stock
     FROM cart_items ci
     JOIN carts c ON ci.cart_id = c.id
     JOIN products p ON ci.product_id = p.id
     WHERE ci.id = ? AND c.user_id = ?"
);
$stmt->execute([$itemId, $user['id']]);
$item = $stmt->fetch();
if (!$item) {
    sendResponse(false, "Item keranjang tidak ditemukan", null, 404);
}
if ($quantity > $item['stock']) {
    sendResponse(false, "Stok tidak cukup, sisa " . $item['stock'], null, 422);
}

$notes = array_key_exists('notes', $input) ? trim((string)$input['notes']) : $item['notes'];
$stmt = $db->prepare("UPDATE cart_items SET quantity = ?, notes = ? WHERE id = ?");
$stmt->execute([$quantity, $notes, $itemId]);

sendResponse(true, "Keranjang diperbarui");
