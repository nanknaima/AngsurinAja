package com.example.angsurinaja.data;

import com.example.angsurinaja.model.Absensi;
import com.example.angsurinaja.model.BarangMasuk;
import com.example.angsurinaja.model.BiayaOperasional;
import com.example.angsurinaja.model.JenisKredit;
import com.example.angsurinaja.model.Karyawan;
import com.example.angsurinaja.model.Kredit;
import com.example.angsurinaja.model.Pelanggan;
import com.example.angsurinaja.model.Pembayaran;
import com.example.angsurinaja.util.PerhitunganKredit;
import com.example.angsurinaja.util.PerhitunganKredit.StatusTagihan;
import com.example.angsurinaja.util.PerhitunganUsaha;
import com.example.angsurinaja.util.PeriodeUtil;

import java.util.ArrayList;
import java.util.List;

public class DataStore {
    private static DataStore instance;

    private final List<Pelanggan> daftarPelanggan = new ArrayList<>();
    private final List<Kredit> daftarKredit = new ArrayList<>();
    private final List<Karyawan> daftarKaryawan = new ArrayList<>();
    private final List<BarangMasuk> daftarBarangMasuk = new ArrayList<>();
    private final List<BiayaOperasional> daftarBiaya = new ArrayList<>();

    private int idPelanggan = 1;
    private int idKredit = 1;
    private int idKaryawan = 1;
    private int idBarang = 1;
    private int idBiaya = 1;

    private DataStore() { }

    // Singleton: semua Activity/Fragment memakai satu objek yang sama
    public static DataStore getInstance() {
        if (instance == null) {
            instance = new DataStore();
        }
        return instance;
    }

    // =============== PELANGGAN ===============
    public void tambahPelanggan(Pelanggan p) {
        p.setId(idPelanggan++);
        daftarPelanggan.add(p);
    }

    public Pelanggan cariPelanggan(int id) {
        for (Pelanggan p : daftarPelanggan) {
            if (p.getId() == id) return p;
        }
        return null;
    }

    public List<Pelanggan> semuaPelanggan() { return daftarPelanggan; }

    // Menghapus pelanggan juga menghapus seluruh kreditnya
    public void hapusPelanggan(int id) {
        Pelanggan p = cariPelanggan(id);
        if (p == null) return;
        daftarKredit.removeIf(k -> k.getPelangganId() == id);
        daftarPelanggan.remove(p);
    }

    // =============== KREDIT ===============
    public void tambahKredit(Kredit k) {
        k.setId(idKredit++);
        daftarKredit.add(k);
    }

    public Kredit cariKredit(int id) {
        for (Kredit k : daftarKredit) {
            if (k.getId() == id) return k;
        }
        return null;
    }

    public void hapusKredit(int id) {
        Kredit k = cariKredit(id);
        if (k != null) daftarKredit.remove(k);
    }

    public List<Kredit> semuaKredit() { return daftarKredit; }

    public List<Kredit> kreditBerdasarkanJenis(JenisKredit jenis) {
        List<Kredit> hasil = new ArrayList<>();
        for (Kredit k : daftarKredit) {
            if (k.getJenis() == jenis) hasil.add(k);
        }
        return hasil;
    }

    public List<Kredit> kreditMilikPelanggan(int pelangganId) {
        List<Kredit> hasil = new ArrayList<>();
        for (Kredit k : daftarKredit) {
            if (k.getPelangganId() == pelangganId) hasil.add(k);
        }
        return hasil;
    }

    // =============== KARYAWAN ===============
    public void tambahKaryawan(Karyawan k) {
        k.setId(idKaryawan++);
        daftarKaryawan.add(k);
    }

    public Karyawan cariKaryawan(int id) {
        for (Karyawan k : daftarKaryawan) {
            if (k.getId() == id) return k;
        }
        return null;
    }

    public List<Karyawan> semuaKaryawan() { return daftarKaryawan; }

    // =============== BARANG MASUK & BIAYA ===============
    public void tambahBarangMasuk(BarangMasuk b) {
        b.setId(idBarang++);
        daftarBarangMasuk.add(b);
    }

