package Ex05.presentation;

import Ex05.dao.BenhNhanDAO;
import Ex05.model.BenhNhan;
import java.util.Scanner;

public class HeThongNoiTru {
    public static void main(String[] args) {
        Scanner banPhim = new Scanner(System.in);
        BenhNhanDAO dao = new BenhNhanDAO();
        int luaChon = 0;

        while (true) {
            System.out.println("\n=== HỆ THỐNG QUẢN LÝ NỘI TRÚ RIKKEI-HOSPITAL ===");
            System.out.println("1. Danh sách bệnh nhân");
            System.out.println("2. Tiếp nhận bệnh nhân mới");
            System.out.println("3. Cập nhật bệnh án");
            System.out.println("4. Xuất viện & Tính phí");
            System.out.println("5. Thoát");
            System.out.print("Mời chọn chức năng (1-5): ");

            try {
                luaChon = Integer.parseInt(banPhim.nextLine());
            } catch (NumberFormatException e) {
                System.out.println(" Vui lòng nhập số!");
                continue;
            }

            switch (luaChon) {
                case 1:
                    dao.hienThiDanhSach();
                    break;
                case 2:
                    System.out.print("Nhập Mã BN: ");
                    String maBN = banPhim.nextLine();
                    System.out.print("Nhập Tên BN (Thử nhập D'Arcy): ");
                    String tenBN = banPhim.nextLine();
                    System.out.print("Nhập Tuổi: ");
                    int tuoi = Integer.parseInt(banPhim.nextLine());
                    System.out.print("Nhập Khoa điều trị: ");
                    String khoa = banPhim.nextLine();
                    System.out.print("Nhập Tình trạng bệnh lý: ");
                    String benhLy = banPhim.nextLine();

                    BenhNhan bnMoi = new BenhNhan(maBN, tenBN, tuoi, khoa, benhLy);
                    dao.themBenhNhan(bnMoi);
                    break;
                case 3:
                    System.out.print("Nhập Mã BN cần cập nhật: ");
                    String maBNCu = banPhim.nextLine();
                    System.out.print("Nhập bệnh lý mới: ");
                    String benhLyMoi = banPhim.nextLine();
                    dao.capNhatBenhAn(maBNCu, benhLyMoi);
                    break;
                case 4:
                    System.out.print("Nhập số ngày nằm viện để tính phí: ");
                    int soNgay = Integer.parseInt(banPhim.nextLine());
                    dao.tinhVienPhi(soNgay);
                    break;
                case 5:
                    System.out.println(" Đã thoát hệ thống. Chúc bác sĩ một ngày tốt lành!");
                    banPhim.close();
                    return;
                default:
                    System.out.println(" Vui lòng chọn từ 1 đến 5!");
            }
        }
    }
}