<?php
declare(strict_types=1);
require_once __DIR__ . '/functions.php';
$a=5; $b=-3; $c=6;
$perimeter=2*M_PI*$a; $area=M_PI*($a**2);
?>
<!doctype html><html lang="vi"><meta charset="utf-8"><title>Câu 3</title><body><h1>Bài thực hành 3</h1>
<ul><li>sqrt(a): <?= sqrt($a) ?></li><li>a^c: <?= $a**$c ?></li><li>abs(b): <?= abs($b) ?></li>
<li>Chu vi: <?= number_format($perimeter,2,'.',',') ?></li><li>Diện tích: <?= number_format($area,2,'.',',') ?></li>
<li>Max: <?= max($a,$b,$c) ?></li><li>Min: <?= min($a,$b,$c) ?></li><li>Random: <?= random_int(1,100) ?></li></ul>
<p><?= e(normalString('  lập trình web php  ')) ?></p><p><?= e(createAlias('Điện thoại thông minh - Việt Nam')) ?></p></body></html>