    public List<BarangMasuk> semuaBarangMasuk() { return daftarBarangMasuk; }

    public void tambahBiaya(BiayaOperasional b) {
        b.setId(idBiaya++);
        daftarBiaya.add(b);
    }

    public List<BiayaOperasional> semuaBiaya() { return daftarBiaya; }

    // =============== RINGKASAN PIUTANG / PELANGGAN ===============
    public long totalPiutang() {
        long total = 0;
        for (Kredit k : daftarKredit) total += k.getSisa();
        return total;
    }

    public long sisaPiutangPelanggan(int pelangganId) {
        long total = 0;
        for (Kredit k : kreditMilikPelanggan(pelangganId)) total += k.getSisa();
        return total;
    }

    // Status pelanggan = status kredit yang paling parah
    public StatusTagihan statusPelanggan(int pelangganId, long sekarang) {
        StatusTagihan terburuk = StatusTagihan.LUNAS;
        for (Kredit k : kreditMilikPelanggan(pelangganId)) {
            StatusTagihan s = k.getStatusTagihan(sekarang);
            if (s.ordinal() > terburuk.ordinal()) terburuk = s;
        }
        return terburuk;
    }

    public int jumlahPelangganDenganStatus(StatusTagihan status, long sekarang) {
        int jumlah = 0;
        for (Pelanggan p : daftarPelanggan) {
            if (statusPelanggan(p.getId(), sekarang) == status) jumlah++;
        }
        return jumlah;
    }

    public long totalTunggakan(long sekarang) {
        long total = 0;
        for (Kredit k : daftarKredit) total += k.getNominalTunggakan(sekarang);
        return total;
    }

    public long totalPiutangMacet(long sekarang) {
        long total = 0;
        for (Kredit k : daftarKredit) {
            if (k.getStatusTagihan(sekarang) == StatusTagihan.MACET) total += k.getSisa();
        }
        return total;
    }

    // Pembayaran yang masuk pada bulan acuan
    public long totalDibayarBulan(long acuanBulan) {
        long total = 0;
        for (Kredit k : daftarKredit) {
            for (Pembayaran p : k.getDaftarPembayaran()) {
                if (PeriodeUtil.dalamBulan(p.getTanggal(), acuanBulan)) total += p.getNominal();
            }
        }
        return total;
    }

    // Kas masuk = pembayaran bulan itu + uang muka kredit yang dimulai bulan itu
    public long kasDiterimaBulan(long acuanBulan) {
        long total = totalDibayarBulan(acuanBulan);
        for (Kredit k : daftarKredit) {
            if (PeriodeUtil.dalamBulan(k.getTanggalMulai(), acuanBulan)) total += k.getUangMuka();
        }
        return total;
    }

    // =============== RINGKASAN USAHA ===============
    public long totalBarangMasukBulan(long bulan) {
        long total = 0;
        for (BarangMasuk b : daftarBarangMasuk) {
            if (PeriodeUtil.dalamBulan(b.getTanggal(), bulan)) total += b.getHargaBeliTotal();
        }
        return total;
    }

    public int jumlahUnitMasukBulan(long bulan) {
        int total = 0;
        for (BarangMasuk b : daftarBarangMasuk) {
            if (PeriodeUtil.dalamBulan(b.getTanggal(), bulan)) total += b.getJumlah();
        }
        return total;
    }

    public long totalPenjualanBulan(long bulan) {
        long total = 0;
        for (Kredit k : daftarKredit) {
            if (PeriodeUtil.dalamBulan(k.getTanggalMulai(), bulan)) total += k.getNilaiPenjualan();
        }
        return total;
    }

    public int jumlahKreditBulan(long bulan) {
        int jumlah = 0;
        for (Kredit k : daftarKredit) {
            if (PeriodeUtil.dalamBulan(k.getTanggalMulai(), bulan)) jumlah++;
        }
        return jumlah;
    }

    public long totalModalBulan(long bulan) {
        long total = 0;
        for (Kredit k : daftarKredit) {
            if (PeriodeUtil.dalamBulan(k.getTanggalMulai(), bulan)) total += k.getHargaModal();
        }
        return total;
    }

