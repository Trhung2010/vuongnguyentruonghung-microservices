-- Script tao Database va du lieu mau cho Delivery Service (MS SQL Server)
-- Luu y: Doi voi SQL Server, can tao Database delivery_db truoc khi khoi dong ung dung.

IF DB_ID('delivery_db') IS NULL
BEGIN
    CREATE DATABASE delivery_db;
END
GO

USE delivery_db;
GO

IF OBJECT_ID('dbo.service_types', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.service_types (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        code NVARCHAR(30) NOT NULL UNIQUE,
        name NVARCHAR(100) NOT NULL,
        description NVARCHAR(255) NULL,
        base_fee DECIMAL(12,2) NOT NULL,
        fee_per_kg DECIMAL(12,2) NOT NULL,
        estimated_hours INT NOT NULL,
        active BIT NOT NULL DEFAULT 1
    );
END
GO

IF OBJECT_ID('dbo.deliveries', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.deliveries (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        tracking_code NVARCHAR(40) NOT NULL UNIQUE,
        customer_id BIGINT NOT NULL,
        customer_name NVARCHAR(120) NOT NULL,
        customer_phone NVARCHAR(20) NOT NULL,
        pickup_address NVARCHAR(255) NOT NULL,
        receiver_name NVARCHAR(120) NOT NULL,
        receiver_phone NVARCHAR(20) NOT NULL,
        delivery_address NVARCHAR(255) NOT NULL,
        package_description NVARCHAR(255) NULL,
        weight_kg DECIMAL(10,2) NOT NULL,
        cod_amount DECIMAL(12,2) NOT NULL,
        shipping_fee DECIMAL(12,2) NOT NULL,
        total_amount DECIMAL(12,2) NOT NULL,
        status NVARCHAR(30) NOT NULL DEFAULT 'PENDING',
        note NVARCHAR(500) NULL,
        created_at DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
        service_type_id BIGINT NOT NULL,
        CONSTRAINT fk_delivery_service_type FOREIGN KEY (service_type_id) REFERENCES dbo.service_types(id)
    );
END
GO

IF OBJECT_ID('dbo.processed_events', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.processed_events (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        event_id NVARCHAR(80) NOT NULL UNIQUE,
        event_type NVARCHAR(60) NOT NULL,
        processed_at DATETIME2 NOT NULL DEFAULT SYSDATETIME()
    );
END
GO

IF NOT EXISTS (SELECT 1 FROM dbo.service_types)
BEGIN
    INSERT INTO dbo.service_types (code, name, description, base_fee, fee_per_kg, estimated_hours, active) VALUES
    ('STANDARD', N'Giao hàng Tiêu chuẩn', N'Giao hàng tiết kiệm toàn quốc trong 2–3 ngày', 20000, 5000, 72, 1),
    ('FAST', N'Giao hàng Nhanh', N'Ưu tiên tuyến nhanh liên tỉnh 24–36 giờ', 35000, 8000, 36, 1),
    ('EXPRESS', N'Giao hàng Hỏa tốc', N'Giao nội thành trong 4 giờ', 55000, 12000, 4, 1),
    ('SAME_DAY', N'Giao trong ngày', N'Nhận sáng giao chiều trong khu vực nội thành', 42000, 9000, 12, 1),
    ('HEAVY', N'Vận chuyển Hàng nặng', N'Dành cho kiện hàng cồng kềnh trên 10kg', 80000, 4000, 96, 1);
END
GO

IF NOT EXISTS (SELECT 1 FROM dbo.deliveries)
BEGIN
    INSERT INTO dbo.deliveries (tracking_code, customer_id, customer_name, customer_phone, pickup_address, receiver_name, receiver_phone, delivery_address, package_description, weight_kg, cod_amount, shipping_fee, total_amount, status, note, service_type_id) VALUES
    ('DLV-261128-A10001', 1, N'Nguyễn Văn An', '0901234561', N'12 Nguyễn Huệ, Phường Bến Nghé, Quận 1, TP. Hồ Chí Minh', N'Lê Minh Tâm', '0912345601', N'250 Cách Mạng Tháng 8, Quận 3, TP. Hồ Chí Minh', N'Quần áo thời trang (2 hộp)', 1.50, 350000, 27500, 377500, 'DELIVERED', N'Giao giờ hành chính', 1),
    ('DLV-261128-B20002', 2, N'Trần Thị Bình', '0901234562', N'128 Võ Văn Tần, Phường 6, Quận 3, TP. Hồ Chí Minh', N'Hoàng Gia Bảo', '0912345602', N'72 Nguyễn Trãi, Quận 5, TP. Hồ Chí Minh', N'Phụ kiện điện thoại', 0.80, 520000, 64600, 584600, 'IN_TRANSIT', N'Gọi trước khi giao 15 phút', 3),
    ('DLV-261128-C30003', 3, N'Lê Hoàng Cường', '0901234563', N'88 Trần Duy Hưng, Phường Trung Hòa, Quận Cầu Giấy, Hà Nội', N'Ngô Thanh Hà', '0912345603', N'15 Láng Hạ, Quận Ba Đình, Hà Nội', N'Tài liệu hợp đồng', 0.50, 0, 39000, 39000, 'CONFIRMED', N'Hồ sơ quan trọng', 2),
    ('DLV-261128-D40004', 4, N'Phạm Minh Dung', '0901234564', N'210 Điện Biên Phủ, Phường Chính Gián, Quận Thanh Khê, Đà Nẵng', N'Trương Văn Kiên', '0912345604', N'33 Lê Duẩn, Quận Hải Châu, Đà Nẵng', N'Mỹ phẩm đóng gói chống sốc', 2.00, 890000, 51000, 941000, 'PENDING', N'Hàng dễ vỡ', 2),
    ('DLV-261128-E50005', 5, N'Võ Quốc Em', '0901234565', N'15 Võ Văn Ngân, Phường Linh Chiểu, TP. Thủ Đức, TP. Hồ Chí Minh', N'Bùi Thị Lan', '0912345605', N'102 Kha Vạn Cân, TP. Thủ Đức, TP. Hồ Chí Minh', N'Đồ gia dụng nhỏ', 3.20, 1200000, 36000, 1236000, 'PENDING', NULL, 1);
END
GO
