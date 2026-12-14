<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: GET");

require_once __DIR__ . '/../../config/database.php';
require_once __DIR__ . '/../../config/seed_database.php';
require_once __DIR__ . '/../../helpers/response.php';

// Auto-ensure database is seeded
runSeedDatabase(false);

$database = new Database();
$db = $database->getConnection();

$query = "SELECT * FROM categories ORDER BY id ASC";
$stmt = $db->prepare($query);
$stmt->execute();

$categories = [];
while ($row = $stmt->fetch(PDO::FETCH_ASSOC)) {
    $categories[] = $row;
}

sendResponse(true, "Berhasil mengambil data kategori", $categories, 200);
?>