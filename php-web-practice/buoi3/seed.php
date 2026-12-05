<?php
declare(strict_types=1);
require_once __DIR__ . '/config/database.php';
require_once __DIR__ . '/../buoi1/functions.php';
$db = mysqliConnection();
$db->begin_transaction();
try {
    $brands = [['Apple','apple'],['Samsung','samsung'],['Lenovo','lenovo'],['Logitech','logitech']];
    $brandStmt = $db->prepare('INSERT IGNORE INTO htsv_brands (brand_name,alias,status) VALUES (?,?,1)');
    foreach($brands as [$name,$alias]) $brandStmt->bind_param('ss',$name,$alias) && $brandStmt->execute();

    $categories = ['Điện thoại','Laptop','Âm thanh','Phụ kiện'];
    $catStmt = $db->prepare('INSERT IGNORE INTO htsv_categories (cat_name,alias,parent_id,trash,status) VALUES (?,?,0,0,1)');
    foreach($categories as $name) { $alias=createAlias($name); $catStmt->bind_param('ss',$name,$alias); $catStmt->execute(); }

    $brandIds=[]; $res=$db->query('SELECT brand_id,alias FROM htsv_brands');
    while($row=$res->fetch_assoc()) $brandIds[$row['alias']] = (int)$row['brand_id'];
    $catIds=[]; $res=$db->query('SELECT cat_id,alias FROM htsv_categories');
    while($row=$res->fetch_assoc()) $catIds[$row['alias']] = (int)$row['cat_id'];

    $productStmt=$db->prepare('INSERT IGNORE INTO htsv_products (product_name,alias,cat_id,brand_id,detail,price,image,trash,status) VALUES (?,?,?,?,?,?,?,0,1)');
    for($i=1;$i<=100;$i++) {
        $categoryNames=array_values($catIds); $brandValues=array_values($brandIds);
        $catId=$categoryNames[($i-1)%count($categoryNames)];
        $brandId=$brandValues[($i-1)%count($brandValues)];
        $name='Sản phẩm thực hành '.$i;
        $alias='san-pham-thuc-hanh-'.$i;
        $detail='Dữ liệu mẫu được tạo tự động để thực hành truy vấn và CRUD.';
        $price=150000 + ($i*12500);
        $image='product-placeholder.svg';
        $productStmt->bind_param('ss iidss',$name,$alias,$catId,$brandId,$detail,$price,$image);
        $productStmt->execute();
    }

    $pages=[['Giới thiệu','Thông tin giới thiệu cửa hàng.'],['Chính sách','Chính sách mua hàng và đổi trả.'],['Bảo hành','Thông tin bảo hành sản phẩm.'],['Liên hệ','Thông tin liên hệ cửa hàng.']];
    $pageStmt=$db->prepare('INSERT INTO htsv_pages (title,content,status) SELECT ?,?,1 WHERE NOT EXISTS (SELECT 1 FROM htsv_pages WHERE title=?)');
    foreach($pages as [$title,$content]) { $pageStmt->bind_param('sss',$title,$content,$title); $pageStmt->execute(); }
    $links=[['Trang chủ','/'],['Sản phẩm','/buoi4/product'],['Giới thiệu','/buoi4/about'],['Liên hệ','/buoi4/contact']];
    $linkStmt=$db->prepare('INSERT INTO htsv_links (title,position,link,display_order,status) SELECT ?,\'navbar\',?,?,1 WHERE NOT EXISTS (SELECT 1 FROM htsv_links WHERE title=?)');
    foreach($links as $index=>$item) { [$title,$url]=$item; $order=$index+1; $linkStmt->bind_param('ssis',$title,$url,$order,$title); $linkStmt->execute(); }
    $db->commit();
    echo 'Seed hoàn tất: thương hiệu, 4 danh mục, 100 sản phẩm, 4 trang và 4 liên kết.';
} catch(Throwable $e) {
    $db->rollback();
    throw $e;
}
