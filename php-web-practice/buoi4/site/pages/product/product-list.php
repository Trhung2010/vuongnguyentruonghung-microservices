<?php
declare(strict_types=1);

require_once __DIR__.'/../../../../buoi3/config/database.php';

$q = trim((string)($_GET['q'] ?? ''));
$q = substr($q, 0, 100);
$page = max(1, (int)($_GET['page'] ?? 1));
$perPage = 8;

$pdo = pdoConnection();
$where = ' WHERE p.status = 1 AND p.trash = 0';
$params = [];

if ($q !== '') {
    $where .= ' AND p.product_name LIKE :q';
    $params['q'] = '%'.$q.'%';
}

$count = $pdo->prepare('SELECT COUNT(*) FROM htsv_products p'.$where);
$count->execute($params);
$total = (int)$count->fetchColumn();

$pages = max(1, (int)ceil($total / $perPage));
$page = min($page, $pages);

$stmt = $pdo->prepare(
    'SELECT p.product_id, p.product_name, p.price, p.image, c.cat_name
     FROM htsv_products p
     LEFT JOIN htsv_categories c ON c.cat_id = p.cat_id'
    .$where.
    ' ORDER BY p.product_id LIMIT :limit OFFSET :offset'
);

foreach ($params as $key => $value) {
    $stmt->bindValue(':'.$key, $value, PDO::PARAM_STR);
}
$stmt->bindValue(':limit', $perPage, PDO::PARAM_INT);
$stmt->bindValue(':offset', ($page - 1) * $perPage, PDO::PARAM_INT);
$stmt->execute();
$products = $stmt->fetchAll();
?>
<div class="section-heading">
    <div>
        <p class="eyebrow">CATALOG</p>
        <h1>Danh sách sản phẩm</h1>
        <p><?= $total ?> sản phẩm <?= $q !== '' ? 'phù hợp với “'.h($q).'”' : '' ?></p>
    </div>
</div>
<?php if ($products === []): ?>
    <section class="text-page"><h2>Chưa có sản phẩm phù hợp</h2><p>Thử từ khóa khác hoặc quay lại sau.</p></section>
<?php else: ?>
    <div class="product-grid">
        <?php foreach ($products as $p): ?>
            <article class="product-card">
                <a class="product-image" href="<?= h(url('detail')) ?>?id=<?= (int)$p['product_id'] ?>">
                    <img src="<?= h(uploadUrl($p['image'] ?? '')) ?>" onerror="this.onerror=null;this.src='<?= h(asset('images/product-placeholder.svg')) ?>'" alt="<?= h($p['product_name']) ?>">
                </a>
                <div class="product-info">
                    <p class="category"><?= h($p['cat_name'] ?? 'Sản phẩm') ?></p>
                    <h3><?= h($p['product_name']) ?></h3>
                    <strong><?= number_format((float)$p['price'], 0, ',', '.') ?> ₫</strong>
                    <a href="<?= h(url('detail')) ?>?id=<?= (int)$p['product_id'] ?>">Xem chi tiết →</a>
                </div>
            </article>
        <?php endforeach; ?>
    </div>
<?php endif; ?>
<?php if ($pages > 1): ?>
    <nav class="pagination">
        <?php for ($i = 1; $i <= $pages; $i++): ?>
            <a class="<?= $i === $page ? 'active' : '' ?>" href="?page=<?= $i ?>&q=<?= urlencode($q) ?>"><?= $i ?></a>
        <?php endfor; ?>
    </nav>
<?php endif; ?>
