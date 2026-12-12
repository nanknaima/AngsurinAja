package com.example.angsurinaja.model;

import java.util.ArrayList;
import java.util.List;

public class Produk {
    public static final int[] TENOR_TERSEDIA = {6, 12, 24, 36};

    private int id;
    private String nama;
    private String deskripsi;
    private JenisKredit kategori;
    private long harga;
    private int stok;
    private String foto;
    private long uangMukaMinimal;
    private double bungaPersenPerTahun;
    private final List<PilihanTenor> daftarTenor = new ArrayList<>();

    public Produk(String nama, String deskripsi, JenisKredit kategori, long harga, int stok,
                  String foto, long uangMukaMinimal, double bungaPersenPerTahun) {
        this.nama = nama;
        this.deskripsi = deskripsi;
        this.kategori = kategori;
        this.harga = harga;
        this.stok = stok;
        this.foto = foto;
        this.uangMukaMinimal = uangMukaMinimal;
        this.bungaPersenPerTahun = bungaPersenPerTahun;
    }

    public void isiTenorOtomatis(int... daftarBulan) {
        daftarTenor.clear();
        for (int bulan : daftarBulan) {
            daftarTenor.add(PilihanTenor.hitungOtomatis(harga, uangMukaMinimal, bungaPersenPerTahun, bulan));
        }
    }

    public PilihanTenor cariTenor(int bulan) {
        for (PilihanTenor tenor : daftarTenor) {
            if (tenor.getTenorBulan() == bulan) return tenor;
        }
        return null;
    }

    public PilihanTenor tenorAngsuranTerendah() {
        PilihanTenor terendah = null;
        for (PilihanTenor tenor : daftarTenor) {
            if (terendah == null || tenor.getAngsuranPerBulan() < terendah.getAngsuranPerBulan()) {
                terendah = tenor;
            }
        }
        return terendah;
    }

    public boolean isTersedia() { return stok > 0; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }

    public JenisKredit getKategori() { return kategori; }
    public void setKategori(JenisKredit kategori) { this.kategori = kategori; }

    public long getHarga() { return harga; }
    public void setHarga(long harga) { this.harga = harga; }

    public int getStok() { return stok; }
    public void setStok(int stok) { this.stok = stok; }

    public String getFoto() { return foto; }
    public void setFoto(String foto) { this.foto = foto; }

    public long getUangMukaMinimal() { return uangMukaMinimal; }
    public void setUangMukaMinimal(long uangMukaMinimal) { this.uangMukaMinimal = uangMukaMinimal; }

    public double getBungaPersenPerTahun() { return bungaPersenPerTahun; }
    public void setBungaPersenPerTahun(double bunga) { this.bungaPersenPerTahun = bunga; }

    public List<PilihanTenor> getDaftarTenor() { return daftarTenor; }
    public void setDaftarTenor(List<PilihanTenor> tenorBaru) {
        daftarTenor.clear();
        daftarTenor.addAll(tenorBaru);
    }
}
