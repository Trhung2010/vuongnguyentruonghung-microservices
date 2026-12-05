<?php
require_once __DIR__.'/../../../../buoi3/config/database.php';
$q=trim((string)($_GET['q']??''));$page=max(1,(int)($_GET['page']??1));$perPage=8;$products=[];$total=0;
try{$pdo=pdoConnection();$where=' WHERE p.status=1 AND p.trash=0';$params=[];if($q!==''){$where.=' AND p.product_name LIKE :q';$params['q']='%'.$q.'%';}
$count=$pdo->prepare('SELECT COUNT(*) FROM htsv_products p'.$where);$count->execute($params);$total=(int)$count->fetchColumn();
$stmt=$pdo->prepare('SELECT p.product_id,p.product_name,p.price,p.image,c.cat_name FROM htsv_products p LEFT JOIN htsv_categories c ON c.cat_id=p.cat_id'.$where.' ORDER BY p.product_id LIMIT :limit OFFSET :offset');
foreach($params as $key=>$value)$stmt->bindValue(':'.$key,$value,PDO::PARAM_STR);$stmt->bindValue(':limit',$perPage,PDO::PARAM_INT);$stmt->bindValue(':offset',($page-1)*$perPage,PDO::PARAM_INT);$stmt->execute();$products=$stmt->fetchAll();
}catch(Throwable $e){$products=[['product_id'=>1,'product_name'=>'Điện thoại Android','price'=>5900000,'image'=>'hinhsp_1.jpg','cat_name'=>'Điện thoại'],['product_id'=>2,'product_name'=>'Laptop học tập','price'=>12900000,'image'=>'hinhsp_2.jpg','cat_name'=>'Laptop']];$total=count($products);}
$pages=max(1,(int)ceil($total/$perPage));
?>
<div class="section-heading"><div><p class="eyebrow">CATALOG</p><h1>Danh sách sản phẩm</h1><p><?= $total ?> sản phẩm <?= $q!==''?'phù hợp với “'.h($q).'”':'' ?></p></div></div>
<div class="product-grid"><?php foreach($products as $p): ?><article class="product-card"><a class="product-image" href="<?= h(url('detail')) ?>?id=<?= (int)$p['product_id'] ?>"><img src="<?= h(uploadUrl($p['image']??'')) ?>" onerror="this.onerror=null;this.src='<?= h(asset('images/product-placeholder.svg')) ?>'" alt="<?= h($p['product_name']) ?>"></a><div class="product-info"><p class="category"><?= h($p['cat_name']??'Sản phẩm') ?></p><h3><?= h($p['product_name']) ?></h3><strong><?= number_format((float)$p['price'],0,',','.') ?> ₫</strong><a href="<?= h(url('detail')) ?>?id=<?= (int)$p['product_id'] ?>">Xem chi tiết →</a></div></article><?php endforeach; ?></div>
<?php if($pages>1): ?><nav class="pagination"><?php for($i=1;$i<=$pages;$i++): ?><a class="<?= $i===$page?'active':'' ?>" href="?page=<?= $i ?>&q=<?= urlencode($q) ?>"><?= $i ?></a><?php endfor; ?></nav><?php endif; ?>
