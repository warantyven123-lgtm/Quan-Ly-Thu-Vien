package Model;

import java.sql.Date;

public class DocGia {
    private int maDocGia;
    private String tenDocGia;
    private String soDienThoai;
    private Date ngaySinh;

    public DocGia(int maDocGia, String tenDocGia, String soDienThoai, Date ngaySinh) {
        this.maDocGia = maDocGia;
        this.tenDocGia = tenDocGia;
        this.soDienThoai = soDienThoai;
        this.ngaySinh = ngaySinh;
    }


    public int getMaDocGia() { return maDocGia; }
    public void setMaDocGia(int maDocGia) { this.maDocGia = maDocGia; }

    public String getTenDocGia() { return tenDocGia; }
    public void setTenDocGia(String tenDocGia) { this.tenDocGia = tenDocGia; }

    public String getSoDienThoai() { return soDienThoai; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }

    public Date getNgaySinh() { return ngaySinh; } // Hàm này thiếu nên báo lỗi đỏ
    public void setNgaySinh(Date ngaySinh) { this.ngaySinh = ngaySinh; }
}