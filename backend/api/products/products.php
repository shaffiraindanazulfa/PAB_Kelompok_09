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

$query = "SELECT p.*, c.category_name FROM products p JOIN categories c ON p.category_id = c.id ORDER BY p.id ASC";
$stmt = $db->prepare($query);
$stmt->execute();

$products = [];
while ($row = $stmt->fetch(PDO::FETCH_ASSOC)) {
    $products[] = $row;
}

sendResponse(true, "Berhasil mengambil data produk", $products, 200);
?>