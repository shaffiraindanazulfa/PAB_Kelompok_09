<?php
// GET /api/cart/cart.php   (khusus customer)
require_once '../../helpers/bootstrap.php';
requireMethod('GET');

$user   = requireCustomer();
$cartId = getCartId($user['id']);

$stmt = getDb()->prepare(
    "SELECT ci.id AS cart_item_id, ci.quantity, ci.notes,
            p.id AS product_id, p.product_name, p.price, p.image, p.stock, p.is_available
     FROM cart_items ci JOIN products p ON ci.product_id = p.id
     WHERE ci.cart_id = ?
     ORDER BY ci.id"
);
$stmt->execute([$cartId]);

$items = [];
$total = 0;
foreach ($stmt->fetchAll() as $row) {
    $subtotal = $row['price'] * $row['quantity'];
    $total   += $subtotal;
    $items[] = [
        "cart_item_id" => (int)$row['cart_item_id'],
        "product_id"   => (int)$row['product_id'],
        "product_name" => $row['product_name'],
        "price"        => (float)$row['price'],
        "quantity"     => (int)$row['quantity'],
        "subtotal"     => (float)$subtotal,
        "stock"        => (int)$row['stock'],
        "is_available" => (bool)$row['is_available'],
        "notes"        => $row['notes'],
        "image_url"    => imageUrl('products', $row['image']),
    ];
}

sendResponse(true, "Berhasil mengambil keranjang", [
    "items"       => $items,
    "total_price" => (float)$total,
]);
