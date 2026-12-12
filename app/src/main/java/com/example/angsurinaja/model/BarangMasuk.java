package com.example.angsurinaja.model;

public class BarangMasuk {
    private int id;
    private final int produkId;
    private final String namaBarang;
    private final int jumlah;
    private final long hargaBeliTotal;
    private final long tanggal;

    public BarangMasuk(String namaBarang, int jumlah, long hargaBeliTotal, long tanggal) {
        this(0, namaBarang, jumlah, hargaBeliTotal, tanggal);
    }

    public BarangMasuk(int produkId, String namaBarang, int jumlah, long hargaBeliTotal, long tanggal) {
        this.produkId = produkId;
        this.namaBarang = namaBarang;
        this.jumlah = jumlah;
        this.hargaBeliTotal = hargaBeliTotal;
        this.tanggal = tanggal;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getProdukId() { return produkId; }
    public String getNamaBarang() { return namaBarang; }
    public int getJumlah() { return jumlah; }
    public long getHargaBeliTotal() { return hargaBeliTotal; }
    public long getTanggal() { return tanggal; }
}
