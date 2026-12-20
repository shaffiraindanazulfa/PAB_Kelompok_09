<?php
/*
 * Mengubah baris database menjadi JSON yang rapi:
 * angka benar-benar angka, ada URL gambar lengkap, dan data sensitif
 * (password, token) tidak ikut terkirim.
 */

/** URL dasar API, contoh: http://192.168.1.5/mie_ayam_masseh_api */
function baseUrl() {
    $scheme = (!empty($_SERVER['HTTPS']) && $_SERVER['HTTPS'] !== 'off') ? 'https' : 'http';
    $host   = $_SERVER['HTTP_HOST'] ?? 'localhost';
    $script = $_SERVER['SCRIPT_NAME'] ?? '';
    $pos    = strpos($script, '/api/');
    $path   = $pos !== false ? substr($script, 0, $pos) : '';
    return $scheme . '://' . $host . $path;
}

function imageUrl($folder, $fileName) {
    return $fileName ? baseUrl() . '/uploads/' . $folder . '/' . $fileName : null;
}

function formatUser($u) {
    return [
        "id"         => (int)$u['id'],
        "name"       => $u['name'],
        "email"      => $u['email'],
        "phone"      => $u['phone'],
        "address"    => $u['address'],
        "role"       => $u['role'],
        "avatar_url" => imageUrl('profiles', $u['avatar']),
    ];
}

function formatCategory($c) {
    $data = [
        "id"            => (int)$c['id'],
        "category_name" => $c['category_name'],
        "description"   => $c['description'],
    ];
    if (isset($c['product_count'])) {
        $data["product_count"] = (int)$c['product_count'];
    }
    return $data;
}

function formatProduct($p) {
    return [
        "id"            => (int)$p['id'],
        "category_id"   => (int)$p['category_id'],
        "category_name" => $p['category_name'] ?? null,
        "product_name"  => $p['product_name'],
        "description"   => $p['description'],
        "price"         => (float)$p['price'],
        "stock"         => (int)$p['stock'],
        "is_available"  => (bool)$p['is_available'],
        "image_url"     => imageUrl('products', $p['image']),
    ];
}

function formatOrderItem($i) {
    return [
        "id"           => (int)$i['id'],
        "product_id"   => $i['product_id'] !== null ? (int)$i['product_id'] : null,
        "product_name" => $i['product_name'],
        "price"        => (float)$i['price'],
        "quantity"     => (int)$i['quantity'],
        "subtotal"     => (float)$i['subtotal'],
        "notes"        => $i['notes'],
    ];
}

function formatPayment($p) {
    if (!$p) {
        return null;
    }
    return [
        "id"              => (int)$p['id'],
        "amount"          => (float)$p['amount'],
        "proof_image_url" => imageUrl('payments', $p['proof_image']),
        "payment_status"  => $p['payment_status'],
        "admin_note"      => $p['admin_note'],
        "uploaded_at"     => $p['uploaded_at'],
        "verified_at"     => $p['verified_at'],
    ];
}

function formatOrder($o) {
    $data = [
        "id"               => (int)$o['id'],
        "order_number"     => $o['order_number'],
        "total_price"      => (float)$o['total_price'],
        "order_type"       => $o['order_type'],
        "delivery_address" => $o['delivery_address'],
        "payment_method"   => $o['payment_method'],
        "order_status"     => $o['order_status'],
        "notes"            => $o['notes'],
        "created_at"       => $o['created_at'],
    ];
    if (isset($o['customer_name'])) {
        $data["customer_name"]  = $o['customer_name'];
        $data["customer_phone"] = $o['customer_phone'];
    }
    if (isset($o['item_count'])) {
        $data["item_count"] = (int)$o['item_count'];
    }
    if (array_key_exists('payment_status', $o)) {
        $data["payment_status"] = $o['payment_status'];
    }
    return $data;
}

/** Ambil detail lengkap satu pesanan (pesanan + item + pembayaran). */
function getOrderDetail($orderId) {
    $db = getDb();

    $stmt = $db->prepare(
        "SELECT o.*, u.name AS customer_name, u.phone AS customer_phone
         FROM orders o JOIN users u ON o.user_id = u.id
         WHERE o.id = ?"
    );
    $stmt->execute([$orderId]);
    $order = $stmt->fetch();
    if (!$order) {
        return null;
    }

    $stmt = $db->prepare("SELECT * FROM order_items WHERE order_id = ?");
    $stmt->execute([$orderId]);
    $items = array_map('formatOrderItem', $stmt->fetchAll());

    $stmt = $db->prepare("SELECT * FROM payments WHERE order_id = ?");
    $stmt->execute([$orderId]);
    $payment = $stmt->fetch();

    $data = formatOrder($order);
    $data["user_id"] = (int)$order['user_id'];
    $data["items"]   = $items;
    $data["payment"] = formatPayment($payment ?: null);
    return $data;
}
