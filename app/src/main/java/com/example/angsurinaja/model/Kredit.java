package com.example.angsurinaja.model;

import com.example.angsurinaja.util.PerhitunganKredit;

import java.util.ArrayList;
import java.util.List;

public class Kredit {
    private int id;
    private final int pelangganId;
    private final JenisKredit jenis;
    private final String namaBarang;
    private final long hargaTotal;
    private final long uangMuka;
    private final long hargaModal;   // harga beli barang oleh toko
    private final double bungaPersenPerTahun;
    private final int tenorBulan;
    private final long tanggalMulai;
    private final long tanggalJatuhTempo;
    private final List<Pembayaran> daftarPembayaran = new ArrayList<>();

    public Kredit(int pelangganId, JenisKredit jenis, String namaBarang,
                  long hargaTotal, long uangMuka, long hargaModal,
                  double bungaPersenPerTahun, int tenorBulan,
                  long tanggalMulai, long tanggalJatuhTempo) {
        this.pelangganId = pelangganId;
        this.jenis = jenis;
        this.namaBarang = namaBarang;
        this.hargaTotal = hargaTotal;
        this.uangMuka = uangMuka;
        this.hargaModal = hargaModal;
        this.bungaPersenPerTahun = bungaPersenPerTahun;
        this.tenorBulan = tenorBulan;
        this.tanggalMulai = tanggalMulai;
        // Kendaraan/elektronik: jatuh tempo dihitung dari tenor.
        // Sembako: pakai tanggal yang diisi pemilik toko.
        this.tanggalJatuhTempo = jenis.isAdaTenor()
                ? PerhitunganKredit.hitungTanggalJatuhTempo(tanggalMulai, tenorBulan)
                : tanggalJatuhTempo;
    }

    // ---- Getter ----
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getPelangganId() { return pelangganId; }
    public JenisKredit getJenis() { return jenis; }
    public String getNamaBarang() { return namaBarang; }
    public long getHargaTotal() { return hargaTotal; }
    public long getUangMuka() { return uangMuka; }
    public long getHargaModal() { return hargaModal; }
    public double getBungaPersenPerTahun() { return bungaPersenPerTahun; }
    public int getTenorBulan() { return tenorBulan; }
    public long getTanggalMulai() { return tanggalMulai; }
    public long getTanggalJatuhTempo() { return tanggalJatuhTempo; }
    public List<Pembayaran> getDaftarPembayaran() { return daftarPembayaran; }

    // ---- Logika ----
    public void tambahPembayaran(Pembayaran p) { daftarPembayaran.add(p); }

    // Yang masih harus dicicil pelanggan (di luar uang muka)
    public long getTotalKredit() {
        if (jenis.isAdaTenor()) {
            long pokok = PerhitunganKredit.hitungPokok(hargaTotal, uangMuka);
            return PerhitunganKredit.hitungTotalKredit(pokok, bungaPersenPerTahun, tenorBulan);
        }
        return hargaTotal; // sembako: tanpa bunga
    }

    // Nilai penjualan bagi toko = uang muka + total kredit (sudah termasuk bunga)
    public long getNilaiPenjualan() {
        return uangMuka + getTotalKredit();
    }

    public long getTotalDibayar() {
        long total = 0;
        for (Pembayaran p : daftarPembayaran) total += p.getNominal();
        return total;
    }

    public long getSisa() {
        return PerhitunganKredit.hitungSisa(getTotalKredit(), getTotalDibayar());
    }

    public long getCicilanPerBulan() {
        if (!jenis.isAdaTenor()) return 0;
        return PerhitunganKredit.hitungCicilanPerBulan(getTotalKredit(), tenorBulan);
    }

    public int getTunggakanBulan(long sekarang) {
        if (!jenis.isAdaTenor()) return 0;
        int bulanBerjalan = PerhitunganKredit.hitungBulanBerjalan(tanggalMulai, sekarang, tenorBulan);
        return PerhitunganKredit.hitungTunggakanBulan(getTotalDibayar(), getCicilanPerBulan(), bulanBerjalan);
    }

    public long getHariLewatTempo(long sekarang) {
        return PerhitunganKredit.hitungHariLewatTempo(tanggalJatuhTempo, sekarang);
    }

    public PerhitunganKredit.StatusTagihan getStatusTagihan(long sekarang) {
        return PerhitunganKredit.hitungStatusTagihan(
                jenis.isAdaTenor(), getSisa(),
                getTunggakanBulan(sekarang), getHariLewatTempo(sekarang));
    }

    // Nominal yang seharusnya sudah dibayar tapi belum
    public long getNominalTunggakan(long sekarang) {
        if (getSisa() <= 0) return 0;
        if (jenis.isAdaTenor()) {
            return Math.min(getTunggakanBulan(sekarang) * getCicilanPerBulan(), getSisa());
        }
        PerhitunganKredit.StatusTagihan s = getStatusTagihan(sekarang);
        boolean menunggak = s == PerhitunganKredit.StatusTagihan.BELUM_BAYAR
                || s == PerhitunganKredit.StatusTagihan.MACET;
        return menunggak ? getSisa() : 0;
    }
}