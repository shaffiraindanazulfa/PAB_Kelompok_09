<?php
require_once '../../helpers/bootstrap.php';
requireMethod('GET');

authenticate();

$qrisUrl = null;
foreach (['png', 'jpg', 'jpeg'] as $ext) {
    if (is_file(__DIR__ . '/../../uploads/qris.' . $ext)) {
        $qrisUrl = baseUrl() . '/uploads/qris.' . $ext;
        break;
    }
}

sendResponse(true, "Berhasil mengambil info pembayaran", [
    "bank_name"      => "BCA",
    "account_number" => "1234567890",
    "account_name"   => "Mie Ayam Masseh",
    "qris_image_url" => $qrisUrl,
]);