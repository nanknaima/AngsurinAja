package com.example.angsurinaja.model;

import com.example.angsurinaja.util.PerhitunganKredit;

public class SimulasiKredit {
    private final long hargaBarang;
    private final long uangMuka;
    private final double bungaPersenPerTahun;
    private final int tenorBulan;

    public SimulasiKredit(long hargaBarang, long uangMuka, double bungaPersenPerTahun, int tenorBulan) {
        this.hargaBarang = Math.max(hargaBarang, 0);
        this.uangMuka = Math.max(uangMuka, 0);
        this.bungaPersenPerTahun = Math.max(bungaPersenPerTahun, 0);
        this.tenorBulan = Math.max(tenorBulan, 0);
    }

    public long getPokokPembiayaan() {
        return PerhitunganKredit.hitungPokok(hargaBarang, uangMuka);
    }

    public long getTotalKredit() {
        return PerhitunganKredit.hitungTotalKredit(getPokokPembiayaan(), bungaPersenPerTahun, tenorBulan);
    }

    public long getTotalBunga() {
        return getTotalKredit() - getPokokPembiayaan();
    }

    public long getAngsuranBulanan() {
        return PerhitunganKredit.hitungCicilanPerBulan(getTotalKredit(), tenorBulan);
    }

    public long getTotalHargaKredit() {
        return uangMuka + getAngsuranBulanan() * tenorBulan;
    }

    public long getHargaBarang() { return hargaBarang; }
    public long getUangMuka() { return uangMuka; }
    public double getBungaPersenPerTahun() { return bungaPersenPerTahun; }
    public int getTenorBulan() { return tenorBulan; }
}
