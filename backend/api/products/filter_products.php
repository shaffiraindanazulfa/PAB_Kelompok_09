<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: GET");

require_once '../../config/database.php';
require_once '../../helpers/response.php';

$database = new Database();
$db = $database->getConnection();

$category_id = isset($_GET['category_id']) ? $_GET['category_id'] : '';
$sort = isset($_GET['sort']) ? $_GET['sort'] : ''; // price_asc, price_desc, newest

$query = "SELECT p.*, c.category_name FROM products p JOIN categories c ON p.category_id = c.id WHERE 1=1";

if (!empty($category_id)) {
    $query .= " AND p.category_id = :category_id";
}

if ($sort == 'price_asc') {
    $query .= " ORDER BY p.price ASC";
} elseif ($sort == 'price_desc') {
    $query .= " ORDER BY p.price DESC";
} else {
    $query .= " ORDER BY p.id DESC";
}

$stmt = $db->prepare($query);

if (!empty($category_id)) {
    $stmt->bindParam(":category_id", $category_id);
}

$stmt->execute();

$products = [];
while ($row = $stmt->fetch(PDO::FETCH_ASSOC)) {
    $products[] = $row;
}

sendResponse(true, "Berhasil memfilter produk", $products, 200);
?>