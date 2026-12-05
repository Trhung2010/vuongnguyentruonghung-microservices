<?php
declare(strict_types=1);

require_once __DIR__.'/../../../../buoi3/config/database.php';

$id = filter_input(INPUT_GET, 'id', FILTER_VALIDATE_INT);
if ($id === false || $id === null || $id < 1) {
    http_response_code(404);
    ?>
    <section class="text-page">
        <h1>404 — Không tìm thấy sản phẩm</h1>
        <p>ID sản phẩm không hợp lệ.</p>
        <a class="button" href="<?= h(url('product')) ?>">Quay lại danh sách</a>
    </section>
    <?php
    return;
}

$pdo = pdoConnection();
$stmt = $pdo->prepare(
    'SELECT p.*, c.cat_name, b.brand_name
     FROM htsv_products p
     LEFT JOIN htsv_categories c ON c.cat_id = p.cat_id
     LEFT JOIN htsv_brands b ON b.brand_id = p.brand_id
     WHERE p.product_id = :id AND p.status = 1 AND p.trash = 0'
);
$stmt->execute(['id' => $id]);
$product = $stmt->fetch();

if (!$product) {
    http_response_code(404);
    ?>
    <section class="text-page">
        <h1>404 — Không tìm thấy sản phẩm</h1>
        <p>Sản phẩm có thể đã bị xóa hoặc không còn được hiển thị.</p>
        <a class="button" href="<?= h(url('product')) ?>">Quay lại danh sách</a>
    </section>
    <?php
    return;
}
?>
<a class="back-link" href="<?= h(url('product')) ?>">← Quay lại danh sách</a>
<article class="detail-card">
    <div class="detail-image">
        <img src="<?= h(uploadUrl($product['image'] ?? '')) ?>" onerror="this.onerror=null;this.src='<?= h(asset('images/product-placeholder.svg')) ?>'" alt="<?= h($product['product_name']) ?>">
    </div>
    <div>
        <p class="eyebrow"><?= h($product['cat_name'] ?? 'Sản phẩm') ?></p>
        <h1><?= h($product['product_name']) ?></h1>
        <p class="price-large"><?= number_format((float)$product['price'], 0, ',', '.') ?> ₫</p>
        <p><?= h($product['detail'] ?? 'Thông tin đang được cập nhật.') ?></p>
        <p>Thương hiệu: <?= h($product['brand_name'] ?? 'Đang cập nhật') ?></p>
        <a class="button" href="<?= h(url('contact')) ?>">Liên hệ mua hàng</a>
    </div>
</article>
