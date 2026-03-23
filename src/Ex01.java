import java.sql.*;

// Phân tích nguyên nhân:
// 1. Tại sao PreparedStatement là biện pháp bảo mật tốt  chống SQL Injection?
// Khác với Statement (nối chuỗi văn bản trực tiếp để tạo ra lệnh SQL), PreparedStatement tách biệt hoàn toàn giữa "Cấu trúc lệnh SQL" và "Dữ liệu người dùng nhập vào".
//
// 2. Cơ chế "Pre-compiled" (Biên dịch trước) giúp ích gì?
// Khi ta dùng PreparedStatement với các dấu hỏi chấm (?), cơ sở dữ liệu sẽ biên dịch TRƯỚC bộ khung cấu trúc của câu lệnh SQL. 
// Sau đó, khi ta truyền dữ liệu vào các dấu '?', cơ sở dữ liệu sẽ CHỈ coi đó là dữ liệu thuần túy (chuỗi văn bản thông thường), tuyệt đối không được hiểu là mã lệnh SQL.
// Nhờ vậy, nếu hacker có cố tình nhập mật khẩu là "' OR '1'='1", MySQL sẽ chỉ coi toàn bộ đoạn đó là một cái mật khẩu có những ký tự kỳ quặc, chứ không thực thi toán tử OR. Cuộc tấn công hoàn toàn bị vô hiệu hóa một cách tự động!

// Viết lại code:

public class Ex01 {

    // Phương thức đăng nhập an toàn tuyệt đối
    public boolean loginDoctor(Connection conn, String doctorCode, String password) {
        // 1. Sử dụng dấu ? làm tham số (placeholder) thay vì nối chuỗi
        String sql = "SELECT * FROM Doctors WHERE code = ? AND pass = ?";

        PreparedStatement pstmt = null;
        ResultSet rs = null;
        boolean isSuccess = false;

        try {
            // 2. Đưa khung SQL cho DB biên dịch trước
            pstmt = conn.prepareStatement(sql);

            // 3. Set giá trị an toàn vào các dấu ? (Chỉ mục bắt đầu từ 1, đếm từ trái sang phải)
            pstmt.setString(1, doctorCode);
            pstmt.setString(2, password);

            // 4. Thực thi truy vấn (Lưu ý: Không truyền chuỗi sql vào hàm executeQuery nữa)
            rs = pstmt.executeQuery();

            // Nếu rs.next() trả về true -> Tìm thấy đúng 1 bản ghi khớp cả code lẫn pass
            if (rs.next()) {
                isSuccess = true;
                System.out.println(" Đăng nhập thành công! Chào mừng bác sĩ " + doctorCode);
            } else {
                System.out.println(" Đăng nhập thất bại. Sai mã bác sĩ hoặc mật khẩu");
            }

        } catch (SQLException e) {
            System.out.println("Lỗi thao tác cơ sở dữ liệu: " + e.getMessage());
        } finally {
            // 5. Vẫn giữ thói quen tốt: Đóng tài nguyên trong finally
            try {
                if (rs != null && !rs.isClosed()) rs.close();
                if (pstmt != null && !pstmt.isClosed()) pstmt.close();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
        return isSuccess;
    }



}
