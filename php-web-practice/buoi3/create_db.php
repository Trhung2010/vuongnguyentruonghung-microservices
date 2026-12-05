<?php
declare(strict_types=1);
require_once __DIR__ . '/config/database.php';
mysqli_report(MYSQLI_REPORT_ERROR | MYSQLI_REPORT_STRICT);
$db = new mysqli(DB_HOST, DB_USER, DB_PASS, '', DB_PORT);
$db->set_charset('utf8mb4');
$dbName = DB_NAME;
$db->query("CREATE DATABASE IF NOT EXISTS `{$dbName}` CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci");
echo 'Đã tạo/kiểm tra database ' . htmlspecialchars($dbName, ENT_QUOTES, 'UTF-8');
