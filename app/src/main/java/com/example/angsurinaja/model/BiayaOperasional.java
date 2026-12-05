package com.example.angsurinaja.model;

public class BiayaOperasional {
    private int id;
    private final String keterangan;
    private final long nominal;
    private final long tanggal;

    public BiayaOperasional(String keterangan, long nominal, long tanggal) {
        this.keterangan = keterangan;
        this.nominal = nominal;
        this.tanggal = tanggal;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getKeterangan() { return keterangan; }
    public long getNominal() { return nominal; }
    public long getTanggal() { return tanggal; }
}