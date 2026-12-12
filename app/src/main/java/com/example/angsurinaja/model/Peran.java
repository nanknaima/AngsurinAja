package com.example.angsurinaja.model;

public enum Peran {
    ADMIN,
    KARYAWAN,
    PELANGGAN;

    public static Peran dariNama(String nama) {
        if (nama == null) return PELANGGAN;
        try {
            return valueOf(nama);
        } catch (IllegalArgumentException e) {
            return PELANGGAN;
        }
    }
}
