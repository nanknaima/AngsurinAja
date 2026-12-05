package com.example.angsurinaja.model;

public class Pembayaran {
    private final long tanggal;     // milidetik
    private final long nominal;     // rupiah
    private final String catatan;
    private final int penagihId;    // id Karyawan yang menagih; 0 = dibayar langsung di toko

    public Pembayaran(long tanggal, long nominal, String catatan, int penagihId) {
        this.tanggal = tanggal;
        this.nominal = nominal;
        this.catatan = catatan;
        this.penagihId = penagihId;
    }

    public long getTanggal() { return tanggal; }
    public long getNominal() { return nominal; }
    public String getCatatan() { return catatan; }
    public int getPenagihId() { return penagihId; }
}