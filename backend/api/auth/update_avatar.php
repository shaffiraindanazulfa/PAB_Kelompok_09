<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type, Access-Control-Allow-Headers, Authorization, X-Requested-With");

require_once '../../config/database.php';
require_once '../../helpers/auth_middleware.php';
require_once '../../helpers/response.php';

$user = authenticate();
$database = new Database();
$db = $database->getConnection();

try {
    $db->exec("ALTER TABLE users ADD COLUMN IF NOT EXISTS avatar VARCHAR(255) NULL");
} catch(PDOException $e) {}

if (isset($_FILES['avatar']) && $_FILES['avatar']['error'] == UPLOAD_ERR_OK) {
    $fileTmpPath = $_FILES['avatar']['tmp_name'];
    $fileName = $_FILES['avatar']['name'];
    $fileExtension = strtolower(pathinfo($fileName, PATHINFO_EXTENSION));

    $allowedExtensions = ['jpg', 'jpeg', 'png', 'webp'];
    if (in_array($fileExtension, $allowedExtensions)) {
        $newFileName = "profile_" . $user['id'] . "_" . md5(time()) . '.' . $fileExtension;
        $uploadFileDir = '../../uploads/profiles/';

        if (!is_dir($uploadFileDir)) {
            mkdir($uploadFileDir, 0755, true);
        }

        $dest_path = $uploadFileDir . $newFileName;
        if(move_uploaded_file($fileTmpPath, $dest_path)) {
            $query = "UPDATE users SET avatar = :avatar WHERE id = :id";
            $stmt = $db->prepare($query);
            $stmt->bindParam(":avatar", $newFileName);
            $stmt->bindParam(":id", $user['id']);

            if ($stmt->execute()) {
                sendResponse(true, "Foto profil berhasil diperbarui", ["avatar" => $newFileName], 200);
            } else {
                sendResponse(false, "Gagal memperbarui database", null, 500);
            }
        } else {
            sendResponse(false, "Gagal mengunggah file", null, 500);
        }
    } else {
        sendResponse(false, "Format file tidak didukung", null, 400);
    }
} else {
    sendResponse(false, "Tidak ada file yang diunggah", null, 400);
}
?>
