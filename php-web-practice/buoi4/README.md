# Buổi 4 — Routing, layout và template

- `config.php`: khai báo đường dẫn project, site, pages, layouts, includes, assets, upload và helper URL.
- `.htaccess`: rewrite URL ảo về `index.php`.
- `route.php`: ánh xạ route sang page PHP.
- `index.php`: đọc URL, chọn page, capture nội dung bằng output buffering rồi gọi layout.
- `site/includes`: header, search, sidebar, footer.
- `site/layouts`: layout1 và layout2.
- `site/pages`: home, product list/detail, about, contact.

URL kiểm tra: `/`, `/product`, `/detail?id=1`, `/about`, `/contact`. Thêm `?template=2` để xem giao diện template thứ hai.

Laragon: bật Apache mod_rewrite và AllowOverride All. Kết nối MySQL dùng cấu hình ở `../buoi3/config/database.php`.
