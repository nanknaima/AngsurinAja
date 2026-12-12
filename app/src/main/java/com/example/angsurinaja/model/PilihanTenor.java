package com.example.angsurinaja.model;

public class PilihanTenor {
    private final int tenorBulan;
    private final long angsuranPerBulan;
    private final long totalHargaKredit;
    private final boolean dikoreksi;

    public PilihanTenor(int tenorBulan, long angsuranPerBulan, long uangMuka, boolean dikoreksi) {
        this.tenorBulan = tenorBulan;
        this.angsuranPerBulan = angsuranPerBulan;
        this.totalHargaKredit = uangMuka + angsuranPerBulan * tenorBulan;
        this.dikoreksi = dikoreksi;
    }

    public static PilihanTenor hitungOtomatis(long harga, long uangMuka, double bungaPersenPerTahun, int tenorBulan) {
        SimulasiKredit simulasi = new SimulasiKredit(harga, uangMuka, bungaPersenPerTahun, tenorBulan);
        return new PilihanTenor(tenorBulan, simulasi.getAngsuranBulanan(), uangMuka, false);
    }

    public int getTenorBulan() { return tenorBulan; }
    public long getAngsuranPerBulan() { return angsuranPerBulan; }
    public long getTotalHargaKredit() { return totalHargaKredit; }
    public boolean isDikoreksi() { return dikoreksi; }
}
