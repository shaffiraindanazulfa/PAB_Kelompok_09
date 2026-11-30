<?php
require_once __DIR__ . '/../config/database.php';
require_once __DIR__ . '/response.php';

function authenticate() {
    $headers = apache_request_headers();
    $authHeader = isset($headers['Authorization']) ? $headers['Authorization'] : (isset($headers['authorization']) ? $headers['authorization'] : '');

    if (!$authHeader || !preg_match('/Bearer\s(\S+)/', $authHeader, $matches)) {
        sendResponse(false, "Unauthorized: Token tidak ditemukan", null, 401);
    }

    $token = $matches[1];

    $database = new Database();
    $db = $database->getConnection();

    $query = "SELECT * FROM users WHERE api_token = :token";
    $stmt = $db->prepare($query);
    $stmt->bindParam(":token", $token);
    $stmt->execute();

    if ($stmt->rowCount() == 0) {
        sendResponse(false, "Unauthorized: Token tidak valid atau kedaluwarsa", null, 401);
    }

    return $stmt->fetch(PDO::FETCH_ASSOC);
}
?>