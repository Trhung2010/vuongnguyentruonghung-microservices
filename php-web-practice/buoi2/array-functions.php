<?php
declare(strict_types=1);

function productCategories(): array
{
    return [
        ['catId'=>1,'catName'=>'Điện thoại'],
        ['catId'=>2,'catName'=>'Laptop'],
        ['catId'=>3,'catName'=>'Phụ kiện'],
    ];
}

function demoArrayOperations(): array
{
    $first = ['Táo','Nho','Cam','Táo'];
    $second = ['Chuối','Nho'];
    return [
        'count'=>count($first),
        'merged'=>array_merge($first,$second),
        'unique'=>array_values(array_unique($first)),
        'diff'=>array_values(array_diff($first,$second)),
        'frequency'=>array_count_values($first),
        'search'=>array_search('Cam',$first,true),
        'is_array'=>is_array($first),
    ];
}

/** Bộ lọc sản phẩm có whitelist cho trường sắp xếp. */
function filterProducts(array $products, string $keyword = '', string $sort = 'name'): array
{
    $filtered = array_filter($products, static function(array $product) use ($keyword): bool {
        return $keyword === '' || stripos($product['name'], $keyword) !== false;
    });
    $sortMap = ['name'=>'name','price'=>'price'];
    $field = $sortMap[$sort] ?? 'name';
    usort($filtered, static fn(array $a,array $b): int => $a[$field] <=> $b[$field]);
    return array_values($filtered);
}
