<?php
declare(strict_types=1);
require_once __DIR__ . '/config/database.php';
$db=mysqliConnection();
$categories=$db->query('SELECT * FROM htsv_categories ORDER BY cat_id')->fetch_all(MYSQLI_ASSOC);
$products=$db->query('SELECT * FROM htsv_products WHERE status=1 AND trash=0 ORDER BY product_id LIMIT 120')->fetch_all(MYSQLI_ASSOC);
$stmt=$db->prepare('SELECT * FROM htsv_products WHERE product_id=?');
$id=1; $stmt->bind_param('i',$id); $stmt->execute(); $product=$stmt->get_result()->fetch_assoc();
$stmt=$db->prepare('SELECT * FROM htsv_categories WHERE cat_id=?');
$catId=1; $stmt->bind_param('i',$catId); $stmt->execute(); $category=$stmt->get_result()->fetch_all(MYSQLI_ASSOC);
?>
<!doctype html><html lang="vi"><meta charset="utf-8"><title>Buổi 3 - MySQLi</title><body><h1>Truy cập CSDL bằng MySQLi</h1>
<h2>Categories</h2><pre><?= htmlspecialchars(print_r($categories,true),ENT_QUOTES,'UTF-8') ?></pre>
<h2>Products đang hiển thị</h2><pre><?= htmlspecialchars(print_r($products,true),ENT_QUOTES,'UTF-8') ?></pre>
<h2>Product ID 1</h2><pre><?= htmlspecialchars(print_r($product,true),ENT_QUOTES,'UTF-8') ?></pre>
<h2>Category ID 1</h2><pre><?= htmlspecialchars(print_r($category,true),ENT_QUOTES,'UTF-8') ?></pre>
<p>Để thực hành ghi dữ liệu, dùng các form/action có CSRF và xác nhận ở trang CRUD trong Buổi 4.</p></body></html>
