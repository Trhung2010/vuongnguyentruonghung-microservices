<?php
require_once __DIR__.'/../../../../buoi3/config/database.php';
$id=filter_input(INPUT_GET,'id',FILTER_VALIDATE_INT)?:1;$product=null;
try{$pdo=pdoConnection();$stmt=$pdo->prepare('SELECT p.*,c.cat_name,b.brand_name FROM htsv_products p LEFT JOIN htsv_categories c ON c.cat_id=p.cat_id LEFT JOIN htsv_brands b ON b.brand_id=p.brand_id WHERE p.product_id=:id AND p.status=1 AND p.trash=0');$stmt->execute(['id'=>$id]);$product=$stmt->fetch();}catch(Throwable $e){}
if(!$product)$product=['product_id'=>$id,'product_name'=>'Sản phẩm minh họa','price'=>5900000,'detail'=>'Trang chi tiết sản phẩm mẫu. Kết nối database Buổi 3 để xem dữ liệu thật.','cat_name'=>'Demo','brand_name'=>'HTSV Store'];
?>
<a class="back-link" href="<?= h(url('product')) ?>">← Quay lại danh sách</a><article class="detail-card"><div class="detail-image"><img src="<?= h(asset('images/product-placeholder.svg')) ?>" alt="<?= h($product['product_name']) ?>"></div><div><p class="eyebrow"><?= h($product['cat_name']??'Sản phẩm') ?></p><h1><?= h($product['product_name']) ?></h1><p class="price-large"><?= number_format((float)$product['price'],0,',','.') ?> ₫</p><p><?= h($product['detail']??'Thông tin đang được cập nhật.') ?></p><p>Thương hiệu: <?= h($product['brand_name']??'Đang cập nhật') ?></p><a class="button" href="<?= h(url('contact')) ?>">Liên hệ mua hàng</a></div></article>
