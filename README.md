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


---

## 5. Lab 04 – Giao tiếp bất đồng bộ bằng RabbitMQ

### 5.1. Luồng nghiệp vụ

- **Producer:** Delivery Service.
- **Consumer:** Customer Service.
- **Nghiệp vụ:** Sau khi tạo đơn giao hàng thành công, Delivery Service gửi sự kiện `DeliveryCreatedEvent` dạng JSON. Customer Service nhận sự kiện và lưu một bản ghi thông báo vận đơn vào bảng `customer_delivery_notices`.
- **Giao tiếp đồng bộ Lab 03:** Delivery Service vẫn gọi Customer Service bằng `RestClient` để xác minh khách hàng trước khi tạo đơn.
- **Giao tiếp bất đồng bộ Lab 04:** RabbitMQ chuyển sự kiện từ Delivery Service sang Customer Service sau khi tạo đơn.

### 5.2. RabbitMQ topology

| Thành phần | Tên |
|---|---|
| Exchange | `delivery.events` (Direct, durable) |
| Routing Key | `delivery.created` |
| Queue | `customer.delivery-created.queue` (durable) |
| Dead-letter Exchange | `delivery.events.dlx` |
| Dead-letter Routing Key | `delivery.created.dead` |
| Dead-letter Queue | `customer.delivery-created.dlq` |
| Queue thực hành String | `lab04.string-demo.queue` |

Hai service khai báo topology tương ứng; RabbitMQ lưu message trong queue khi Customer Service Consumer tạm dừng. Message hợp lệ được ACK sau khi lưu vào database. Message không hợp lệ hoặc không tìm thấy khách hàng bị reject, không requeue vô hạn và được chuyển vào DLQ.

### 5.3. Cài đặt và chạy RabbitMQ trên Windows

Thực hiện theo tài liệu Lab 04: cài Erlang/OTP, RabbitMQ Server và bật Management Plugin. Mở giao diện quản trị tại `http://localhost:15672` (tài khoản mặc định `guest/guest`, chỉ dùng trên máy local).

RabbitMQ mặc định:
- AMQP: `localhost:5672`
- Management UI: `http://localhost:15672`

Có thể cấu hình kết nối bằng biến môi trường:
```env
RABBITMQ_HOST=localhost
RABBITMQ_PORT=5672
RABBITMQ_USERNAME=guest
RABBITMQ_PASSWORD=guest
RABBITMQ_CONSUMER_ENABLED=true
```

### 5.4. Kiểm thử String Message

Gửi request:
- Method: `POST`
- URL: `http://localhost:8082/api/demo/rabbitmq/string`
- Body: raw text, ví dụ `Lab 04 - Hello RabbitMQ`

Customer Service sẽ log message nhận được và tên Consumer Thread.

### 5.5. Kiểm thử JSON nghiệp vụ

1. Khởi động RabbitMQ.
2. Khởi động Customer Service (8081) và Delivery Service (8082).
3. Tạo đơn bằng `POST http://localhost:8082/api/deliveries` với JSON mẫu ở phần API phía trên.
4. Delivery Service kiểm tra khách hàng qua RestClient, lưu đơn và publish `DeliveryCreatedEvent`.
5. Customer Service nhận JSON, kiểm tra dữ liệu và khách hàng, sau đó lưu bản ghi thông báo.
6. Kiểm tra kết quả bằng `GET http://localhost:8081/api/customer-delivery-notices/customer/1`.
7. Trong RabbitMQ Management, quan sát Queue `customer.delivery-created.queue`, số Consumers, Ready, Unacked và message rate.

### 5.6. Kiểm thử khi Consumer tạm dừng

1. Dừng Customer Service hoặc đặt `RABBITMQ_CONSUMER_ENABLED=false` rồi khởi động lại Customer Service.
2. Tiếp tục gửi các request tạo đơn đến Delivery Service.
3. Quan sát Ready tăng trong Queue `customer.delivery-created.queue`; message chưa được xử lý vẫn nằm trong RabbitMQ.
4. Bật lại Consumer bằng `RABBITMQ_CONSUMER_ENABLED=true` và khởi động lại Customer Service.
5. Quan sát message được xử lý, Ready giảm về 0 và bản ghi xuất hiện qua API tra cứu thông báo.

### 5.7. Kiểm thử đồng thời và dữ liệu lỗi

- Gửi nhiều request tạo đơn liên tiếp hoặc đồng thời; quan sát Ready/Unacked/ACK trên RabbitMQ Management.
- Mỗi message có `eventId` riêng. Customer Service kiểm tra `eventId` để tránh ghi nhận trùng khi RabbitMQ giao lại message.
- Message sai dữ liệu hoặc tham chiếu khách hàng không tồn tại sẽ bị reject và chuyển vào dead-letter queue `customer.delivery-created.dlq`.

### 5.8. Chạy kiểm thử tự động

Mỗi service dùng H2 trong test profile, không cần MySQL, SQL Server hoặc RabbitMQ đang chạy để thực hiện context test:
```powershell
cd backend/customer-service
.\\mvnw.cmd clean verify

cd ..\\delivery-service
.\\mvnw.cmd clean verify
```

GitHub Actions workflow `.github/workflows/java-microservices.yml` tự động chạy `clean verify` cho cả hai service khi có pull request hoặc push liên quan.
