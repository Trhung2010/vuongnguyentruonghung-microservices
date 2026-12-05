<?php
declare(strict_types=1);
require_once __DIR__ . '/config/database.php';
$db = mysqliConnection();
$sql = file_get_contents(__DIR__ . '/schema.sql');
if ($sql === false) { throw new RuntimeException('Không đọc được schema.sql'); }
$statements = array_filter(array_map('trim', explode(';', $sql)));
foreach ($statements as $statement) {
    if ($statement !== '') $db->query($statement);
}
echo 'Đã tạo/kiểm tra 9 bảng: categories, brands, products, contacts, users, links, orders, order_details, pages.';
