-- Script tao Database va du lieu mau cho Assignment Service (MS SQL Server)
IF DB_ID('assignment_db') IS NULL
BEGIN
    CREATE DATABASE assignment_db;
END
GO

USE assignment_db;
GO

IF OBJECT_ID('dbo.delivery_assignments', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.delivery_assignments (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        delivery_id BIGINT NOT NULL UNIQUE,
        tracking_code NVARCHAR(40) NOT NULL UNIQUE,
        driver_id BIGINT NULL,
        driver_name NVARCHAR(120) NULL,
        driver_phone NVARCHAR(20) NULL,
        vehicle_plate NVARCHAR(20) NULL,
        pickup_address NVARCHAR(255) NOT NULL,
        delivery_address NVARCHAR(255) NOT NULL,
        status NVARCHAR(30) NOT NULL DEFAULT 'WAITING_ASSIGNMENT',
        note NVARCHAR(500) NULL,
        assigned_at DATETIME2 NULL,
        updated_at DATETIME2 NOT NULL DEFAULT SYSDATETIME()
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

IF NOT EXISTS (SELECT 1 FROM dbo.delivery_assignments)
BEGIN
    INSERT INTO dbo.delivery_assignments (delivery_id, tracking_code, driver_id, driver_name, driver_phone, vehicle_plate, pickup_address, delivery_address, status, note, assigned_at) VALUES
    (1, 'DLV-261128-A10001', 1, N'Nguyễn Minh Khôi', '0931000101', '59X3-11223', N'12 Nguyễn Huệ, Phường Bến Nghé, Quận 1, TP. Hồ Chí Minh', N'250 Cách Mạng Tháng 8, Quận 3, TP. Hồ Chí Minh', 'COMPLETED', N'Đã giao thành công', DATEADD(DAY, -2, SYSDATETIME())),
    (2, 'DLV-261128-B20002', 2, N'Trần Quốc Bảo', '0931000102', '51D-45678', N'128 Võ Văn Tần, Phường 6, Quận 3, TP. Hồ Chí Minh', N'72 Nguyễn Trãi, Quận 5, TP. Hồ Chí Minh', 'IN_TRANSIT', N'Tài xế đang trên tuyến giao', DATEADD(HOUR, -5, SYSDATETIME())),
    (3, 'DLV-261128-C30003', 3, N'Lê Thành Đạt', '0931000103', '29H1-77889', N'88 Trần Duy Hưng, Phường Trung Hòa, Quận Cầu Giấy, Hà Nội', N'15 Láng Hạ, Quận Ba Đình, Hà Nội', 'ASSIGNED', N'Đã tiếp nhận phân công', DATEADD(HOUR, -2, SYSDATETIME())),
    (4, 'DLV-261128-D40004', NULL, NULL, NULL, NULL, N'210 Điện Biên Phủ, Phường Chính Gián, Quận Thanh Khê, Đà Nẵng', N'33 Lê Duẩn, Quận Hải Châu, Đà Nẵng', 'WAITING_ASSIGNMENT', N'Chờ điều phối tài xế', NULL),
    (5, 'DLV-261128-E50005', NULL, NULL, NULL, NULL, N'15 Võ Văn Ngân, Phường Linh Chiểu, TP. Thủ Đức, TP. Hồ Chí Minh', N'102 Kha Vạn Cân, TP. Thủ Đức, TP. Hồ Chí Minh', 'WAITING_ASSIGNMENT', N'Chờ điều phối tài xế', NULL);
END
GO
