import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

// Phân tích nguyên nhân:
// 1. Vấn đề của Statement: Khi nối chuỗi (ví dụ: "temp = " + 37.5), Java sẽ ép kiểu số (double) sang chuỗi (String) dựa trên cài đặt ngôn ngữ (Locale) của hệ điều hành. Nếu máy cài tiếng Việt, số 37.5 sẽ bị biến thành chuỗi "37,5". Khi nhét vào lệnh SQL, dấu phẩy này làm MySQL hiểu nhầm cú pháp và báo lỗi ngay (vì chuẩn SQL quốc tế bắt buộc dùng dấu chấm cho số thập phân).
// 2. tác dụng của  PreparedStatement: Khi dùng setDouble() hay setInt(), dữ liệu sẽ được driver JDBC gửi đi dưới định dạng nhị phân nguyên gốc (kiểu số nguyên thủy), hoặc driver sẽ tự động lo việc chuyển đổi thành đúng chuẩn SQL của database. Nhờ vậy, ứng dụng hoàn toàn miễn nhiễm với các lỗi định dạng ngày tháng hay dấu chấm phẩy thập phân của hệ điều hành.

// Viết lại code:

public class Ex02 {

    // Phương thức cập nhật chỉ số sinh tồn cho bệnh nhân
    public boolean updatePatientVitals(Connection conn, String patientId, double temp, int heartRate) {

        // Cấu trúc SQL chuẩn với dấu ? thay thế cho mọi loại dữ liệu
        String sql = "UPDATE Vitals SET temperature = ?, heart_rate = ? WHERE p_id = ?";

        PreparedStatement pstmt = null;
        boolean isSuccess = false;

        try {
            // 1. Biên dịch trước câu lệnh
            pstmt = conn.prepareStatement(sql);

            // 2. Điền dữ liệu an toàn và đúng kiểu (Type Handling)
            pstmt.setDouble(1, temp);       // Không bao giờ sợ lỗi 37,5 hay 37.5 nữa
            pstmt.setInt(2, heartRate);     // Truyền thẳng số nguyên
            pstmt.setString(3, patientId);  // Truyền mã bệnh nhân

            // 3. Bấm nút thực thi (UPDATE trả về số dòng bị tác động)
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                isSuccess = true;
                System.out.println(" Đã cập nhật Sinh tồn: Nhiệt độ " + temp + "°C, Nhịp tim " + heartRate + " bpm cho bệnh nhân " + patientId);
            } else {
                System.out.println(" Lỗi: Không tìm thấy mã bệnh nhân '" + patientId + "' trong hệ thống.");
            }

        } catch (SQLException e) {
            System.out.println(" Lỗi thao tác DB: " + e.getMessage());
        } finally {
            // 4. Luôn nhớ đóng "ống nước"
            try {
                if (pstmt != null && !pstmt.isClosed()) {
                    pstmt.close();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }

        return isSuccess;
    }
}