package com.example.angsurinaja.model;

import com.example.angsurinaja.util.PeriodeUtil;

import java.util.ArrayList;
import java.util.List;

public class Karyawan {
    private int id;
    private final String nama;
    private final String jabatan;
    private final long gajiPokok;
    private final double persenBonus;     // persen dari total tagihan yang ia tagih
    private final long potonganPerAlpa;
    private final List<Absensi> daftarAbsensi = new ArrayList<>();

    public Karyawan(String nama, String jabatan, long gajiPokok,
                    double persenBonus, long potonganPerAlpa) {
        this.nama = nama;
        this.jabatan = jabatan;
        this.gajiPokok = gajiPokok;
        this.persenBonus = persenBonus;
        this.potonganPerAlpa = potonganPerAlpa;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNama() { return nama; }
    public String getJabatan() { return jabatan; }
    public long getGajiPokok() { return gajiPokok; }
    public double getPersenBonus() { return persenBonus; }
    public long getPotonganPerAlpa() { return potonganPerAlpa; }
    public List<Absensi> getDaftarAbsensi() { return daftarAbsensi; }

    public void tambahAbsensi(Absensi a) { daftarAbsensi.add(a); }

    // Berapa kali status tertentu muncul pada bulan acuan
    public int hitungJumlah(Absensi.Status status, long acuanBulan) {
        int jumlah = 0;
        for (Absensi a : daftarAbsensi) {
            if (a.getStatus() == status && PeriodeUtil.dalamBulan(a.getTanggal(), acuanBulan)) {
                jumlah++;
            }
        }
        return jumlah;
    }
}