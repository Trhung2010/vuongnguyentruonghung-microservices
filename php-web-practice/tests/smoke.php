<?php
declare(strict_types=1);

require_once __DIR__.'/../buoi3/config/database.php';

$pdo = pdoConnection();
$mysqli = mysqliConnection();

$productCount = (int)$pdo->query('SELECT COUNT(*) FROM htsv_products')->fetchColumn();
$brandCount = (int)$pdo->query('SELECT COUNT(*) FROM htsv_brands')->fetchColumn();
$distinctBrands = (int)$pdo->query(
    'SELECT COUNT(DISTINCT brand_id) FROM htsv_products WHERE brand_id IS NOT NULL'
)->fetchColumn();
$categoryCount = (int)$pdo->query('SELECT COUNT(*) FROM htsv_categories')->fetchColumn();

if ($productCount !== 100) {
    throw new RuntimeException("Expected 100 seeded products, got {$productCount}.");
}
if ($brandCount !== 1 || $distinctBrands !== 1) {
    throw new RuntimeException("Expected one brand and one product brand, got {$brandCount} brands / {$distinctBrands} product brands.");
}
if ($categoryCount !== 4) {
    throw new RuntimeException("Expected 4 categories, got {$categoryCount}.");
}

$search = $pdo->prepare('SELECT COUNT(*) FROM htsv_products WHERE product_name LIKE :term');
$search->execute(['term' => '%thực hành%']);
if ((int)$search->fetchColumn() !== 100) {
    throw new RuntimeException('PDO prepared search did not return all seeded products.');
}

$mysqliCount = $mysqli->query('SELECT COUNT(*) AS total FROM htsv_products')->fetch_assoc();
if ((int)$mysqliCount['total'] !== 100) {
    throw new RuntimeException('MySQLi connection did not return the expected product count.');
}

echo "Database smoke tests passed: {$productCount} products, {$categoryCount} categories, {$brandCount} brand; PDO + MySQLi OK.".PHP_EOL;
