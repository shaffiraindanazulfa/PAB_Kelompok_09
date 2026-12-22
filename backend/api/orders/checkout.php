<?php
// POST /api/orders/checkout.php   (khusus customer)
// Body JSON:
//   order_type       : "ambil" (ambil di warung) atau "antar"
//   delivery_address : wajib kalau order_type = "antar"
//   payment_method   : "transfer" atau "qris"
//   notes            : opsional
// Semua isi keranjang dijadikan pesanan, stok dikurangi, keranjang dikosongkan.
// Status awal pesanan: menunggu_pembayaran.
require_once '../../helpers/bootstrap.php';
requireMethod('POST');

$user  = requireCustomer();
$input = getInput();
requireFields($input, ['order_type', 'payment_method']);

$orderType     = $input['order_type'];
$paymentMethod = $input['payment_method'];
$address       = trim($input['delivery_address'] ?? '');

if (!in_array($orderType, ['ambil', 'antar'])) {
    sendResponse(false, "order_type harus 'ambil' atau 'antar'", null, 422);
}
if (!in_array($paymentMethod, ['transfer', 'qris'])) {
    sendResponse(false, "payment_method harus 'transfer' atau 'qris'", null, 422);
}
if ($orderType === 'antar' && $address === '') {
    sendResponse(false, "Alamat pengantaran wajib diisi", null, 422);
}

$db = getDb();
$cartId = getCartId($user['id']);

$db->beginTransaction();
try {
    // FOR UPDATE mengunci baris produk agar stok tidak bentrok dengan pesanan lain
    $stmt = $db->prepare(
        "SELECT ci.product_id, ci.quantity, ci.notes, p.product_name, p.price, p.stock, p.is_available
         FROM cart_items ci JOIN products p ON ci.product_id = p.id
         WHERE ci.cart_id = ?
         FOR UPDATE"
    );
    $stmt->execute([$cartId]);
    $items = $stmt->fetchAll();

    if (empty($items)) {
        throw new RuntimeException("Keranjang masih kosong");
    }

    $total = 0;
    foreach ($items as $item) {
        if (!$item['is_available']) {
            throw new RuntimeException($item['product_name'] . " sedang tidak tersedia");
        }
        if ($item['quantity'] > $item['stock']) {
            throw new RuntimeException("Stok " . $item['product_name'] . " tidak cukup, sisa " . $item['stock']);
        }
        $total += $item['price'] * $item['quantity'];
    }

    $orderNumber = "MAM-" . date('ymd') . "-" . strtoupper(bin2hex(random_bytes(3)));
    $stmt = $db->prepare(
        "INSERT INTO orders (user_id, order_number, total_price, order_type, delivery_address, payment_method, notes)
         VALUES (?, ?, ?, ?, ?, ?, ?)"
    );
    $stmt->execute([
        $user['id'], $orderNumber, $total, $orderType,
        $orderType === 'antar' ? $address : null,
        $paymentMethod, trim($input['notes'] ?? ''),
    ]);
    $orderId = (int)$db->lastInsertId();

    $insertItem = $db->prepare(
        "INSERT INTO order_items (order_id, product_id, product_name, price, quantity, subtotal, notes)
         VALUES (?, ?, ?, ?, ?, ?, ?)"
    );
    $reduceStock = $db->prepare("UPDATE products SET stock = stock - ? WHERE id = ?");

    foreach ($items as $item) {
        $insertItem->execute([
            $orderId, $item['product_id'], $item['product_name'], $item['price'],
            $item['quantity'], $item['price'] * $item['quantity'], $item['notes'],
        ]);
        $reduceStock->execute([$item['quantity'], $item['product_id']]);
    }

    $db->prepare("DELETE FROM cart_items WHERE cart_id = ?")->execute([$cartId]);
    $db->commit();
} catch (RuntimeException $e) {
    $db->rollBack();
    sendResponse(false, $e->getMessage(), null, 422);
}

sendResponse(true, "Pesanan dibuat, silakan lakukan pembayaran", getOrderDetail($orderId), 201);
