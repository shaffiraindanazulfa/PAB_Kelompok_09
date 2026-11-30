<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type, Access-Control-Allow-Headers, Authorization, X-Requested-With");

require_once '../../config/database.php';
require_once '../../helpers/auth_middleware.php';
require_once '../../helpers/response.php';

$user = authenticate();

if (!isset($user['role']) || $user['role'] !== 'admin') {
    sendResponse(false, "Akses ditolak: Hanya admin yang dapat menambah produk", null, 403);
}

$database = new Database();
$db = $database->getConnection();

$category_id = isset($_POST['category_id']) ? $_POST['category_id'] : '';
$product_name = isset($_POST['product_name']) ? trim($_POST['product_name']) : '';
$description = isset($_POST['description']) ? trim($_POST['description']) : '';
$price = isset($_POST['price']) ? $_POST['price'] : '';
$stock = isset($_POST['stock']) ? $_POST['stock'] : 100;

if (empty($category_id) || empty($product_name) || empty($price)) {
    sendResponse(false, "Kategori, nama produk, dan harga wajib diisi", null, 400);
}

$imageName = "default.jpg";

if (isset($_FILES['image']) && $_FILES['image']['error'] == UPLOAD_ERR_OK) {
    $fileTmpPath = $_FILES['image']['tmp_name'];
    $fileName = $_FILES['image']['name'];
    $fileExtension = strtolower(pathinfo($fileName, PATHINFO_EXTENSION));

    $allowedExtensions = ['jpg', 'jpeg', 'png', 'webp'];
    if (in_array($fileExtension, $allowedExtensions)) {
        $newFileName = md5(time() . $fileName) . '.' . $fileExtension;
        $uploadFileDir = '../../uploads/products/';

        if (!is_dir($uploadFileDir)) {
            mkdir($uploadFileDir, 0755, true);
        }

        $dest_path = $uploadFileDir . $newFileName;
        if(move_uploaded_file($fileTmpPath, $dest_path)) {
            $imageName = $newFileName;
        }
    }
}

$query = "INSERT INTO products (category_id, product_name, description, price, image, stock, is_available)
          VALUES (:category_id, :product_name, :description, :price, :image, :stock, 1)";
$stmt = $db->prepare($query);
$stmt->bindParam(":category_id", $category_id);
$stmt->bindParam(":product_name", $product_name);
$stmt->bindParam(":description", $description);
$stmt->bindParam(":price", $price);
$stmt->bindParam(":image", $imageName);
$stmt->bindParam(":stock", $stock);

if ($stmt->execute()) {
    sendResponse(true, "Produk berhasil ditambahkan", ["product_id" => $db->lastInsertId()], 201);
} else {
    sendResponse(false, "Gagal menambahkan produk ke database", null, 500);
}
?>
