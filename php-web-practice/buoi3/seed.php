<?php
declare(strict_types=1);

require_once __DIR__ . '/config/database.php';
require_once __DIR__ . '/../buoi1/functions.php';

$db = mysqliConnection();
$db->begin_transaction();

try {
    // Một thương hiệu chính duy nhất cho bộ dữ liệu thực hành.
    $brandName = 'HTSV Store';
    $brandAlias = 'htsv-store';
    $brandStmt = $db->prepare(
        'INSERT IGNORE INTO htsv_brands (brand_name, alias, status) VALUES (?, ?, 1)'
    );
    $brandStmt->bind_param('ss', $brandName, $brandAlias);
    $brandStmt->execute();

    $brandResult = $db->query(
        "SELECT brand_id FROM htsv_brands WHERE alias = 'htsv-store' LIMIT 1"
    );
    $primaryBrand = $brandResult->fetch_assoc();
    if (!$primaryBrand) {
        throw new RuntimeException('Không thể tạo thương hiệu HTSV Store.');
    }
    $primaryBrandId = (int)$primaryBrand['brand_id'];

    // Chuyển dữ liệu seed cũ về thương hiệu chính trước khi xóa các bản ghi thừa.
    $moveProducts = $db->prepare('UPDATE htsv_products SET brand_id = ?');
    $moveProducts->bind_param('i', $primaryBrandId);
    $moveProducts->execute();

    $deleteOtherBrands = $db->prepare('DELETE FROM htsv_brands WHERE brand_id <> ?');
    $deleteOtherBrands->bind_param('i', $primaryBrandId);
    $deleteOtherBrands->execute();

    $categories = ['Điện thoại', 'Laptop', 'Âm thanh', 'Phụ kiện'];
    $catStmt = $db->prepare(
        'INSERT IGNORE INTO htsv_categories (cat_name, alias, parent_id, trash, status)
         VALUES (?, ?, 0, 0, 1)'
    );
    foreach ($categories as $name) {
        $alias = createAlias($name);
        $catStmt->bind_param('ss', $name, $alias);
        $catStmt->execute();
    }

    $catIds = [];
    $result = $db->query('SELECT cat_id, alias FROM htsv_categories');
    while ($row = $result->fetch_assoc()) {
        $catIds[$row['alias']] = (int)$row['cat_id'];
    }
    if ($catIds === []) {
        throw new RuntimeException('Không có danh mục để tạo sản phẩm.');
    }
    $categoryIds = array_values($catIds);

    $productStmt = $db->prepare(
        'INSERT IGNORE INTO htsv_products
         (product_name, alias, cat_id, brand_id, detail, price, image, trash, status)
         VALUES (?, ?, ?, ?, ?, ?, ?, 0, 1)'
    );

    for ($i = 1; $i <= 100; $i++) {
        $catId = $categoryIds[($i - 1) % count($categoryIds)];
        $name = 'Sản phẩm thực hành '.$i;
        $alias = 'san-pham-thuc-hanh-'.$i;
        $detail = 'Dữ liệu mẫu được tạo tự động để thực hành truy vấn và CRUD.';
        $price = 150000 + ($i * 12500);
        $image = 'hinhsp_'.$i.'.jpg';

        $productStmt->bind_param(
            'ssiisds',
            $name,
            $alias,
            $catId,
            $primaryBrandId,
            $detail,
            $price,
            $image
        );
        $productStmt->execute();
    }

    $pages = [
        ['Giới thiệu', 'Thông tin giới thiệu cửa hàng.'],
        ['Chính sách', 'Chính sách mua hàng và đổi trả.'],
        ['Bảo hành', 'Thông tin bảo hành sản phẩm.'],
        ['Liên hệ', 'Thông tin liên hệ cửa hàng.'],
    ];
    $pageStmt = $db->prepare(
        'INSERT INTO htsv_pages (title, content, status)
         SELECT ?, ?, 1 WHERE NOT EXISTS (SELECT 1 FROM htsv_pages WHERE title = ?)'
    );
    foreach ($pages as [$title, $content]) {
        $pageStmt->bind_param('sss', $title, $content, $title);
        $pageStmt->execute();
    }

    $links = [
        ['Trang chủ', '/'],
        ['Sản phẩm', '/buoi4/product'],
        ['Giới thiệu', '/buoi4/about'],
        ['Liên hệ', '/buoi4/contact'],
    ];
    $linkStmt = $db->prepare(
        "INSERT INTO htsv_links (title, position, link, display_order, status)
         SELECT ?, 'navbar', ?, ?, 1
         WHERE NOT EXISTS (SELECT 1 FROM htsv_links WHERE title = ?)"
    );
    foreach ($links as $index => [$title, $url]) {
        $order = $index + 1;
        $linkStmt->bind_param('ssis', $title, $url, $order, $title);
        $linkStmt->execute();
    }

    $db->commit();
    echo 'Seed hoàn tất: 1 thương hiệu, 4 danh mục, 100 sản phẩm, 4 trang và 4 liên kết.';
} catch (Throwable $e) {
    $db->rollback();
    throw $e;
}
