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
