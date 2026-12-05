<?php
declare(strict_types=1);
require_once __DIR__ . '/../buoi1/functions.php';
require_once __DIR__ . '/array-functions.php';

$fruits = ['Táo','Ổi','Nho','Cam','Xoài'];
$category = ['catId'=>1,'catName'=>'Software'];
$categories = productCategories();
$matrix = [
 ['catId'=>1,'catName'=>'Điện thoại','products'=>['Android','iPhone']],
 ['catId'=>2,'catName'=>'Laptop','products'=>['Ultrabook','Gaming']],
];
$ops = demoArrayOperations();
$age = 20;
$day = 3;
$loopValues = [];
for($i=0;$i<10;$i++) {
    if($i===5) continue;
    if($i===8) break;
    $loopValues[]=$i;
}
?>
<!doctype html><html lang="vi"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>Buổi 2 - Mảng và điều khiển</title>
<style>body{font:16px/1.6 system-ui;max-width:1000px;margin:36px auto;padding:0 20px;color:#172033}section{border:1px solid #dce3ec;border-radius:12px;padding:18px;margin:16px 0}pre{background:#f2f5f9;padding:12px;overflow:auto}</style></head><body>
<h1>Buổi 2 — Cấu trúc điều khiển và mảng</h1>
<section><h2>1. Mảng chỉ mục</h2><p><?= e(implode(', ',$fruits)) ?></p><h2>Mảng kết hợp</h2><p><?= e($category['catName']) ?> (ID <?= $category['catId'] ?>)</p>
<h2>Mảng nhiều chiều</h2><ol><?php foreach($matrix as $row): ?><li><?= e($row['catName']) ?>: <?= e(implode(', ',$row['products'])) ?></li><?php endforeach; ?></ol></section>
<section><h2>2. Duyệt mảng bằng for và foreach</h2><p>For: <?php for($i=0;$i<count($fruits);$i++) echo e($fruits[$i]).($i<count($fruits)-1?', ':''); ?></p>
<p>Foreach:</p><ul><?php foreach($categories as $item): ?><li><?= e($item['catId']) ?>. <?= e($item['catName']) ?></li><?php endforeach; ?></ul></section>
<section><h2>3. Hàm xử lý mảng</h2><pre><?php echo e(print_r($ops,true)); ?></pre></section>
<section><h2>4. If / elseif / else và switch</h2><p><?php if($age<18): ?>Chưa đủ tuổi<?php elseif($age===18): ?>Vừa đủ tuổi<?php else: ?>Đã đủ tuổi<?php endif; ?></p>
<p><?php switch($day){case 1: echo 'Thứ hai';break;case 2: echo 'Thứ ba';break;case 3: echo 'Thứ tư';break;default: echo 'Ngày khác';} ?></p></section>
<section><h2>5. For, while, do-while, break, continue</h2><p>For: <?= e(implode(', ',$loopValues)) ?></p>
<p>While: <?php $n=1;while($n<=3){echo $n.' ';$n++;} ?></p>
<p>Do-while: <?php $n=1;do{echo $n.' ';$n++;}while($n<=3); ?></p></section>
<section><h2>6. Kiểm tra biến</h2><p>isset($category): <?= isset($category)?'true':'false' ?></p><p>empty(''): <?= empty('')?'true':'false' ?></p><p>in_array('Nho'): <?= in_array('Nho',$fruits,true)?'true':'false' ?></p></section>
<p><a href="../buoi1/index.php">← Buổi 1</a> | <a href="../buoi3/index.php">Sang Buổi 3 →</a></p>
</body></html>
