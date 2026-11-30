package model;

import java.time.LocalDate;

public class User {
    private int maNguoiDung;
    private String email;
    private String hoTen;
    private boolean gioiTinh;      // true = Nam, false = Nữ
    private LocalDate ngaySinh;
    private String khoaHoc;
    private String matKhau;

    public User(String email, String hoTen, boolean gioiTinh,
                LocalDate ngaySinh, String khoaHoc, String matKhau) {
        this.email = email;
        this.hoTen = hoTen;
        this.gioiTinh = gioiTinh;
        this.ngaySinh = ngaySinh;
        this.khoaHoc = khoaHoc;
        this.matKhau = matKhau;
    }

    public User(int maNguoiDung, String email, String hoTen, boolean gioiTinh,
                LocalDate ngaySinh, String khoaHoc, String matKhau) {
        this.maNguoiDung = maNguoiDung;
        this.email = email;
        this.hoTen = hoTen;
        this.gioiTinh = gioiTinh;
        this.ngaySinh = ngaySinh;
        this.khoaHoc = khoaHoc;
        this.matKhau = matKhau;
    }

    public int getMaNguoiDung() {
        return maNguoiDung;
    }

    public void setMaNguoiDung(int maNguoiDung) {
        this.maNguoiDung = maNguoiDung;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getHoTen() {
        return hoTen;
    }

    public void setHoTen(String hoTen) {
        this.hoTen = hoTen;
    }

    public boolean isGioiTinh() {
        return gioiTinh;
    }

    public void setGioiTinh(boolean gioiTinh) {
        this.gioiTinh = gioiTinh;
    }

    public LocalDate getNgaySinh() {
        return ngaySinh;
    }

    public void setNgaySinh(LocalDate ngaySinh) {
        this.ngaySinh = ngaySinh;
    }

    public String getKhoaHoc() {
        return khoaHoc;
    }

    public void setKhoaHoc(String khoaHoc) {
        this.khoaHoc = khoaHoc;
    }

    public String getMatKhau() {
        return matKhau;
    }

    public void setMatKhau(String matKhau) {
        this.matKhau = matKhau;
    }
}