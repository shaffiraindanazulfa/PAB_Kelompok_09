<?php
// GET /api/admin/dashboard.php   (khusus admin)
// Ringkasan untuk halaman utama admin.
require_once '../../helpers/bootstrap.php';
requireMethod('GET');

requireAdmin();
$db = getDb();

$counts = $db->query(
    "SELECT
        SUM(DATE(created_at) = CURDATE())                AS orders_today,
        SUM(order_status = 'menunggu_verifikasi')        AS waiting_verification,
        SUM(order_status IN ('diproses', 'siap'))        AS in_progress
     FROM orders"
)->fetch();

$revenue = $db->query(
    "SELECT COALESCE(SUM(amount), 0) AS total
     FROM payments
     WHERE payment_status = 'diterima' AND DATE(verified_at) = CURDATE()"
)->fetch();

$lowStock = $db->query("SELECT COUNT(*) AS total FROM products WHERE stock <= 5")->fetch();

sendResponse(true, "Berhasil mengambil ringkasan", [
    "orders_today"         => (int)$counts['orders_today'],
    "waiting_verification" => (int)$counts['waiting_verification'],
    "in_progress"          => (int)$counts['in_progress'],
    "revenue_today"        => (float)$revenue['total'],
    "low_stock_products"   => (int)$lowStock['total'],
]);
