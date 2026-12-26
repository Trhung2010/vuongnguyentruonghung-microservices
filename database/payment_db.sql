-- Script tao Database va du lieu mau cho Payment Service (MySQL)
SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS payment_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE payment_db;

CREATE TABLE IF NOT EXISTS payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    payment_code VARCHAR(40) NOT NULL UNIQUE,
    delivery_id BIGINT NOT NULL UNIQUE,
    tracking_code VARCHAR(40) NOT NULL,
    customer_id BIGINT NOT NULL,
    customer_name VARCHAR(120) NOT NULL,
    shipping_fee DECIMAL(12,2) NOT NULL,
    cod_amount DECIMAL(12,2) NOT NULL,
    total_amount DECIMAL(12,2) NOT NULL,
    payment_method VARCHAR(30) NOT NULL DEFAULT 'COD',
    status VARCHAR(30) NOT NULL DEFAULT 'UNPAID',
    note VARCHAR(500) NULL,
    paid_at DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS processed_events (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    event_id VARCHAR(80) NOT NULL UNIQUE,
    event_type VARCHAR(60) NOT NULL,
    processed_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

INSERT IGNORE INTO payments (id, payment_code, delivery_id, tracking_code, customer_id, customer_name, shipping_fee, cod_amount, total_amount, payment_method, status, note, paid_at) VALUES
(1, 'PAY-261128-P10001', 1, 'DLV-261128-A10001', 1, 'Nguyễn Văn An', 27500, 350000, 377500, 'COD', 'PAID', 'Tài xế đã nộp tiền COD', NOW()),
(2, 'PAY-261128-P20002', 2, 'DLV-261128-B20002', 2, 'Trần Thị Bình', 64600, 520000, 584600, 'COD', 'UNPAID', 'Chờ thu COD khi giao', NULL),
(3, 'PAY-261128-P30003', 3, 'DLV-261128-C30003', 3, 'Lê Hoàng Cường', 39000, 0, 39000, 'BANK_TRANSFER', 'PAID', 'Đã chuyển khoản phí ship', NOW()),
(4, 'PAY-261128-P40004', 4, 'DLV-261128-D40004', 4, 'Phạm Minh Dung', 51000, 890000, 941000, 'COD', 'UNPAID', 'Chờ xử lý đơn', NULL),
(5, 'PAY-261128-P50005', 5, 'DLV-261128-E50005', 5, 'Võ Quốc Em', 36000, 1200000, 1236000, 'COD', 'UNPAID', 'Chờ xử lý đơn', NULL);
