<?php
declare(strict_types=1);
require_once __DIR__ . '/functions.php';
$name = 'Sinh viên PHP';
$age = 20;
define('COLLEGE', 'Cao đẳng Công Thương');
$math = 8;
$literature = 7;
?>
<!doctype html><html lang="vi"><meta charset="utf-8"><title>Câu 2</title><body>
<h1>Thông tin cá nhân</h1><p><?= e($name) ?> — <?= $age ?> tuổi</p><p><?= e(COLLEGE) ?></p>
<h2>Toán và Văn</h2><ul>
<li>Tổng: <?= $math + $literature ?></li><li>Hiệu: <?= $math - $literature ?></li>
<li>Tích: <?= $math * $literature ?></li><li>Thương: <?= $literature ? $math / $literature : 'Không xác định' ?></li>
</ul></body></html>
