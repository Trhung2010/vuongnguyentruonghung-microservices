-- Script tao Database va du lieu mau cho Customer Service (MySQL)
SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS customer_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE customer_db;

-- Luu y: Bang se duoc Hibernate/JPA tu dong tao khi chay Spring Boot (ddl-auto=update),
-- hoac co the chay truc tiep script ben duoi.

CREATE TABLE IF NOT EXISTS customers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    phone VARCHAR(20) NOT NULL UNIQUE,
    email VARCHAR(120),
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS customer_addresses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    label VARCHAR(50),
    recipient_name VARCHAR(120) NOT NULL,
    recipient_phone VARCHAR(20) NOT NULL,
    street_address VARCHAR(255) NOT NULL,
    ward VARCHAR(100),
    district VARCHAR(100),
    city VARCHAR(100) NOT NULL,
    is_default TINYINT(1) NOT NULL DEFAULT 0,
    CONSTRAINT fk_address_customer FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE
);

INSERT IGNORE INTO customers (id, full_name, phone, email, status) VALUES
(1, 'Nguyễn Văn An', '0901234561', 'an.nguyen@gmail.com', 'ACTIVE'),
(2, 'Trần Thị Bình', '0901234562', 'binh.tran@gmail.com', 'ACTIVE'),
(3, 'Lê Hoàng Cường', '0901234563', 'cuong.le@gmail.com', 'ACTIVE'),
(4, 'Phạm Minh Dung', '0901234564', 'dung.pham@gmail.com', 'ACTIVE'),
(5, 'Võ Quốc Em', '0901234565', 'em.vo@gmail.com', 'ACTIVE'),
(6, 'Đặng Thảo Phương', '0901234566', 'phuong.dang@gmail.com', 'INACTIVE');

INSERT IGNORE INTO customer_addresses (id, customer_id, label, recipient_name, recipient_phone, street_address, ward, district, city, is_default) VALUES
(1, 1, 'Kho chính', 'Nguyễn Văn An', '0901234561', '12 Nguyễn Huệ', 'Phường Bến Nghé', 'Quận 1', 'TP. Hồ Chí Minh', 1),
(2, 1, 'Nhà riêng', 'Nguyễn Văn An', '0901234561', '45 Lê Lợi', 'Phường Bến Thành', 'Quận 1', 'TP. Hồ Chí Minh', 0),
(3, 2, 'Cửa hàng Q3', 'Trần Thị Bình', '0901234562', '128 Võ Văn Tần', 'Phường 6', 'Quận 3', 'TP. Hồ Chí Minh', 1),
(4, 3, 'Văn phòng', 'Lê Hoàng Cường', '0901234563', '88 Trần Duy Hưng', 'Phường Trung Hòa', 'Quận Cầu Giấy', 'Hà Nội', 1),
(5, 4, 'Kho hàng', 'Phạm Minh Dung', '0901234564', '210 Điện Biên Phủ', 'Phường Chính Gián', 'Quận Thanh Khê', 'Đà Nẵng', 1),
(6, 5, 'Chi nhánh Thủ Đức', 'Võ Quốc Em', '0901234565', '15 Võ Văn Ngân', 'Phường Linh Chiểu', 'TP. Thủ Đức', 'TP. Hồ Chí Minh', 1),
(7, 6, 'Địa chỉ cũ', 'Đặng Thảo Phương', '0901234566', '99 Hai Bà Trưng', 'Phường Đa Kao', 'Quận 1', 'TP. Hồ Chí Minh', 1);
