package com.example.angsurinaja.model;

public class Pelanggan {
    private int id;
    private final String nama;
    private final String noHp;
    private final String alamat;

    public Pelanggan(String nama, String noHp, String alamat) {
        this.nama = nama;
        this.noHp = noHp;
        this.alamat = alamat;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNama() { return nama; }
    public String getNoHp() { return noHp; }
    public String getAlamat() { return alamat; }
}