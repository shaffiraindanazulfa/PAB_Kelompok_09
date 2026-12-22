<?php
/*
 * File ini di-include oleh SEMUA endpoint.
 * Isinya: header JSON/CORS, koneksi database, format respons,
 * pengecekan method, pembacaan input, autentikasi token, dan upload gambar.
 */

header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type, Authorization");
header("Content-Type: application/json; charset=UTF-8");

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(204);
    exit();
}

require_once __DIR__ . '/../config/database.php';
require_once __DIR__ . '/response.php';
require_once __DIR__ . '/formatter.php';

// Error tak terduga tetap dibalas dalam format JSON yang sama
set_exception_handler(function ($e) {
    sendResponse(false, "Terjadi kesalahan pada server", null, 500);
});

/** Tolak request kalau method HTTP-nya tidak sesuai. */
function requireMethod($method) {
    if ($_SERVER['REQUEST_METHOD'] !== $method) {
        sendResponse(false, "Method tidak diizinkan, gunakan $method", null, 405);
    }
}

/** Baca body JSON (atau form-data) menjadi array. */
function getInput() {
    $json = json_decode(file_get_contents("php://input"), true);
    if (is_array($json)) {
        return $json;
    }
    return $_POST;
}

/** Cek field wajib. Contoh: requireFields($input, ['email', 'password']); */
function requireFields($input, $fields) {
    $missing = [];
    foreach ($fields as $f) {
        if (!isset($input[$f]) || trim((string)$input[$f]) === '') {
            $missing[] = $f;
        }
    }
    if (!empty($missing)) {
        sendResponse(false, "Field wajib diisi: " . implode(', ', $missing), null, 422);
    }
}

/** Ambil token dari header "Authorization: Bearer <token>". */
function getBearerToken() {
    $header = $_SERVER['HTTP_AUTHORIZATION']
        ?? $_SERVER['REDIRECT_HTTP_AUTHORIZATION']
        ?? '';
    if ($header === '' && function_exists('getallheaders')) {
        foreach (getallheaders() as $key => $value) {
            if (strtolower($key) === 'authorization') {
                $header = $value;
            }
        }
    }
    if (preg_match('/Bearer\s+(\S+)/i', $header, $m)) {
        return $m[1];
    }
    return null;
}

/** Wajib login. Mengembalikan data user pemilik token. */
function authenticate() {
    $token = getBearerToken();
    if (!$token) {
        sendResponse(false, "Token tidak ditemukan, silakan login", null, 401);
    }

    $stmt = getDb()->prepare(
        "SELECT * FROM users WHERE api_token = ? AND token_expires_at > NOW() LIMIT 1"
    );
    $stmt->execute([$token]);
    $user = $stmt->fetch();

    if (!$user) {
        sendResponse(false, "Token tidak valid atau sudah kedaluwarsa, silakan login ulang", null, 401);
    }
    return $user;
}

/** Wajib login sebagai admin. */
function requireAdmin() {
    $user = authenticate();
    if ($user['role'] !== 'admin') {
        sendResponse(false, "Akses ditolak, khusus admin", null, 403);
    }
    return $user;
}

/** Wajib login sebagai customer. */
function requireCustomer() {
    $user = authenticate();
    if ($user['role'] !== 'customer') {
        sendResponse(false, "Akses ditolak, khusus customer", null, 403);
    }
    return $user;
}

/**
 * Simpan file gambar dari form-data ke folder uploads/<folder>/.
 * Mengembalikan nama file, atau null kalau field tidak dikirim.
 * Maksimal 2 MB, format jpg/jpeg/png/webp.
 */
function uploadImage($field, $folder, $required = false) {
    if (!isset($_FILES[$field]) || $_FILES[$field]['error'] === UPLOAD_ERR_NO_FILE) {
        if ($required) {
            sendResponse(false, "Gambar wajib diunggah", null, 422);
        }
        return null;
    }

    $file = $_FILES[$field];
    if ($file['error'] !== UPLOAD_ERR_OK) {
        sendResponse(false, "Gagal mengunggah gambar", null, 400);
    }
    if ($file['size'] > 2 * 1024 * 1024) {
        sendResponse(false, "Ukuran gambar maksimal 2 MB", null, 422);
    }

    $ext = strtolower(pathinfo($file['name'], PATHINFO_EXTENSION));
    if (!in_array($ext, ['jpg', 'jpeg', 'png', 'webp'])) {
        sendResponse(false, "Format gambar harus jpg, jpeg, png, atau webp", null, 422);
    }
    if (@getimagesize($file['tmp_name']) === false) {
        sendResponse(false, "File yang diunggah bukan gambar", null, 422);
    }

    $dir = __DIR__ . '/../uploads/' . $folder . '/';
    if (!is_dir($dir)) {
        mkdir($dir, 0755, true);
    }

    $newName = $folder . '_' . bin2hex(random_bytes(8)) . '.' . $ext;
    if (!move_uploaded_file($file['tmp_name'], $dir . $newName)) {
        sendResponse(false, "Gagal menyimpan gambar", null, 500);
    }
    return $newName;
}

/** Hapus file gambar lama (dipakai saat gambar diganti / data dihapus). */
function deleteImage($folder, $fileName) {
    if ($fileName) {
        $path = __DIR__ . '/../uploads/' . $folder . '/' . basename($fileName);
        if (is_file($path)) {
            unlink($path);
        }
    }
}

/** Ambil id keranjang milik user (dibuat otomatis kalau belum ada). */
function getCartId($userId) {
    $db = getDb();
    $stmt = $db->prepare("SELECT id FROM carts WHERE user_id = ?");
    $stmt->execute([$userId]);
    $cart = $stmt->fetch();
    if ($cart) {
        return (int)$cart['id'];
    }
    $db->prepare("INSERT INTO carts (user_id) VALUES (?)")->execute([$userId]);
    return (int)$db->lastInsertId();
}

/** Kembalikan stok menu saat pesanan dibatalkan. */
function restoreStock($orderId) {
    $stmt = getDb()->prepare(
        "UPDATE products p
         JOIN order_items oi ON oi.product_id = p.id
         SET p.stock = p.stock + oi.quantity
         WHERE oi.order_id = ?"
    );
    $stmt->execute([$orderId]);
}

/** Ambil parameter id dari query string (?id=...), wajib angka. */
function getIdParam($name = 'id') {
    $id = $_GET[$name] ?? null;
    if (!$id || !ctype_digit((string)$id)) {
        sendResponse(false, "Parameter $name tidak valid", null, 422);
    }
    return (int)$id;
}
