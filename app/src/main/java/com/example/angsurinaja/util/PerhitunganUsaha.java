package com.example.angsurinaja.util;

public class PerhitunganUsaha {

    // Bonus = persen bonus x total pembayaran yang ditagih karyawan
    public static long hitungBonus(long totalDitagih, double persenBonus) {
        return Math.round(totalDitagih * persenBonus / 100.0);
    }

    public static long hitungPotongan(int jumlahAlpa, long potonganPerAlpa) {
        return jumlahAlpa * potonganPerAlpa;
    }

    // Gaji bersih = gaji pokok + bonus - potongan (tidak boleh negatif)
    public static long hitungGajiBersih(long gajiPokok, long bonus, long potongan) {
        return Math.max(gajiPokok + bonus - potongan, 0);
    }

    public static long hitungLabaKotor(long totalPenjualan, long totalModal) {
        return totalPenjualan - totalModal;
    }

    // Laba bersih boleh negatif (artinya rugi)
    public static long hitungLabaBersih(long labaKotor, long biayaOperasional, long totalGaji) {
        return labaKotor - biayaOperasional - totalGaji;
    }
}