<?php
declare(strict_types=1);
require_once __DIR__.'/config.php';
require_once __DIR__.'/route.php';
$requestPath=parse_url($_SERVER['REQUEST_URI']??'/',PHP_URL_PATH)?:'/';
if(BASE_URL!=='' && str_starts_with($requestPath,BASE_URL)) $requestPath=substr($requestPath,strlen(BASE_URL));
$route='/'.trim($requestPath,'/');
if($route!=='/') $route=trim($route,'/');
if(!array_key_exists($route,$routes)) {
 http_response_code(404); $title='Không tìm thấy trang';
 ob_start(); ?><section class="text-page"><h1>404 — Không tìm thấy trang</h1><p>Đường dẫn bạn truy cập không tồn tại.</p><a class="button" href="<?= h(url('/')) ?>">Về trang chủ</a></section><?php $content=ob_get_clean();
} else {
 $title=match($route){'product'=>'Sản phẩm','detail'=>'Chi tiết sản phẩm','about'=>'Giới thiệu','contact'=>'Liên hệ',default=>'Trang chủ'};
 ob_start(); require $routes[$route]; $content=ob_get_clean();
}
$layout=(($_GET['template']??'')==='2')?LAYOUTS_DIR.'/layout2.php':LAYOUTS_DIR.'/layout1.php';
require $layout;
