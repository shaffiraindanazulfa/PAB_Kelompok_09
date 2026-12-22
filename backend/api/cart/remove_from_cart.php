<?php
// DELETE /api/cart/remove_from_cart.php?id=<cart_item_id>   (khusus customer)
require_once '../../helpers/bootstrap.php';
requireMethod('DELETE');

$user   = requireCustomer();
$itemId = getIdParam();

$stmt = getDb()->prepare(
    "DELETE ci FROM cart_items ci
     JOIN carts c ON ci.cart_id = c.id
     WHERE ci.id = ? AND c.user_id = ?"
);
$stmt->execute([$itemId, $user['id']]);

if ($stmt->rowCount() === 0) {
    sendResponse(false, "Item keranjang tidak ditemukan", null, 404);
}
sendResponse(true, "Item dihapus dari keranjang");
