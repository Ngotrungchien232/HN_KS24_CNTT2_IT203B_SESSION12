package Ex05.model;

public class BenhNhan {
    private String maBN;
    private String tenBN;
    private int tuoi;
    private String khoaDieuTri;
    private String benhLy;

    public BenhNhan(String maBN, String tenBN, int tuoi, String khoaDieuTri, String benhLy) {
        this.maBN = maBN;
        this.tenBN = tenBN;
        this.tuoi = tuoi;
        this.khoaDieuTri = khoaDieuTri;
        this.benhLy = benhLy;
    }

    // Các hàm Get/Set (Biến tiếng Việt cho dễ nhìn)
    public String getMaBN() { return maBN; }
    public String getTenBN() { return tenBN; }
    public int getTuoi() { return tuoi; }
    public String getKhoaDieuTri() { return khoaDieuTri; }
    public String getBenhLy() { return benhLy; }
}