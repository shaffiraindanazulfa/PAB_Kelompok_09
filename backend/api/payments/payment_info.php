<?php
// GET /api/payments/payment_info.php   (butuh token)
// Info tujuan pembayaran yang ditampilkan di layar pembayaran.
// Ganti isinya sesuai rekening/QRIS warung. Gambar QRIS taruh di uploads/qris.png
require_once '../../helpers/bootstrap.php';
requireMethod('GET');

authenticate();

$qrisFile = __DIR__ . '/../../uploads/qris.png';

sendResponse(true, "Berhasil mengambil info pembayaran", [
    "bank_name"      => "BCA",
    "account_number" => "1234567890",
    "account_name"   => "Mie Ayam Masseh",
    "qris_image_url" => is_file($qrisFile) ? baseUrl() . '/uploads/qris.png' : null,
]);
