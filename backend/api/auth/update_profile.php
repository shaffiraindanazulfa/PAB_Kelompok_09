<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: PUT, POST");
header("Access-Control-Allow-Headers: Content-Type, Access-Control-Allow-Headers, Authorization, X-Requested-With");

require_once '../../config/database.php';
require_once '../../helpers/auth_middleware.php';
require_once '../../helpers/response.php';

$user = authenticate();
$database = new Database();
$db = $database->getConnection();

$data = json_decode(file_get_contents("php://input"));
if (!$data) {
    $data = (object) $_POST;
}

$name = isset($data->name) ? trim($data->name) : $user['name'];
$phone = isset($data->phone) ? trim($data->phone) : $user['phone'];
$address = isset($data->address) ? trim($data->address) : $user['address'];

$query = "UPDATE users SET name = :name, phone = :phone, address = :address WHERE id = :id";
$stmt = $db->prepare($query);
$stmt->bindParam(":name", $name);
$stmt->bindParam(":phone", $phone);
$stmt->bindParam(":address", $address);
$stmt->bindParam(":id", $user['id']);

if ($stmt->execute()) {
    $updatedUserQuery = "SELECT id, name, email, phone, address, created_at FROM users WHERE id = :id";
    $stmtUser = $db->prepare($updatedUserQuery);
    $stmtUser->bindParam(":id", $user['id']);
    $stmtUser->execute();
    $updatedUser = $stmtUser->fetch(PDO::FETCH_ASSOC);

    sendResponse(true, "Profil berhasil diperbarui", $updatedUser, 200);
} else {
    sendResponse(false, "Gagal memperbarui profil", null, 500);
}
?>
