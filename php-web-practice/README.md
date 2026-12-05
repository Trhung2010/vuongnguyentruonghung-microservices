# PHP Web Practice — Buổi 1 đến Buổi 4

Project thực hành PHP độc lập với dự án Microservices hiện có. Môi trường mục tiêu: Laragon, Apache, PHP 8.1+, MySQL 8+, VS Code.

## Tiến độ
- Buổi 1: PHP cơ bản, hàm xử lý chuỗi, alias tiếng Việt, bài tập HTML động.
- Buổi 2: Mảng, cấu trúc điều khiển, duyệt/lọc/sắp xếp dữ liệu, danh sách sản phẩm.
- Buổi 3: MySQL, MySQLi, PDO, prepared statements, CRUD, dữ liệu mẫu.
- Buổi 4: Cấu trúc project, routing bằng .htaccess, layout/include, template.

## Chạy project
1. Copy thư mục `php-web-practice` vào `C:\laragon\www\`.
2. Bật Apache và MySQL trong Laragon.
3. Tạo database bằng cách mở `buoi3/create_db.php` trên trình duyệt (sửa thông tin kết nối trong `buoi3/config/database.php` trước).
4. Mở lần lượt các script tạo bảng và seed trong thư mục `buoi3`.
5. Truy cập `http://php-web-practice.test/buoi4/` nếu đã tạo virtual host, hoặc `http://localhost/php-web-practice/buoi4/`.

Không chạy các script tạo bảng/seed trên database có dữ liệu quan trọng. Các script seed có kiểm tra dữ liệu hiện hữu và dùng khóa duy nhất để tránh nhân bản dữ liệu.
