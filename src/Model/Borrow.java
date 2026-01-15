package Model;

import java.sql.Date;

public class Borrow {
    private int maPhieu;
    private int maDocGia;
    private String tenDocGia;
    private int maSach;
    private String tenSach;
    private Date ngayMuon;
    private Date ngayHenTra;
    private Date ngayTra;
    private String trangThai;

    public Borrow(int maPhieu, int maDocGia, String tenDocGia, int maSach, String tenSach, Date ngayMuon, Date ngayHenTra, Date ngayTra, String trangThai) {
        this.maPhieu = maPhieu;
        this.maDocGia = maDocGia;
        this.tenDocGia = tenDocGia;
        this.maSach = maSach;
        this.tenSach = tenSach;
        this.ngayMuon = ngayMuon;
        this.ngayHenTra = ngayHenTra;
        this.ngayTra = ngayTra;
        this.trangThai = trangThai;
    }

    public int getMaPhieu() { return maPhieu; }
    public int getMaDocGia() { return maDocGia; }
    public String getTenDocGia() { return tenDocGia; }
    public int getMaSach() { return maSach; }
    public String getTenSach() { return tenSach; }
    public Date getNgayMuon() { return ngayMuon; }
    public Date getNgayHenTra() { return ngayHenTra; }
    public Date getNgayTra() { return ngayTra; }
    public String getTrangThai() { return trangThai; }
}