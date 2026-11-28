# Hệ thống Quản lý Vận chuyển & Giao hàng (Spring Boot Microservices + ReactJS)

Đồ án thực hành **Lab 02 & Lab 03 – Lập trình Web 3 (Spring Boot & Microservices)**.

## 1. Cấu trúc thư mục

```text
vuongnguyentruonghung-microservices/
├── backend/
│   ├── customer-service/       # Port 8081 - MySQL (customer_db)
│   └── delivery-service/       # Port 8082 - SQL Server (delivery_db)
├── database/
│   ├── customer_db.sql         # Script tạo DB & dữ liệu mẫu Customer Service
│   └── delivery_db.sql         # Script tạo DB & dữ liệu mẫu Delivery Service
├── frontend/                   # Port 5173 - ReactJS (Vite + Axios + React Router)
├── .gitignore
└── README.md
```

---

## 2. Cấu hình Database & Biến môi trường (`.env`)

### Service 1: `customer-service` (MySQL - Port `8081`)
- Database `customer_db` sẽ tự động được tạo nếu chưa tồn tại (`createDatabaseIfNotExist=true`).
- Cập nhật thông tin đăng nhập MySQL trong `backend/customer-service/.env`:
  ```env
  MYSQL_USER=root
  MYSQL_PASSWORD=mat_khau_mysql_cua_ban
  ```

### Service 2: `delivery-service` (MS SQL Server - Port `8082`)
- **Bắt buộc tạo Database `delivery_db` trước** trên SQL Server (có thể chạy file `database/delivery_db.sql` hoặc lệnh `CREATE DATABASE delivery_db;`).
- Nếu dùng SQL Server Express (`SQLEXPRESS`), thêm `;instanceName=SQLEXPRESS` vào `spring.datasource.url` trong `backend/delivery-service/src/main/resources/application.properties`.
- Cập nhật thông tin đăng nhập SQL Server trong `backend/delivery-service/.env`:
  ```env
  SQLSERVER_USER=sa
  SQLSERVER_PASSWORD=mat_khau_sqlserver_cua_ban
  ```

> Khi khởi động lần đầu với DB rỗng, `DataInitializer` sẽ tự động chèn dữ liệu mẫu (khách hàng, địa chỉ, gói dịch vụ và đơn giao hàng mẫu).

---

## 3. Hướng dẫn chạy ứng dụng

### Chạy Backend
Mở 2 terminal riêng biệt:

**Terminal 1 – Customer Service (8081):**
```powershell
cd backend/customer-service
.\mvnw.cmd spring-boot:run
```

**Terminal 2 – Delivery Service (8082):**
```powershell
cd backend/delivery-service
.\mvnw.cmd spring-boot:run
```

### Chạy Frontend ReactJS (5173)
**Terminal 3 – Frontend:**
```powershell
cd frontend
npm run dev
```
Truy cập trình duyệt:
- Giao diện Khách hàng (Client): `http://localhost:5173/`
- Giao diện Quản trị (Admin): `http://localhost:5173/admin`

---

## 4. Danh sách RESTful API chính

### Customer Service (`http://localhost:8081`)
- `GET /api/customers`, `GET /api/customers/{id}`, `POST /api/customers`, `PUT /api/customers/{id}`, `DELETE /api/customers/{id}`
- `GET /api/customer-addresses`, `GET /api/customer-addresses/{id}`, `GET /api/customer-addresses/customer/{customerId}`, `POST /api/customer-addresses`, `PUT /api/customer-addresses/{id}`, `DELETE /api/customer-addresses/{id}`

### Delivery Service (`http://localhost:8082`)
- `GET /api/service-types`, `GET /api/service-types/{id}`, `POST /api/service-types`, `PUT /api/service-types/{id}`, `DELETE /api/service-types/{id}`
- `GET /api/deliveries`, `GET /api/deliveries/{id}`, `GET /api/deliveries/tracking/{trackingCode}`, `GET /api/deliveries/customer/{customerId}`
- `GET /api/deliveries/customer-check/{customerId}` *(Kiểm tra giao tiếp RestClient sang Customer Service)*
- `POST /api/deliveries` *(Nghiệp vụ liên Microservice: gọi Customer Service kiểm tra khách hàng, tính phí vận chuyển và lưu đơn)*
- `PUT /api/deliveries/{id}`, `PATCH /api/deliveries/{id}/status`, `DELETE /api/deliveries/{id}`

### Mẫu Request kiểm thử bằng Postman (`POST http://localhost:8082/api/deliveries`)
```json
{
  "customerId": 1,
  "customerAddressId": 1,
  "serviceTypeId": 2,
  "receiverName": "Lê Minh Tâm",
  "receiverPhone": "0912345678",
  "deliveryAddress": "250 Cách Mạng Tháng 8, Quận 3, TP. Hồ Chí Minh",
  "packageDescription": "Hộp linh kiện điện tử",
  "weightKg": 2.5,
  "codAmount": 450000,
  "note": "Gọi trước khi giao"
}
```
