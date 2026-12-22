<?php
// Sesuaikan dengan pengaturan MySQL di Laragon
define('DB_HOST', 'localhost');
define('DB_NAME', 'mie_ayam_masseh');
define('DB_USER', 'root');
define('DB_PASS', '');

// Lama token login berlaku (hari)
define('TOKEN_LIFETIME_DAYS', 7);

function getDb() {
    static $db = null;   // koneksi dibuat sekali per request
    if ($db === null) {
        try {
            $db = new PDO(
                "mysql:host=" . DB_HOST . ";dbname=" . DB_NAME . ";charset=utf8mb4",
                DB_USER,
                DB_PASS,
                [
                    PDO::ATTR_ERRMODE            => PDO::ERRMODE_EXCEPTION,
                    PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
                ]
            );
        } catch (PDOException $e) {
            sendResponse(false, "Koneksi database gagal", null, 500);
        }
    }
    return $db;
}
