# PHP Web Practice — Buổi 1 đến Buổi 4

Project PHP độc lập với ứng dụng Spring Boot + React trong repository. Môi trường: Laragon, Apache, PHP 8.1+, MySQL 8+, VS Code.

## Tiến độ
- **Buổi 1:** PHP cơ bản, biến/hằng số, phép toán, hàm `normalString()`, `createAlias()`, danh sách HTML động.
- **Buổi 2:** Mảng, cấu trúc điều khiển, vòng lặp, xử lý mảng và giao diện shop mẫu.
- **Buổi 3:** Database, 9 bảng, seed thương hiệu/danh mục/100 sản phẩm/trang/liên kết, MySQLi, PDO, prepared statements và CRUD.
- **Buổi 4:** Cấu trúc project, config, `.htaccess`, routing, include/layout, danh sách/chi tiết sản phẩm và 2 biến thể template.

## Cài đặt và chạy
1. Copy thư mục `php-web-practice` vào `C:\laragon\www\`.
2. Bật Apache và MySQL trong Laragon.
3. Kiểm tra tài khoản MySQL trong `buoi3/config/database.php` (mặc định Laragon: user `root`, mật khẩu rỗng).
4. Mở `http://localhost/php-web-practice/buoi3/create_db.php` để tạo database `htsv_php_practice`.
5. Mở `http://localhost/php-web-practice/buoi3/create_tables.php` để tạo toàn bộ bảng.
6. Mở `http://localhost/php-web-practice/buoi3/seed.php` để thêm dữ liệu mẫu.
7. Mở `http://localhost/php-web-practice/buoi4/generate_images.php` để tạo 100 ảnh JPG `hinhsp_1.jpg` đến `hinhsp_100.jpg` (cần bật PHP GD).
8. Truy cập `http://localhost/php-web-practice/buoi4/`.

Có thể tạo virtual host Laragon cho thư mục `php-web-practice/buoi4`, sau đó truy cập domain .test tương ứng. Nếu URL ảo không chạy, bật Apache `mod_rewrite` và `AllowOverride All`.

## Trang kiểm tra
- Buổi 1: `/buoi1/test.php`, `/buoi1/cau2.php`, `/buoi1/cau3.php`, `/buoi1/cau4.php`.
- Buổi 2: `/buoi2/index.php`, `/buoi2/products.php`.
- Buổi 3: `/buoi3/Cau3.php`, `/buoi3/Cau5.php`, `/buoi3/crud_mysqli.php`, `/buoi3/crud_pdo.php`.
- Buổi 4: `/`, `/product`, `/detail?id=1`, `/about`, `/contact`; thêm `?template=2` để xem template thứ hai.

## Lưu ý
- Các file `create_*.php` là entry point tương thích tên bài; `create_tables.php` tạo toàn bộ schema theo thứ tự khóa ngoại.
- Các file `seed_*.php` gọi bộ seed chung `seed.php`; dữ liệu được thêm theo hướng có thể chạy lại.
- `Cau3.php` là bài đọc MySQLi; `Cau5.php` là bài đọc PDO. CRUD ghi dữ liệu nằm trong hai file riêng.
- Không chạy script tạo bảng/seed trên database có dữ liệu quan trọng.
- Workflow GitHub Actions có nhiệm vụ chạy `php -l` trên toàn bộ file PHP. Nếu Actions chưa được bật ở repository, cần bật trong tab Actions.
