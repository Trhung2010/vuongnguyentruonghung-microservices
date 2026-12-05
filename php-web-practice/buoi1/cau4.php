<?php
declare(strict_types=1);
require_once __DIR__.'/functions.php';
?>
<!doctype html><html lang="vi"><meta charset="utf-8"><title>Câu 4 - PHP</title><body><h1>Danh sách cơ bản</h1><ol><?php for($i=1;$i<=4;$i++): ?><li>Item <?= $i ?></li><?php endfor; ?></ol>
<h2>Danh sách lồng nhau</h2><ol><?php for($i=1;$i<=3;$i++): ?><li>Item <?= $i ?><ul><?php for($j=1;$j<=3;$j++): ?><li>Sub Item <?= $i ?>.<?= $j ?></li><?php endfor; ?></ul></li><?php endfor; ?></ol>
<h2>Chọn năm</h2><select><?php for($year=1900;$year<=2024;$year++): ?><option><?= $year ?></option><?php endfor; ?></select>
<h2>10 hình ảnh placeholder</h2><div style="display:grid;grid-template-columns:repeat(5,1fr);gap:8px"><?php for($i=1;$i<=10;$i++): ?><figure><img src="../buoi4/site/assets/images/product-placeholder.svg" alt="Hình <?= $i ?>" style="width:100%"><figcaption>Hình <?= $i ?></figcaption></figure><?php endfor; ?></div></body></html>
