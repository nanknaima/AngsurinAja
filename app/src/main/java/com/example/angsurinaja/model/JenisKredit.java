package com.example.angsurinaja.model;

public enum JenisKredit {
    KENDARAAN("Kendaraan", true),
    ELEKTRONIK("Elektronik", true),
    SEMBAKO("Sembako", false);

    private final String label;
    private final boolean adaTenor; // true = cicilan bulanan + bunga

    JenisKredit(String label, boolean adaTenor) {
        this.label = label;
        this.adaTenor = adaTenor;
    }

    public String getLabel() { return label; }
    public boolean isAdaTenor() { return adaTenor; }
}