    public long totalBiayaBulan(long bulan) {
        long total = 0;
        for (BiayaOperasional b : daftarBiaya) {
            if (PeriodeUtil.dalamBulan(b.getTanggal(), bulan)) total += b.getNominal();
        }
        return total;
    }

    // =============== GAJI KARYAWAN ===============
    // Total pembayaran yang ditagih seorang karyawan pada bulan acuan
    public long totalDitagihOleh(int karyawanId, long bulan) {
        long total = 0;
        for (Kredit k : daftarKredit) {
            for (Pembayaran p : k.getDaftarPembayaran()) {
                if (p.getPenagihId() == karyawanId
                        && PeriodeUtil.dalamBulan(p.getTanggal(), bulan)) {
                    total += p.getNominal();
                }
            }
        }
        return total;
    }

    public long hitungBonus(Karyawan k, long bulan) {
        return PerhitunganUsaha.hitungBonus(totalDitagihOleh(k.getId(), bulan), k.getPersenBonus());
    }

    public long hitungPotongan(Karyawan k, long bulan) {
        int alpa = k.hitungJumlah(Absensi.Status.ALPA, bulan);
        return PerhitunganUsaha.hitungPotongan(alpa, k.getPotonganPerAlpa());
    }

    public long hitungGajiBersih(Karyawan k, long bulan) {
        return PerhitunganUsaha.hitungGajiBersih(
                k.getGajiPokok(), hitungBonus(k, bulan), hitungPotongan(k, bulan));
    }

    public long totalGajiBulan(long bulan) {
        long total = 0;
        for (Karyawan k : daftarKaryawan) total += hitungGajiBersih(k, bulan);
        return total;
    }

    // =============== LABA ===============
    public long labaKotorBulan(long bulan) {
        return PerhitunganUsaha.hitungLabaKotor(totalPenjualanBulan(bulan), totalModalBulan(bulan));
    }

    public long labaBersihBulan(long bulan) {
        return PerhitunganUsaha.hitungLabaBersih(
                labaKotorBulan(bulan), totalBiayaBulan(bulan), totalGajiBulan(bulan));
    }

