-- Script tao Database va du lieu mau cho Driver Service (MySQL)
SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS driver_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE driver_db;

CREATE TABLE IF NOT EXISTS drivers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    phone VARCHAR(20) NOT NULL UNIQUE,
    license_number VARCHAR(40) NOT NULL UNIQUE,
    vehicle_type VARCHAR(30) NOT NULL,
    vehicle_plate VARCHAR(20) NOT NULL,
    zone VARCHAR(100) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'AVAILABLE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

INSERT IGNORE INTO drivers (id, full_name, phone, license_number, vehicle_type, vehicle_plate, zone, status) VALUES
(1, 'Nguyễn Minh Khôi', '0931000101', 'B2-790101', 'MOTORBIKE', '59X3-11223', 'TP. Hồ Chí Minh', 'AVAILABLE'),
(2, 'Trần Quốc Bảo', '0931000102', 'C1-790102', 'VAN', '51D-45678', 'TP. Hồ Chí Minh', 'BUSY'),
(3, 'Lê Thành Đạt', '0931000103', 'B2-290103', 'MOTORBIKE', '29H1-77889', 'Hà Nội', 'AVAILABLE'),
(4, 'Phạm Hoàng Nam', '0931000104', 'C1-430104', 'TRUCK', '43C-23456', 'Đà Nẵng', 'AVAILABLE'),
(5, 'Huỳnh Tấn Phát', '0931000105', 'B2-790105', 'MOTORBIKE', '59S2-99001', 'TP. Hồ Chí Minh', 'AVAILABLE'),
(6, 'Đỗ Văn Tùng', '0931000106', 'B2-290106', 'VAN', '29D-88112', 'Hà Nội', 'INACTIVE');
