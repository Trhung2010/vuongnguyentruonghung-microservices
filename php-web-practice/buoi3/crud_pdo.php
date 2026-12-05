<?php
declare(strict_types=1);
session_start();
require_once __DIR__ . '/config/database.php';
if(empty($_SESSION['csrf'])) $_SESSION['csrf']=bin2hex(random_bytes(32));
$pdo=pdoConnection(); $message='';
if($_SERVER['REQUEST_METHOD']==='POST') {
 if(!hash_equals($_SESSION['csrf'],(string)($_POST['csrf']??''))) { http_response_code(400); exit('CSRF token không hợp lệ.'); }
 $id=filter_input(INPUT_POST,'product_id',FILTER_VALIDATE_INT); $action=(string)($_POST['action']??'');
 if(!$id) $message='ID không hợp lệ.';
 elseif($action==='update') {
  $name=trim((string)($_POST['product_name']??'')); $price=filter_input(INPUT_POST,'price',FILTER_VALIDATE_FLOAT);
  if($name==='' || $price===false || $price<0) $message='Dữ liệu không hợp lệ.';
  else { $stmt=$pdo->prepare('UPDATE htsv_products SET product_name=:name,price=:price WHERE product_id=:id'); $stmt->execute(['name'=>$name,'price'=>$price,'id'=>$id]); $message='Đã cập nhật '.$stmt->rowCount().' dòng.'; }
 } elseif($action==='delete') {
  $stmt=$pdo->prepare('DELETE FROM htsv_products WHERE product_id=:id'); $stmt->execute(['id'=>$id]); $message='Đã xóa '.$stmt->rowCount().' dòng.';
 }
}
$products=$pdo->query('SELECT product_id,product_name,price FROM htsv_products ORDER BY product_id LIMIT 30')->fetchAll();
function h(string $v):string{return htmlspecialchars($v,ENT_QUOTES|ENT_SUBSTITUTE,'UTF-8');}
?>
<!doctype html><html lang="vi"><meta charset="utf-8"><title>CRUD PDO</title><body><h1>UPDATE / DELETE — PDO</h1><p><?= h($message) ?></p><table border="1" cellpadding="8"><tr><th>ID</th><th>Tên</th><th>Giá</th><th>Thao tác</th></tr>
<?php foreach($products as $p): ?><tr><td><?= (int)$p['product_id'] ?></td><td><?= h($p['product_name']) ?></td><td><?= h((string)$p['price']) ?></td><td><form method="post"><input type="hidden" name="csrf" value="<?= h($_SESSION['csrf']) ?>"><input type="hidden" name="product_id" value="<?= (int)$p['product_id'] ?>"><input name="product_name" value="<?= h($p['product_name']) ?>" required><input type="number" step="0.01" min="0" name="price" value="<?= h((string)$p['price']) ?>" required><button name="action" value="update">Cập nhật</button><button name="action" value="delete" formnovalidate onclick="return confirm('Xóa sản phẩm?')">Xóa</button></form></td></tr><?php endforeach; ?></table></body></html>