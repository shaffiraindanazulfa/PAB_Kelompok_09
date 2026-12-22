<?php
// POST /api/auth/update_avatar.php   (butuh token)
// Body form-data: avatar (file gambar)
require_once '../../helpers/bootstrap.php';
requireMethod('POST');

$user = authenticate();
$fileName = uploadImage('avatar', 'profiles', true);

$stmt = getDb()->prepare("UPDATE users SET avatar = ? WHERE id = ?");
$stmt->execute([$fileName, $user['id']]);
deleteImage('profiles', $user['avatar']);

sendResponse(true, "Foto profil berhasil diperbarui", [
    "avatar_url" => imageUrl('profiles', $fileName),
]);
