package Ex05.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBContext {
    private static final String URL = "jdbc:mysql://localhost:3306/Ex05_database";
    private static final String USER = "root";
    private static final String PASS = "14102005"; // Đổi thành mật khẩu của em

    public static Connection layKetNoi() {
        try {
            return DriverManager.getConnection(URL, USER, PASS);
        } catch (SQLException e) {
            System.out.println(" Lỗi kết nối CSDL: " + e.getMessage());
            return null;
        }
    }
}