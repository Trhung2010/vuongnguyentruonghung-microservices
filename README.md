# Hệ thống Quản lý Vận chuyển & Giao hàng (FastShip Express)

Đồ án thực hành **Lab 01 – Lab 05 (Hoàn thiện Giai đoạn 1) – Lập trình Web 3 (Spring Boot & Microservices)**.

## 1. Thông tin sinh viên & Đề tài
- **Sinh viên thực hiện:** Vương Nguyễn Trường Hưng
- **Đề tài:** Quản lý vận chuyển / giao hàng (FastShip Express)
- **Tài liệu & Kiểm thử (Lab 05):** Xem thư mục `docs/`
  - `docs/VuongNguyenTruongHung_MS_V2.docx`: Tài liệu phân tích & thiết kế hệ thống V2
  - `docs/VuongNguyenTruongHung_MSSV.xlsx`: File Excel tự kiểm thử (CRUD, Technical, Business)
  - `docs/VuongNguyenTruongHung_MSSV_HoTenSinhVienKiemTra.xlsx`: Mẫu file kiểm tra chéo
  - `docs/FastShip_Microservices_Lab05.postman_collection.json`: Postman Collection mẫu

---

## 2. Danh sách Microservices, Port và Database

| STT | Service | Port | Database | Chức năng chính |
| --- | --- | --- | --- | --- |
| 1 | `customer-service` | `8081` | MySQL (`customer_db`) | Quản lý khách hàng & sổ địa chỉ lấy hàng |
| 2 | `delivery-service` | `8082` | SQL Server (`delivery_db`) | Quản lý gói dịch vụ, đơn giao hàng, Scheduler nhắc đơn |
| 3 | `driver-service` | `8083` | MySQL (`driver_db`) | Quản lý tài xế, phương tiện, khu vực, trạng thái sẵn sàng |
| 4 | `assignment-service` | `8084` | SQL Server (`assignment_db`) | Điều phối & phân công tài xế giao hàng |
| 5 | `payment-service` | `8085` | MySQL (`payment_db`) | Quản lý hóa đơn, đối soát phí vận chuyển & tiền thu hộ COD |
| 6 | `frontend` | `5173` | — | Giao diện ReactJS (Client & Admin) + Mock Authentication |

---

## 3. Công nghệ sử dụng
- **Backend:** Java 21, Spring Boot 4.1.1, Spring WebMVC, Spring Data JPA, Jakarta Bean Validation, RestClient, Spring AMQP (RabbitMQ), `@Scheduled`, SLF4J/Logback (`logs/<service>.log`), `springboot4-dotenv`.
- **Database:** MySQL (`customer_db`, `driver_db`, `payment_db`) & MS SQL Server (`delivery_db`, `assignment_db`). Script SQL nằm trong thư mục `database/`.
- **Message Broker:** RabbitMQ (`delivery.exchange` – TopicExchange, `JacksonJsonMessageConverter`, chống trùng lặp message qua bảng `processed_events`).
- **Frontend:** ReactJS 19, Vite, Axios, React Router DOM, Mock Authentication (`frontend/src/services/authService.js`).

---

## 4. Các chức năng và quy trình nghiệp vụ đã hoàn thành

### Chức năng CRUD & Tìm kiếm/Phân trang
- CRUD Khách hàng & Sổ địa chỉ (`customer-service`), Gói dịch vụ & Đơn giao hàng (`delivery-service`), Tài xế (`driver-service`), Phiếu phân công (`assignment-service`), Hóa đơn thanh toán (`payment-service`).
- Tìm kiếm, lọc trạng thái và phân trang (`/search`) cùng Validation + Exception Handling tập trung (`GlobalExceptionHandler`).

### Quy trình nghiệp vụ liên Microservices (RestClient + RabbitMQ)
1. **Tạo đơn giao hàng:** `delivery-service` gọi `customer-service` qua `RestClient` kiểm tra khách hàng `ACTIVE` & địa chỉ lấy hàng → lưu đơn `PENDING` → phát sự kiện `delivery.created` qua **RabbitMQ** để `assignment-service` tạo phiếu `WAITING_ASSIGNMENT` và `payment-service` tạo hóa đơn `UNPAID` tự động.
2. **Phân công tài xế:** `assignment-service` gọi `delivery-service` & `driver-service` qua `RestClient` để xác thực đơn hợp lệ và tài xế `AVAILABLE` → đổi trạng thái tài xế sang `BUSY` → phát sự kiện `assignment.assigned` qua **RabbitMQ** để `delivery-service` cập nhật đơn sang `CONFIRMED`.
3. **Cập nhật trạng thái / Hoàn thành / Hủy đơn & Thanh toán:** Khi đơn đổi trạng thái (`IN_TRANSIT`, `DELIVERED`, `CANCELLED`), `delivery-service` phát `delivery.status.changed` qua **RabbitMQ** để `assignment-service` hoàn tất/hủy phân công và giải phóng tài xế (`AVAILABLE`), đồng thời `payment-service` hủy/hoàn tiền hóa đơn nếu đơn bị hủy. Khi xác nhận thu tiền (`PATCH /api/payments/{id}/pay`), `payment-service` xác thực lại trạng thái đơn qua `RestClient`.
4. **Tác vụ định kỳ (`@Scheduled`):** `DeliveryReminderScheduler` quét các đơn `PENDING` định kỳ (hoặc kích hoạt qua `POST /api/deliveries/scheduler/run`) và gửi thông điệp nhắc nhở vào RabbitMQ (`delivery.reminder`).

---

## 5. Hướng dẫn chạy nhanh
1. Khởi động MySQL, SQL Server (chạy `database/delivery_db.sql` và `database/assignment_db.sql` nếu chưa tạo DB rỗng), và RabbitMQ Server (`localhost:5672`, user `guest`/`guest`).
2. Tạo file `.env` từ `.env.example` trong từng service (`backend/*/.env`) và `frontend/.env`.
3. Chạy lần lượt 5 backend services:
   ```powershell
   cd backend/customer-service; .\mvnw.cmd spring-boot:run
   cd backend/delivery-service; .\mvnw.cmd spring-boot:run
   cd backend/driver-service; .\mvnw.cmd spring-boot:run
   cd backend/assignment-service; .\mvnw.cmd spring-boot:run
   cd backend/payment-service; .\mvnw.cmd spring-boot:run
   ```
4. Chạy Frontend:
   ```powershell
   cd frontend
   npm install
   npm run dev
   ```
   - Client: `http://localhost:5173/`
   - Admin: `http://localhost:5173/admin`
