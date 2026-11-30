package model;

public class Book {
    private int maSach;
    private String tenSach;
    private String tacGia;
    private String maISBN;
    private String theLoai;
    private int namXuatBan;
    private int soLuong;
    private double gia;
    private String moTa;

    public Book(String tenSach, String tacGia, String maISBN, String theLoai,
                int namXuatBan, int soLuong, double gia, String moTa) {
        this.tenSach = tenSach;
        this.tacGia = tacGia;
        this.maISBN = maISBN;
        this.theLoai = theLoai;
        this.namXuatBan = namXuatBan;
        this.soLuong = soLuong;
        this.gia = gia;
        this.moTa = moTa;
    }

    public Book(int maSach, String tenSach, String tacGia, String maISBN, String theLoai,
                int namXuatBan, int soLuong, double gia, String moTa) {
        this.maSach = maSach;
        this.tenSach = tenSach;
        this.tacGia = tacGia;
        this.maISBN = maISBN;
        this.theLoai = theLoai;
        this.namXuatBan = namXuatBan;
        this.soLuong = soLuong;
        this.gia = gia;
        this.moTa = moTa;
    }

    public int getMaSach() {
        return maSach;
    }

    public void setMaSach(int maSach) {
        this.maSach = maSach;
    }

    public String getTenSach() {
        return tenSach;
    }

    public void setTenSach(String tenSach) {
        this.tenSach = tenSach;
    }

    public String getTacGia() {
        return tacGia;
    }

    public void setTacGia(String tacGia) {
        this.tacGia = tacGia;
    }

    public String getMaISBN() {
        return maISBN;
    }

    public void setMaISBN(String maISBN) {
        this.maISBN = maISBN;
    }

    public String getTheLoai() {
        return theLoai;
    }

    public void setTheLoai(String theLoai) {
        this.theLoai = theLoai;
    }

    public int getNamXuatBan() {
        return namXuatBan;
    }

    public void setNamXuatBan(int namXuatBan) {
        this.namXuatBan = namXuatBan;
    }

    public int getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(int soLuong) {
        this.soLuong = soLuong;
    }

    public double getGia() {
        return gia;
    }

    public void setGia(double gia) {
        this.gia = gia;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }
}