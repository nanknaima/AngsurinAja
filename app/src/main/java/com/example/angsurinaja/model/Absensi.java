package com.example.angsurinaja.model;

public class Absensi {

    public enum Status { HADIR, IZIN, ALPA }

    private final long tanggal;
    private final Status status;

    public Absensi(long tanggal, Status status) {
        this.tanggal = tanggal;
        this.status = status;
    }

    public long getTanggal() { return tanggal; }
    public Status getStatus() { return status; }
}