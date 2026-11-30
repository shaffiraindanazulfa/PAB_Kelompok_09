<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type, Access-Control-Allow-Headers, Authorization, X-Requested-With");

require_once '../../config/database.php';
require_once '../../helpers/response.php';

$database = new Database();
$db = $database->getConnection();

try {
    $db->exec("ALTER TABLE users ADD COLUMN IF NOT EXISTS api_token VARCHAR(255) NULL");
    $db->exec("ALTER TABLE users ADD COLUMN IF NOT EXISTS role VARCHAR(20) DEFAULT 'customer'");

    // Ensure default admin always exists and has correct password 'admin123' and role 'admin'
    $adminEmail = "admin@mieayammasseh.com";
    $adminPass = password_hash("admin123", PASSWORD_BCRYPT);

    $stmtAdminCheck = $db->prepare("SELECT id FROM users WHERE email = ?");
    $stmtAdminCheck->execute([$adminEmail]);

    if ($stmtAdminCheck->rowCount() == 0) {
        $stmtAdminInsert = $db->prepare("INSERT INTO users (name, email, phone, password, address, role) VALUES (?, ?, ?, ?, ?, ?)");
        $stmtAdminInsert->execute(["Admin Masseh", $adminEmail, "081234567890", $adminPass, "Pusat Mie Ayam Masseh", "admin"]);
    } else {
        $stmtAdminUpdate = $db->prepare("UPDATE users SET password = ?, role = 'admin' WHERE email = ?");
        $stmtAdminUpdate->execute([$adminPass, $adminEmail]);
    }
} catch(PDOException $e) {}

$data = json_decode(file_get_contents("php://input"));
if (!$data) {
    $data = (object) $_POST;
}

if (!empty($data->email) && !empty($data->password)) {
    $email = trim($data->email);
    $password = $data->password;

    $query = "SELECT * FROM users WHERE email = :email LIMIT 1";
    $stmt = $db->prepare($query);
    $stmt->bindParam(":email", $email);
    $stmt->execute();

    if ($stmt->rowCount() > 0) {
        $row = $stmt->fetch(PDO::FETCH_ASSOC);

        if (password_verify($password, $row['password'])) {
            $token = bin2hex(random_bytes(32));

            $updateToken = "UPDATE users SET api_token = :token WHERE id = :id";
            $stmtToken = $db->prepare($updateToken);
            $stmtToken->bindParam(":token", $token);
            $stmtToken->bindParam(":id", $row['id']);
            $stmtToken->execute();

            $user_data = [
                "id" => $row['id'],
                "name" => $row['name'],
                "email" => $row['email'],
                "phone" => $row['phone'],
                "address" => $row['address'],
                "role" => isset($row['role']) ? $row['role'] : 'customer',
                "token" => $token
            ];

            sendResponse(true, "Login berhasil", $user_data, 200);
        } else {
            sendResponse(false, "Password salah!", null, 401);
        }
    } else {
        sendResponse(false, "Email tidak ditemukan!", null, 404);
    }
} else {
    sendResponse(false, "Email dan password wajib diisi!", null, 400);
}
?>