    // =============== DATA CONTOH UNTUK DEMO ===============
    public void isiDataContohJikaKosong() {
        if (!daftarPelanggan.isEmpty()) return;

        long now = System.currentTimeMillis();
        long hari = 24L * 60 * 60 * 1000;
        long awalBulanIni = PeriodeUtil.awalBulan(now);
        long bulanLalu10 = PeriodeUtil.awalBulanSebelumnya(now) + 10 * hari;

        // ---- Karyawan + absensi ----
        Karyawan andi = new Karyawan("Andi Pratama", "Penagih", 1800000L, 3.0, 100000L);
        andi.tambahAbsensi(new Absensi(now - 1 * hari, Absensi.Status.HADIR));
        andi.tambahAbsensi(new Absensi(now - 2 * hari, Absensi.Status.HADIR));
        andi.tambahAbsensi(new Absensi(now - 3 * hari, Absensi.Status.ALPA));
        andi.tambahAbsensi(new Absensi(now - 4 * hari, Absensi.Status.IZIN));
        tambahKaryawan(andi);

        Karyawan rina = new Karyawan("Rina Wulandari", "Kasir", 1500000L, 1.0, 100000L);
        rina.tambahAbsensi(new Absensi(now - 1 * hari, Absensi.Status.HADIR));
        rina.tambahAbsensi(new Absensi(now - 2 * hari, Absensi.Status.HADIR));
        rina.tambahAbsensi(new Absensi(now - 3 * hari, Absensi.Status.HADIR));
        tambahKaryawan(rina);

        // ---- Pelanggan ----
        Pelanggan budi = new Pelanggan("Budi Santoso", "081234567890", "Jl. Mawar No. 5");
        Pelanggan siti = new Pelanggan("Siti Aminah", "085711223344", "Jl. Melati No. 12");
        Pelanggan ratna = new Pelanggan("Bu Ratna", "082233445566", "Gang Kenanga No. 3");
        Pelanggan joko = new Pelanggan("Pak Joko", "081355667788", "Jl. Anggrek No. 8");
        Pelanggan ahmad = new Pelanggan("Ahmad Fauzi", "087811223399", "Jl. Kamboja No. 21");
        Pelanggan dewi = new Pelanggan("Dewi Lestari", "081299887766", "Jl. Dahlia No. 7");
        tambahPelanggan(budi);
        tambahPelanggan(siti);
        tambahPelanggan(ratna);
        tambahPelanggan(joko);
        tambahPelanggan(ahmad);
        tambahPelanggan(dewi);

        // ---- Budi: motor (lancar, baru mulai bulan ini) + sembako (lunas) ----
        tambahKredit(new Kredit(budi.getId(), JenisKredit.KENDARAAN, "Honda Beat 2022",
                18000000L, 3000000L, 15500000L, 10.0, 12, awalBulanIni, 0L));

        Kredit sembakoBudi = new Kredit(budi.getId(), JenisKredit.SEMBAKO, "Beras dan minyak",
                150000L, 0L, 120000L, 0.0, 0, now - 20 * hari, now + 5 * hari);
        sembakoBudi.tambahPembayaran(new Pembayaran(now - 10 * hari, 150000L, "Lunas", andi.getId()));
        tambahKredit(sembakoBudi);

        // ---- Siti: TV, baru bayar 1 dari 2 cicilan yang jatuh tempo -> belum bayar ----
        Kredit tvSiti = new Kredit(siti.getId(), JenisKredit.ELEKTRONIK, "TV LED 43 inci",
                5000000L, 1000000L, 3500000L, 12.0, 6, now - 65 * hari, 0L);
        tvSiti.tambahPembayaran(new Pembayaran(bulanLalu10, 706667L, "Cicilan 1", andi.getId()));
        tambahKredit(tvSiti);

        // ---- Bu Ratna: sembako, lancar ----
        Kredit sembakoRatna = new Kredit(ratna.getId(), JenisKredit.SEMBAKO, "Beras, minyak, gula",
                350000L, 0L, 300000L, 0.0, 0, awalBulanIni, now + 10 * hari);
        sembakoRatna.tambahPembayaran(new Pembayaran(now - 1 * hari, 100000L, "Bayar sebagian", 0));
        tambahKredit(sembakoRatna);

        // ---- Pak Joko: sembako lewat jatuh tempo 45 hari -> macet ----
        tambahKredit(new Kredit(joko.getId(), JenisKredit.SEMBAKO, "Telur dan mi instan",
                200000L, 0L, 160000L, 0.0, 0, now - 60 * hari, now - 45 * hari));

        // ---- Ahmad: kulkas, 4 cicilan jatuh tempo baru bayar 1 -> macet ----
        Kredit kulkasAhmad = new Kredit(ahmad.getId(), JenisKredit.ELEKTRONIK, "Kulkas 2 pintu",
                3500000L, 500000L, 2800000L, 12.0, 6, now - 125 * hari, 0L);
        kulkasAhmad.tambahPembayaran(new Pembayaran(bulanLalu10, 530000L, "Cicilan 1", andi.getId()));
        tambahKredit(kulkasAhmad);

        // ---- Dewi: HP, baru mulai bulan ini -> lancar ----
        tambahKredit(new Kredit(dewi.getId(), JenisKredit.ELEKTRONIK, "HP Samsung A15",
                2800000L, 300000L, 2400000L, 12.0, 6, awalBulanIni, 0L));

        // ---- Barang masuk ----
        tambahBarangMasuk(new BarangMasuk("Honda Beat 2022", 1, 15500000L, awalBulanIni));
        tambahBarangMasuk(new BarangMasuk("HP Samsung A15", 1, 2400000L, awalBulanIni));
        tambahBarangMasuk(new BarangMasuk("Paket sembako", 20, 2000000L, awalBulanIni));
        tambahBarangMasuk(new BarangMasuk("Kulkas 2 pintu", 1, 2800000L, now - 130 * hari));

        // ---- Biaya operasional ----
        tambahBiaya(new BiayaOperasional("Listrik dan air", 350000L, awalBulanIni));
        tambahBiaya(new BiayaOperasional("Bensin penagihan", 300000L, awalBulanIni));
    }
}