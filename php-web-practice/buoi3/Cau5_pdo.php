<?php
declare(strict_types=1);
require_once __DIR__ . '/config/database.php';
$pdo=pdoConnection();
$categories=$pdo->query('SELECT * FROM htsv_categories WHERE status=1 AND trash=0 ORDER BY cat_id')->fetchAll(PDO::FETCH_ASSOC);
$products=$pdo->query('SELECT * FROM htsv_products WHERE status=1 AND trash=0 ORDER BY product_id LIMIT 120')->fetchAll(PDO::FETCH_ASSOC);
$stmt=$pdo->prepare('SELECT * FROM htsv_products WHERE product_id=:id');
$stmt->execute(['id'=>1]); $product=$stmt->fetch(PDO::FETCH_ASSOC);
$stmt=$pdo->prepare('SELECT * FROM htsv_categories WHERE cat_id=:id');
$stmt->execute(['id'=>1]); $category=$stmt->fetchAll(PDO::FETCH_ASSOC);
?>
<!doctype html><html lang="vi"><meta charset="utf-8"><title>Buổi 3 - PDO</title><body><h1>Truy cập CSDL bằng PDO</h1>
<h2>Categories</h2><pre><?= htmlspecialchars(print_r($categories,true),ENT_QUOTES,'UTF-8') ?></pre>
<h2>Products</h2><pre><?= htmlspecialchars(print_r($products,true),ENT_QUOTES,'UTF-8') ?></pre>
<h2>Product ID 1</h2><pre><?= htmlspecialchars(print_r($product,true),ENT_QUOTES,'UTF-8') ?></pre>
<h2>Category ID 1</h2><pre><?= htmlspecialchars(print_r($category,true),ENT_QUOTES,'UTF-8') ?></pre></body></html>
