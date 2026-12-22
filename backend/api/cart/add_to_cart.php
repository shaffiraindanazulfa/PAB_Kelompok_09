<?php
// POST /api/cart/add_to_cart.php   (khusus customer)
// Body JSON: product_id, quantity, notes (opsional)
// Kalau menu sudah ada di keranjang, jumlahnya ditambahkan.
require_once '../../helpers/bootstrap.php';
requireMethod('POST');

$user  = requireCustomer();
$input = getInput();
requireFields($input, ['product_id', 'quantity']);

$quantity = (int)$input['quantity'];
if ($quantity < 1) {
    sendResponse(false, "Jumlah minimal 1", null, 422);
}

$db = getDb();
$stmt = $db->prepare("SELECT * FROM products WHERE id = ?");
$stmt->execute([(int)$input['product_id']]);
$product = $stmt->fetch();
if (!$product || !$product['is_available']) {
    sendResponse(false, "Menu tidak tersedia", null, 404);
}

$cartId = getCartId($user['id']);
$stmt = $db->prepare("SELECT id, quantity FROM cart_items WHERE cart_id = ? AND product_id = ?");
$stmt->execute([$cartId, $product['id']]);
$existing = $stmt->fetch();

$newQty = $quantity + ($existing ? (int)$existing['quantity'] : 0);
if ($newQty > $product['stock']) {
    sendResponse(false, "Stok tidak cukup, sisa " . $product['stock'], null, 422);
}

$notes = trim($input['notes'] ?? '');
if ($existing) {
    $stmt = $db->prepare("UPDATE cart_items SET quantity = ?, notes = ? WHERE id = ?");
    $stmt->execute([$newQty, $notes, $existing['id']]);
} else {
    $stmt = $db->prepare("INSERT INTO cart_items (cart_id, product_id, quantity, notes) VALUES (?, ?, ?, ?)");
    $stmt->execute([$cartId, $product['id'], $newQty, $notes]);
}

sendResponse(true, "Menu ditambahkan ke keranjang", ["quantity" => $newQty], 201);
