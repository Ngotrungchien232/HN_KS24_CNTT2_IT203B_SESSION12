-- Tạo database
CREATE DATABASE IF NOT EXISTS Ex05_database;
USE Ex05_database;

-- 1. Tạo bảng Bệnh nhân
CREATE TABLE IF NOT EXISTS BenhNhan (
    ma_bn VARCHAR(20) PRIMARY KEY,
    ten_bn VARCHAR(100) NOT NULL,
    tuoi INT NOT NULL,
    khoa_dieu_tri VARCHAR(50) NOT NULL,
    benh_ly VARCHAR(255)
);

-- 2. Xóa thủ tục cũ nếu có
DROP PROCEDURE IF EXISTS CALCULATE_DISCHARGE_FEE;

-- 3. Tạo lại thủ tục tính viện phí
DELIMITER $$
CREATE PROCEDURE CALCULATE_DISCHARGE_FEE(
    IN so_ngay_nhap_vien INT,
    OUT total_fee DECIMAL(15,2)
)
BEGIN
    -- Giả sử: Phí cơ bản là 1.000.000 VNĐ, mỗi ngày nằm viện thêm 500.000 VNĐ
    SET total_fee = 1000000.00 + (so_ngay_nhap_vien * 500000.00);
END$$
DELIMITER ;