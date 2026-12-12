package com.example.angsurinaja.util;

import com.example.angsurinaja.model.Peran;

public class HakAkses {

    public enum Izin {
        LIHAT_RINGKASAN_USAHA,
        LIHAT_JUMLAH_PELANGGAN,
        LIHAT_TARGET_TAGIHAN,
        LIHAT_GAJI_SENDIRI,
        LIHAT_PENGINGAT_CICILAN,
        LIHAT_KATALOG,
        SIMULASI_KREDIT,
        KELOLA_BARANG,
        LIHAT_SEMUA_PELANGGAN,
        TAMBAH_PELANGGAN,
        CATAT_PEMBAYARAN,
        HAPUS_DATA,
        LIHAT_KREDIT_SAYA,
        AKSES_MANAJEMEN
    }

    private HakAkses() { }

    public static boolean boleh(Peran peran, Izin izin) {
        if (peran == null || izin == null) return false;
        switch (izin) {
            case LIHAT_KATALOG:
            case SIMULASI_KREDIT:
                return true;
            case LIHAT_JUMLAH_PELANGGAN:
            case LIHAT_SEMUA_PELANGGAN:
            case CATAT_PEMBAYARAN:
                return peran == Peran.ADMIN || peran == Peran.KARYAWAN;
            case LIHAT_TARGET_TAGIHAN:
            case LIHAT_GAJI_SENDIRI:
                return peran == Peran.KARYAWAN;
            case LIHAT_PENGINGAT_CICILAN:
            case LIHAT_KREDIT_SAYA:
                return peran == Peran.PELANGGAN;
            case LIHAT_RINGKASAN_USAHA:
            case KELOLA_BARANG:
            case TAMBAH_PELANGGAN:
            case HAPUS_DATA:
            case AKSES_MANAJEMEN:
                return peran == Peran.ADMIN;
            default:
                return false;
        }
    }
}
