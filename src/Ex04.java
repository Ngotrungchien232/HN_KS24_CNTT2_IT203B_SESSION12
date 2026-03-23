import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

// Giả lập class chứa dữ liệu xét nghiệm (để code không báo lỗi đỏ)
class KetQuaXetNghiem {
    private String duLieu;
    public String getDuLieu() { return duLieu; }
}

// Phân tích nguyên nhân:
// 1. Sự lãng phí tài nguyên của Database Server:
// Khi dùng Statement và tạo chuỗi SQL mới tinh bên trong vòng lặp 1.000 lần, MySQL sẽ coi đây là 1.000 câu lệnh hoàn toàn khác nhau (do phần đuôi dữ liệu khác nhau).
// Với mỗi một câu lệnh chạy qua, MySQL phải làm lại toàn bộ quy trình nặng nhọc: Phân tích cú pháp (Parse) -> Lập kế hoạch thực thi (Execution Plan) -> Thực thi.
// Việc này cực kỳ "ngốn" CPU và làm chậm hệ thống, giống như việc em đi siêu thị mua 1.000 món đồ nhưng bắt nhân viên thu ngân in ra 1.000 tờ hóa đơn thanh toán riêng biệt vậy.
// 
// 2. Tối ưu hóa với PreparedStatement:
// Bằng cách khởi tạo PreparedStatement BÊN NGOÀI vòng lặp, ta gửi trước "bộ khung" cho MySQL. Lúc này, MySQL chỉ tốn công biên dịch và tạo Execution Plan đúng MỘT LẦN duy nhất.
// BÊN TRONG vòng lặp, ta chỉ việc bơm dữ liệu vào các dấu (?) và bóp cò.
// Đánh giá tốc độ: Tốc độ nạp dữ liệu sẽ tăng lên đột biến (nhanh hơn gấp nhiều lần), máy chủ Database không bị quá tải CPU vì đã được giải phóng khỏi gánh nặng phải Parse câu lệnh liên tục.

// Viết lại code:

public class Ex04 {

    // Phương thức nạp kết quả xét nghiệm hàng loạt
    public void napKetQuaXetNghiem(Connection ketNoi, List<KetQuaXetNghiem> danhSachKetQua) {

        // 1. Đưa câu lệnh có dấu ? ra NGOÀI vòng lặp
        String cauLenhSQL = "INSERT INTO Results(data) VALUES(?)";
        PreparedStatement pstmt = null;

        try {
            // 2. MySQL tiến hành Parse và lập Kế hoạch thực thi 1 LẦN DUY NHẤT tại dòng này
            pstmt = ketNoi.prepareStatement(cauLenhSQL);

            System.out.println("Đang tiến hành nạp " + danhSachKetQua.size() + " kết quả xét nghiệm...");
            int tongSoDongThanhCong = 0;

            // 3. Vòng lặp chỉ còn nhiệm vụ truyền tham số và chạy
            for (KetQuaXetNghiem kq : danhSachKetQua) {

                // Nạp tham số vào dấu ?
                pstmt.setString(1, kq.getDuLieu());

                // Thực thi trực tiếp, bỏ qua được bước Parse
                int soDong = pstmt.executeUpdate();
                tongSoDongThanhCong += soDong;
            }

            System.out.println(" Hoàn tất! Nạp thành công " + tongSoDongThanhCong + " bản ghi với tốc độ tối ưu.");

        } catch (SQLException e) {
            System.out.println(" Lỗi khi nạp dữ liệu: " + e.getMessage());
        } finally {
            // Dọn dẹp tài nguyên
            try {
                if (pstmt != null && !pstmt.isClosed()) {
                    pstmt.close();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }
}