package Ex05.dao;

import Ex05.model.BenhNhan;
import Ex05.util.DBContext;
import java.sql.*;

// Phân tích logic giải quyết yêu cầu đặc biệt của đề bài:
// Đề bài yêu cầu: "Xử lý được tên có dấu nháy như L'Oréal hoặc D'Arcy".
// Cách giải quyết: Chúng ta KHÔNG CẦN dùng hàm replace() thủ công nữa. Khi dùng PreparedStatement và hàm setString(), driver JDBC sẽ tự động "thoát" (escape) dấu nháy đơn này, đảm bảo dữ liệu chui vào database an toàn tuyệt đối mà không gây lỗi cú pháp SQL.

public class BenhNhanDAO {

    // Chức năng 1: Hiển thị danh sách
    public void hienThiDanhSach() {
        String sql = "SELECT * FROM BenhNhan";
        try (Connection ketNoi = DBContext.layKetNoi();
             PreparedStatement pstmt = ketNoi.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            System.out.println("\n--- DANH SÁCH BỆNH NHÂN NỘI TRÚ ---");
            boolean coDuLieu = false;
            while (rs.next()) {
                coDuLieu = true;
                System.out.println("Mã BN: " + rs.getString("ma_bn") +
                        " | Tên: " + rs.getString("ten_bn") +
                        " | Tuổi: " + rs.getInt("tuoi") +
                        " | Khoa: " + rs.getString("khoa_dieu_tri") +
                        " | Bệnh lý: " + rs.getString("benh_ly"));
            }
            if (!coDuLieu) System.out.println("Chưa có bệnh nhân nào.");
        } catch (SQLException e) {
            System.out.println(" Lỗi: " + e.getMessage());
        }
    }

    // Chức năng 2: Thêm bệnh nhân (Tự động xử lý tên D'Arcy)
    public void themBenhNhan(BenhNhan bn) {
        String sql = "INSERT INTO BenhNhan (ma_bn, ten_bn, tuoi, khoa_dieu_tri, benh_ly) VALUES (?, ?, ?, ?, ?)";
        try (Connection ketNoi = DBContext.layKetNoi();
             PreparedStatement pstmt = ketNoi.prepareStatement(sql)) {

            pstmt.setString(1, bn.getMaBN());
            pstmt.setString(2, bn.getTenBN()); // Tên có nháy đơn (L'Oréal) vẫn lưu ngon lành
            pstmt.setInt(3, bn.getTuoi());
            pstmt.setString(4, bn.getKhoaDieuTri());
            pstmt.setString(5, bn.getBenhLy());

            int soDong = pstmt.executeUpdate();
            if (soDong > 0) System.out.println(" Đã tiếp nhận bệnh nhân thành công!");

        } catch (SQLException e) {
            System.out.println(" Lỗi tiếp nhận (Có thể trùng Mã BN): " + e.getMessage());
        }
    }

    // Chức năng 3: Cập nhật bệnh án
    public void capNhatBenhAn(String maBN, String benhLyMoi) {
        String sql = "UPDATE BenhNhan SET benh_ly = ? WHERE ma_bn = ?";
        try (Connection ketNoi = DBContext.layKetNoi();
             PreparedStatement pstmt = ketNoi.prepareStatement(sql)) {

            pstmt.setString(1, benhLyMoi);
            pstmt.setString(2, maBN);

            int soDong = pstmt.executeUpdate();
            if (soDong > 0) System.out.println(" Đã cập nhật bệnh án thành công!");
            else System.out.println(" Không tìm thấy mã bệnh nhân này.");

        } catch (SQLException e) {
            System.out.println(" Lỗi cập nhật: " + e.getMessage());
        }
    }

    // Chức năng 4: Tính viện phí (Gọi Stored Procedure)
    public void tinhVienPhi(int soNgay) {
        String sql = "{call CALCULATE_DISCHARGE_FEE(?, ?)}";
        try (Connection ketNoi = DBContext.layKetNoi();
             CallableStatement cstmt = ketNoi.prepareCall(sql)) {

            cstmt.setInt(1, soNgay);
            cstmt.registerOutParameter(2, Types.DECIMAL); // Đăng ký biến OUT

            cstmt.execute();
            double tongTien = cstmt.getDouble(2); // Lấy kết quả

            System.out.println(" Tính toán thành công!");
            System.out.println("Số ngày nằm viện: " + soNgay + " ngày");
            System.out.println("Tổng viện phí: " + tongTien + " VNĐ");

        } catch (SQLException e) {
            System.out.println("Lỗi tính viện phí: " + e.getMessage());
        }
    }
}