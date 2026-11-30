<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: GET");

require_once '../../config/database.php';
require_once '../../helpers/response.php';

$database = new Database();
$db = $database->getConnection();

$query = "SELECT * FROM categories";
$stmt = $db->prepare($query);
$stmt->execute();

$categories = [];
while ($row = $stmt->fetch(PDO::FETCH_ASSOC)) {
    $categories[] = $row;
}

sendResponse(true, "Berhasil mengambil data kategori", $categories, 200);
?>