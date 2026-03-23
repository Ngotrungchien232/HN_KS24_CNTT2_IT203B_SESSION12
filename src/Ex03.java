import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Types;

// Phân tích nguyên nhân:
// 1. Tại sao bắt buộc phải gọi registerOutParameter() trước khi thực thi?
// Hãy tưởng tượng dấu "?" của tham số OUT giống như một "chiếc hộp rỗng"  gửi vào database để database bỏ tiền (kết quả) vào mang về.
// Nếu  không khai báo (register) trước, JDBC sẽ không biết cái hộp này dùng để đựng cái gì (đựng số nguyên, số thực, hay đựng chữ?).
// Việc gọi registerOutParameter() chính là thao tác dán nhãn lên hộp: "Báo cáo Database, chỗ số 2 này lát nữa hãy trả về cho tôi một con số nhé!". Nếu quên bước này, hệ thống sẽ báo lỗi ngay vì không biết phải ép kiểu dữ liệu trả về như thế nào.
//
// 2. Nếu tham số đầu ra là kiểu DECIMAL trong SQL thì trong Java đăng ký bằng hằng số nào?
// Trả lời: Ta sẽ dùng hằng số Types.DECIMAL (hoặc Types.NUMERIC) nằm trong class java.sql.Types của Java.

// Viết lại code:

public class Ex03 {

    // Phương thức tra cứu chi phí phẫu thuật
    public void traCuuChiPhiPhauThuat(Connection ketNoi, int maPhauThuat) {

        // Cú pháp gọi Stored Procedure: {call TÊN_THỦ_TỤC(?, ?)}
        String cauLenhSQL = "{call GET_SURGERY_FEE(? , ?)}";
        CallableStatement cstmt = null;

        try {
            // 1. Khởi tạo CallableStatement thay vì PreparedStatement
            cstmt = ketNoi.prepareCall(cauLenhSQL);

            // 2. Truyền dữ liệu vào (Tham số IN - vị trí số 1)
            cstmt.setInt(1, maPhauThuat);

            // 3. Đăng ký tham số đầu ra (Tham số OUT - vị trí số 2)
            // Khai báo rõ với JDBC rằng vị trí số 2 sẽ hứng dữ liệu kiểu DECIMAL
            cstmt.registerOutParameter(2, Types.DECIMAL);

            // 4. Bóp cò thực thi thủ tục
            cstmt.execute();

            // 5. Mở "hộp" lấy kết quả ra (Dùng getDouble lấy từ vị trí số 2)
            double tongChiPhi = cstmt.getDouble(2);

            //theo yêu cầu thì phải in ra kết quả
            System.out.println(" Tra cứu thành công!");
            System.out.println("Mã phẫu thuật: " + maPhauThuat);
            System.out.println("Tổng chi phí: " + tongChiPhi + " VNĐ");

        } catch (SQLException e) {
            System.out.println(" Lỗi gọi thủ tục Database: " + e.getMessage());
        } finally {
            // Đóng tài nguyên
            try {
                if (cstmt != null && !cstmt.isClosed()) {
                    cstmt.close();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }
}

