package com.example.angsurinaja.model;

public class BarangMasuk {
    private int id;
    private final String namaBarang;
    private final int jumlah;
    private final long hargaBeliTotal;
    private final long tanggal;

    public BarangMasuk(String namaBarang, int jumlah, long hargaBeliTotal, long tanggal) {
        this.namaBarang = namaBarang;
        this.jumlah = jumlah;
        this.hargaBeliTotal = hargaBeliTotal;
        this.tanggal = tanggal;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNamaBarang() { return namaBarang; }
    public int getJumlah() { return jumlah; }
    public long getHargaBeliTotal() { return hargaBeliTotal; }
    public long getTanggal() { return tanggal; }
}