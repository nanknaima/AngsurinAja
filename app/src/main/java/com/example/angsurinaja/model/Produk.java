package com.example.angsurinaja.model;

import java.math.BigDecimal;

public class Produk {
    public enum Kategori {
        ELEKTRONIK,
        KENDARAAN,
        ALAT_RUMAH_TANGGA
    }

    private String id;
    private String nama;
    private String deskripsi;
    private Kategori kategori;
    private BigDecimal harga;
    private int stok;
    private String imageUrl;

    public Produk() {
        this.harga = BigDecimal.ZERO;
    }

    public Produk(String id, String nama, String deskripsi, Kategori kategori,
                  BigDecimal harga, int stok, String imageUrl) {
        this.id = id;
        this.nama = nama;
        this.deskripsi = deskripsi;
        this.kategori = kategori;
        this.harga = harga == null ? BigDecimal.ZERO : harga;
        this.stok = stok;
        this.imageUrl = imageUrl;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }

    public Kategori getKategori() { return kategori; }
    public void setKategori(Kategori kategori) { this.kategori = kategori; }

    public BigDecimal getHarga() { return harga; }
    public void setHarga(BigDecimal harga) {
        this.harga = harga == null ? BigDecimal.ZERO : harga;
    }

    public int getStok() { return stok; }
    public void setStok(int stok) { this.stok = stok; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}
