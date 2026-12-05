package com.example.angsurinaja.util;

import java.util.Calendar;

public class PerhitunganKredit {

    private static final long HARI_MILIS = 24L * 60 * 60 * 1000;

    public enum Status { LUNAS, LANCAR, JATUH_TEMPO }

    // Urutan enum = tingkat keparahan (LUNAS paling ringan, MACET paling berat)
    public enum StatusTagihan { LUNAS, LANCAR, BELUM_BAYAR, MACET }

    // Pokok = harga - uang muka (tidak boleh negatif)
    public static long hitungPokok(long harga, long uangMuka) {
        return Math.max(harga - uangMuka, 0);
    }

    // Bunga flat per tahun: total = pokok + pokok * bunga% * (tenor/12)
    public static long hitungTotalKredit(long pokok, double bungaPersenPerTahun, int tenorBulan) {
        double bunga = pokok * (bungaPersenPerTahun / 100.0) * (tenorBulan / 12.0);
        return Math.round(pokok + bunga);
    }

    // Dibulatkan ke atas
    public static long hitungCicilanPerBulan(long totalKredit, int tenorBulan) {
        if (tenorBulan <= 0) return 0;
        return (long) Math.ceil((double) totalKredit / tenorBulan);
    }

    public static long hitungSisa(long totalKredit, long totalDibayar) {
        return Math.max(totalKredit - totalDibayar, 0);
    }

    public static int hitungPersenTerbayar(long totalKredit, long totalDibayar) {
        if (totalKredit <= 0) return 0;
        return (int) Math.min(100, totalDibayar * 100 / totalKredit);
    }

    public static long hitungTanggalJatuhTempo(long mulaiMillis, int tenorBulan) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(mulaiMillis);
        c.add(Calendar.MONTH, tenorBulan);
        return c.getTimeInMillis();
    }

    public static Status hitungStatus(long sisa, long jatuhTempoMillis, long sekarangMillis) {
        if (sisa <= 0) return Status.LUNAS;
        if (sekarangMillis > jatuhTempoMillis) return Status.JATUH_TEMPO;
        return Status.LANCAR;
    }

    // ---- Tambahan Fase A ----

    // Berapa bulan penuh sudah berlalu sejak kredit dimulai (maksimal sebanyak tenor)
    public static int hitungBulanBerjalan(long mulaiMillis, long sekarangMillis, int tenorBulan) {
        Calendar mulai = Calendar.getInstance();
        mulai.setTimeInMillis(mulaiMillis);
        Calendar sekarang = Calendar.getInstance();
        sekarang.setTimeInMillis(sekarangMillis);

        int bulan = (sekarang.get(Calendar.YEAR) - mulai.get(Calendar.YEAR)) * 12
                + (sekarang.get(Calendar.MONTH) - mulai.get(Calendar.MONTH));
        if (sekarang.get(Calendar.DAY_OF_MONTH) < mulai.get(Calendar.DAY_OF_MONTH)) {
            bulan--;
        }
        return Math.max(0, Math.min(bulan, tenorBulan));
    }

    // Tunggakan = cicilan yang seharusnya sudah dibayar - cicilan yang sudah dibayar
    public static int hitungTunggakanBulan(long totalDibayar, long cicilanPerBulan, int bulanBerjalan) {
        if (cicilanPerBulan <= 0) return 0;
        int terbayar = (int) (totalDibayar / cicilanPerBulan);
        return Math.max(bulanBerjalan - terbayar, 0);
    }

    // Berapa hari sudah lewat jatuh tempo (dibulatkan ke atas, 0 kalau belum lewat)
    public static long hitungHariLewatTempo(long jatuhTempoMillis, long sekarangMillis) {
        if (sekarangMillis <= jatuhTempoMillis) return 0;
        long selisih = sekarangMillis - jatuhTempoMillis;
        return (selisih + HARI_MILIS - 1) / HARI_MILIS;
    }

    public static StatusTagihan hitungStatusTagihan(boolean adaTenor, long sisa,
                                                    int tunggakanBulan, long hariLewatTempo) {
        if (sisa <= 0) return StatusTagihan.LUNAS;

        if (adaTenor) {
            if (tunggakanBulan >= 2) return StatusTagihan.MACET;
            if (tunggakanBulan == 1) return StatusTagihan.BELUM_BAYAR;
            return StatusTagihan.LANCAR;
        } else {
            if (hariLewatTempo > 30) return StatusTagihan.MACET;
            if (hariLewatTempo > 0) return StatusTagihan.BELUM_BAYAR;
            return StatusTagihan.LANCAR;
        }
    }
}