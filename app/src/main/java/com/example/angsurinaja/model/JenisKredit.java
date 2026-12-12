package com.example.angsurinaja.model;

import com.example.angsurinaja.R;

public enum JenisKredit {
    KENDARAAN("Kendaraan", true, R.string.jenis_kendaraan),
    ELEKTRONIK("Elektronik", true, R.string.jenis_elektronik),
    SEMBAKO("Sembako", false, R.string.jenis_sembako);

    private final String label;
    private final boolean adaTenor;
    private final int labelRes;

    JenisKredit(String label, boolean adaTenor, int labelRes) {
        this.label = label;
        this.adaTenor = adaTenor;
        this.labelRes = labelRes;
    }

    public String getLabel() { return label; }
    public boolean isAdaTenor() { return adaTenor; }
    public int getLabelRes() { return labelRes; }
}
