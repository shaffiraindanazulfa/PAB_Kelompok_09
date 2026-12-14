<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");

require_once __DIR__ . '/config/seed_database.php';

$force = isset($_GET['force']) ? $_GET['force'] === 'true' || $_GET['force'] === '1' : true;
$result = runSeedDatabase($force);

echo json_encode($result, JSON_PRETTY_PRINT);
?>