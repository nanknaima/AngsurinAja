package com.example.angsurinaja.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class SimulasiKredit {
    private BigDecimal hargaProduk;
    private BigDecimal uangMuka;
    private BigDecimal bungaBulanan;
    private BigDecimal biayaAdmin;
    private int tenorBulan;

    public SimulasiKredit() {
        this(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, 0);
    }

    public SimulasiKredit(BigDecimal hargaProduk, BigDecimal uangMuka,
                          BigDecimal bungaBulanan, BigDecimal biayaAdmin, int tenorBulan) {
        this.hargaProduk = nilaiAtauNol(hargaProduk);
        this.uangMuka = nilaiAtauNol(uangMuka);
        this.bungaBulanan = nilaiAtauNol(bungaBulanan);
        this.biayaAdmin = nilaiAtauNol(biayaAdmin);
        this.tenorBulan = tenorBulan;
    }

    public BigDecimal getPokokPembiayaan() {
        return hargaProduk.subtract(uangMuka).max(BigDecimal.ZERO);
    }

    public BigDecimal getTotalBunga() {
        return getPokokPembiayaan()
                .multiply(bungaBulanan)
                .multiply(BigDecimal.valueOf(Math.max(tenorBulan, 0)))
                .setScale(0, RoundingMode.HALF_UP);
    }

    public BigDecimal getTotalPembayaran() {
        return getPokokPembiayaan()
                .add(getTotalBunga())
                .add(biayaAdmin)
                .setScale(0, RoundingMode.HALF_UP);
    }

    public BigDecimal getAngsuranBulanan() {
        if (tenorBulan <= 0) return BigDecimal.ZERO;
        return getTotalPembayaran()
                .divide(BigDecimal.valueOf(tenorBulan), 0, RoundingMode.HALF_UP);
    }

    public BigDecimal getHargaProduk() { return hargaProduk; }
    public void setHargaProduk(BigDecimal hargaProduk) {
        this.hargaProduk = nilaiAtauNol(hargaProduk);
    }

    public BigDecimal getUangMuka() { return uangMuka; }
    public void setUangMuka(BigDecimal uangMuka) {
        this.uangMuka = nilaiAtauNol(uangMuka);
    }

    public BigDecimal getBungaBulanan() { return bungaBulanan; }
    public void setBungaBulanan(BigDecimal bungaBulanan) {
        this.bungaBulanan = nilaiAtauNol(bungaBulanan);
    }

    public BigDecimal getBiayaAdmin() { return biayaAdmin; }
    public void setBiayaAdmin(BigDecimal biayaAdmin) {
        this.biayaAdmin = nilaiAtauNol(biayaAdmin);
    }

    public int getTenorBulan() { return tenorBulan; }
    public void setTenorBulan(int tenorBulan) { this.tenorBulan = tenorBulan; }

    private static BigDecimal nilaiAtauNol(BigDecimal nilai) {
        return nilai == null ? BigDecimal.ZERO : nilai;
    }
}
