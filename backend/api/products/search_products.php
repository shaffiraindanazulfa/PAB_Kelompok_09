<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: GET");

require_once '../../config/database.php';
require_once '../../helpers/response.php';

$database = new Database();
$db = $database->getConnection();

$keyword = isset($_GET['keyword']) ? trim($_GET['keyword']) : '';

$query = "SELECT p.*, c.category_name FROM products p JOIN categories c ON p.category_id = c.id WHERE p.product_name LIKE :keyword OR p.description LIKE :keyword ORDER BY p.id DESC";
$stmt = $db->prepare($query);
$searchTerm = "%{$keyword}%";
$stmt->bindParam(":keyword", $searchTerm);
$stmt->execute();

$products = [];
while ($row = $stmt->fetch(PDO::FETCH_ASSOC)) {
    $products[] = $row;
}

sendResponse(true, "Hasil pencarian produk", $products, 200);
?>