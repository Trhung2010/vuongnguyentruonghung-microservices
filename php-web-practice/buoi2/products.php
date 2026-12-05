<?php
declare(strict_types=1);
require_once __DIR__ . '/../buoi1/functions.php';
require_once __DIR__ . '/array-functions.php';

$products = [
 ['id'=>1,'name'=>'Điện thoại Android','price'=>5900000,'category'=>'Điện thoại'],
 ['id'=>2,'name'=>'Laptop học tập','price'=>12900000,'category'=>'Laptop'],
 ['id'=>3,'name'=>'Tai nghe Bluetooth','price'=>890000,'category'=>'Phụ kiện'],
 ['id'=>4,'name'=>'Điện thoại iPhone','price'=>15900000,'category'=>'Điện thoại'],
 ['id'=>5,'name'=>'Chuột không dây','price'=>350000,'category'=>'Phụ kiện'],
];
$keyword = trim((string)($_GET['q'] ?? ''));
$sort = (string)($_GET['sort'] ?? 'name');
$visibleProducts = filterProducts($products,$keyword,$sort);
?>
<!doctype html><html lang="vi"><head><meta charset="utf-8"><title>Danh sách sản phẩm - Buổi 2</title>
<style>body{font:16px system-ui;max-width:1000px;margin:40px auto;padding:0 20px}.grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(210px,1fr));gap:16px}.card{border:1px solid #dbe2ea;border-radius:12px;padding:16px}.price{font-weight:700;color:#075985}</style></head><body>
<h1>Shop thực hành — Buổi 2</h1><form method="get"><input name="q" value="<?= e($keyword) ?>" placeholder="Tìm sản phẩm"><select name="sort"><option value="name" <?= $sort==='name'?'selected':'' ?>>Tên A–Z</option><option value="price" <?= $sort==='price'?'selected':'' ?>>Giá tăng dần</option></select><button>Lọc</button></form>
<p>Có <?= count($visibleProducts) ?> sản phẩm.</p><div class="grid"><?php foreach($visibleProducts as $product): ?><article class="card"><h2><?= e($product['name']) ?></h2><p><?= e($product['category']) ?></p><p class="price"><?= number_format($product['price'],0,',','.') ?> ₫</p></article><?php endforeach; ?></div>
</body></html>
