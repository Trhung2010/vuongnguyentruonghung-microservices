<?php
declare(strict_types=1);
require_once __DIR__ . '/functions.php';

$name = 'Vương Nguyễn Trường Hưng';
$age = 20;
$hobbies = ['Lập trình', 'Xe máy', 'Công nghệ'];
define('SCHOOL_NAME', 'Cao đẳng Công Thương');

$math = 8.5;
$literature = 7.5;
?>
<!doctype html>
<html lang="vi">
<head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1"><title>Buổi 1 - PHP cơ bản</title>
<style>body{font:16px/1.6 system-ui;max-width:900px;margin:40px auto;padding:0 20px;color:#172033}section{padding:18px;margin:16px 0;border:1px solid #dbe2ea;border-radius:12px}code{background:#eef2f7;padding:2px 6px;border-radius:4px}</style></head>
<body>
<h1>Buổi 1 — PHP cơ bản</h1>
<section><h2>Thông tin cá nhân</h2>
<p>Họ tên: <?= e($name) ?></p><p>Tuổi: <?= $age ?></p>
<p>Sở thích: <?= e(implode(', ', $hobbies)) ?></p><p>Trường: <?= e(SCHOOL_NAME) ?></p></section>
<section><h2>Phép toán</h2>
<?php foreach (['Tổng' => $math + $literature, 'Hiệu' => $math - $literature, 'Tích' => $math * $literature, 'Thương' => $literature !== 0.0 ? $math / $literature : null] as $label => $value): ?>
<p><?= e($label) ?>: <?= $value === null ? 'Không thể chia cho 0' : number_format($value, 2, '.', ',') ?></p>
<?php endforeach; ?></section>
<section><h2>Hàm xử lý chuỗi</h2>
<p>normalString: <?= e(normalString('   lập trình   web php ')) ?></p>
<p>createAlias: <?= e(createAlias('Áo thun nam - Công nghệ 2026!')) ?></p></section>
<section><h2>Bài tập 3 — Hàm toán học</h2>
<?php $a = 5; $b = -3; $c = 6; ?>
<ul>
<li>Căn bậc hai của a: <?= sqrt($a) ?></li><li>a lũy thừa c: <?= $a ** $c ?></li>
<li>Giá trị tuyệt đối của b: <?= abs($b) ?></li><li>Chu vi hình tròn bán kính a: <?= number_format(2 * M_PI * $a, 2) ?></li>
<li>Diện tích hình tròn bán kính a: <?= number_format(M_PI * $a ** 2, 2) ?></li>
<li>Max / Min: <?= max($a,$b,$c) ?> / <?= min($a,$b,$c) ?></li>
<li>Số ngẫu nhiên 1–100: <?= random_int(1,100) ?></li></ul></section>
<section><h2>Bài tập 4 — Nội dung HTML động</h2>
<ol><?php for ($i=1;$i<=4;$i++): ?><li>Item <?= $i ?></li><?php endfor; ?></ol>
<ol><?php for ($i=1;$i<=3;$i++): ?><li>Item <?= $i ?><ul><?php for ($j=1;$j<=3;$j++): ?><li>Sub Item <?= $i ?>.<?= $j ?></li><?php endfor; ?></ul></li><?php endfor; ?></ol>
<label>Chọn năm <select><?php for ($year=1900;$year<=2024;$year++): ?><option><?= $year ?></option><?php endfor; ?></select></label>
<p>10 hình minh họa (dùng placeholder để không phụ thuộc file ảnh ngoài):</p>
<div style="display:grid;grid-template-columns:repeat(5,1fr);gap:8px"><?php for($i=1;$i<=10;$i++): ?><div style="background:#e8eef5;padding:25px 5px;text-align:center;border-radius:8px">Hình <?= $i ?></div><?php endfor; ?></div>
</section>
<p><a href="../buoi2/index.php">Sang Buổi 2 →</a></p>
</body></html>
