<?php
declare(strict_types=1);
$target=__DIR__.'/upload';
if(!extension_loaded('gd')){http_response_code(500);exit('PHP GD chưa được bật. Mở Laragon > PHP > Extensions và bật gd, sau đó chạy lại.');}
if(!is_dir($target)&&!mkdir($target,0775,true)&&!is_dir($target))throw new RuntimeException('Không tạo được thư mục upload.');
for($i=1;$i<=100;$i++){
 $im=imagecreatetruecolor(640,480);
 $bg=imagecolorallocate($im,238,242,247);$panel=imagecolorallocate($im,203,213,225);$ink=imagecolorallocate($im,51,65,85);$accent=imagecolorallocate($im,15,118,110);
 imagefilledrectangle($im,0,0,639,479,$bg);imagefilledrectangle($im,190,90,450,350,$panel);imagefilledellipse($im,280,180,55,55,$accent);imagefilledrectangle($im,250,230,390,270,$accent);
 imagestring($im,5,250,385,'HTSV PRODUCT '.$i,$ink);
 imagejpeg($im,$target.'/hinhsp_'.$i.'.jpg',88);imagedestroy($im);
}
echo 'Đã tạo 100 ảnh JPG tại buoi4/upload/ với tên hinhsp_1.jpg đến hinhsp_100.jpg.';
