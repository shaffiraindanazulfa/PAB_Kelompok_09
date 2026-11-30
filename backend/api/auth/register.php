<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type, Access-Control-Allow-Headers, Authorization, X-Requested-With");

require_once '../../config/database.php';
require_once '../../helpers/response.php';

$database = new Database();
$db = $database->getConnection();

$data = json_decode(file_get_contents("php://input"));
if (!$data) {
    $data = (object) $_POST;
}

if (
    !empty($data->name) &&
    !empty($data->email) &&
    !empty($data->phone) &&
    !empty($data->password)
) {
    $name = trim($data->name);
    $email = trim($data->email);
    $phone = trim($data->phone);
    $password = password_hash($data->password, PASSWORD_BCRYPT);
    $address = isset($data->address) ? trim($data->address) : '';

    $checkQuery = "SELECT id FROM users WHERE email = :email";
    $stmtCheck = $db->prepare($checkQuery);
    $stmtCheck->bindParam(":email", $email);
    $stmtCheck->execute();

    if ($stmtCheck->rowCount() > 0) {
        sendResponse(false, "Email sudah terdaftar!", null, 400);
    }

    $query = "INSERT INTO users (name, email, phone, password, address) VALUES (:name, :email, :phone, :password, :address)";
    $stmt = $db->prepare($query);

    $stmt->bindParam(":name", $name);
    $stmt->bindParam(":email", $email);
    $stmt->bindParam(":phone", $phone);
    $stmt->bindParam(":password", $password);
    $stmt->bindParam(":address", $address);

    if ($stmt->execute()) {
        $userId = $db->lastInsertId();

        $cartQuery = "INSERT INTO carts (user_id) VALUES (:user_id)";
        $cartStmt = $db->prepare($cartQuery);
        $cartStmt->bindParam(":user_id", $userId);
        $cartStmt->execute();

        sendResponse(true, "Registrasi berhasil!", ["user_id" => $userId], 201);
    } else {
        sendResponse(false, "Gagal melakukan registrasi.", null, 500);
    }
} else {
    sendResponse(false, "Data tidak lengkap!", null, 400);
}
?>
