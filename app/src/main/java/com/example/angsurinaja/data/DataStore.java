package com.example.angsurinaja.data;

import com.example.angsurinaja.model.Absensi;
import com.example.angsurinaja.model.AkunPengguna;
import com.example.angsurinaja.model.BarangMasuk;
import com.example.angsurinaja.model.BiayaOperasional;
import com.example.angsurinaja.model.JenisKredit;
import com.example.angsurinaja.model.Karyawan;
import com.example.angsurinaja.model.Kredit;
import com.example.angsurinaja.model.Pelanggan;
import com.example.angsurinaja.model.Pembayaran;
import com.example.angsurinaja.model.Peran;
import com.example.angsurinaja.model.Produk;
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
    private final List<Produk> daftarProduk = new ArrayList<>();
    private final List<AkunPengguna> daftarAkun = new ArrayList<>();

    private int idPelanggan = 1;
    private int idKredit = 1;
    private int idKaryawan = 1;
    private int idBarang = 1;
    private int idBiaya = 1;
    private int idProduk = 1;

    private DataStore() { }

    public static DataStore getInstance() {
        if (instance == null) {
            instance = new DataStore();
        }
        return instance;
    }

    public void tambahAkun(AkunPengguna akun) {
        daftarAkun.add(akun);
    }

    public AkunPengguna cariAkun(String username) {
        if (username == null) return null;
        for (AkunPengguna akun : daftarAkun) {
            if (akun.getUsername().equalsIgnoreCase(username.trim())) return akun;
        }
        return null;
    }

    public AkunPengguna masuk(String username, String password, boolean statusAdmin) {
        for (AkunPengguna akun : daftarAkun) {
            if (akun.cocok(username, password)
                    && (akun.getPeran() == Peran.ADMIN) == statusAdmin) {
                return akun;
            }
        }
        return null;
    }

    public void simpanProfil(AkunPengguna akun, String nama, String noHp, String alamat,
                             String email, String bio) {
        akun.setNamaLengkap(nama);
        akun.setNoHp(noHp);
        akun.setAlamat(alamat);
        akun.setEmail(email);
        akun.setBio(bio);
        if (akun.getPeran() == Peran.PELANGGAN) {
            Pelanggan pelanggan = cariPelanggan(akun.getIdTerkait());
            if (pelanggan != null) {
                pelanggan.setNama(nama);
                pelanggan.setNoHp(noHp);
                pelanggan.setAlamat(alamat);
            }
        } else if (akun.getPeran() == Peran.KARYAWAN) {
            Karyawan karyawan = cariKaryawan(akun.getIdTerkait());
            if (karyawan != null) karyawan.setNama(nama);
        }
    }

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

    public void hapusPelanggan(int id) {
        Pelanggan p = cariPelanggan(id);
        if (p == null) return;
        daftarKredit.removeIf(k -> k.getPelangganId() == id);
        daftarPelanggan.remove(p);
    }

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

    public List<Kredit> kreditAktifPelanggan(int pelangganId) {
        List<Kredit> hasil = new ArrayList<>();
        for (Kredit k : kreditMilikPelanggan(pelangganId)) {
            if (k.isAktif()) hasil.add(k);
        }
        return hasil;
    }

    public Kredit kreditJatuhTempoTerdekat(int pelangganId) {
        Kredit terdekat = null;
        for (Kredit k : kreditAktifPelanggan(pelangganId)) {
            if (terdekat == null
                    || k.getTanggalCicilanBerikutnya() < terdekat.getTanggalCicilanBerikutnya()) {
                terdekat = k;
            }
        }
        return terdekat;
    }

    public void catatPembayaran(Kredit kredit, long nominal, String catatan, int penagihId) {
        kredit.tambahPembayaran(new Pembayaran(System.currentTimeMillis(), nominal, catatan, penagihId));
    }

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

    public void tambahProduk(Produk produk) {
        produk.setId(idProduk++);
        daftarProduk.add(produk);
    }

    public Produk cariProduk(int id) {
        for (Produk produk : daftarProduk) {
            if (produk.getId() == id) return produk;
        }
        return null;
    }

    public List<Produk> semuaProduk() { return daftarProduk; }

    public int jumlahKreditAktifProduk(int produkId) {
        int jumlah = 0;
        for (Kredit k : daftarKredit) {
            if (k.getProdukId() == produkId && k.isAktif()) jumlah++;
        }
        return jumlah;
    }

    public boolean hapusProduk(int produkId) {
        Produk produk = cariProduk(produkId);
        if (produk == null || jumlahKreditAktifProduk(produkId) > 0) return false;
        daftarProduk.remove(produk);
        return true;
    }

    public void catatBarangMasuk(Produk produk, int jumlah, long hargaBeliTotal, long tanggal) {
        produk.setStok(produk.getStok() + jumlah);
        tambahBarangMasuk(new BarangMasuk(produk.getId(), produk.getNama(), jumlah, hargaBeliTotal, tanggal));
    }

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

    public long totalDibayarBulan(long acuanBulan) {
        long total = 0;
        for (Kredit k : daftarKredit) {
            for (Pembayaran p : k.getDaftarPembayaran()) {
                if (PeriodeUtil.dalamBulan(p.getTanggal(), acuanBulan)) total += p.getNominal();
            }
        }
        return total;
    }

    public long kasDiterimaBulan(long acuanBulan) {
        long total = totalDibayarBulan(acuanBulan);
        for (Kredit k : daftarKredit) {
            if (PeriodeUtil.dalamBulan(k.getTanggalMulai(), acuanBulan)) total += k.getUangMuka();
        }
        return total;
    }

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

    public long totalDitagihOlehHariIni(int karyawanId, long sekarang) {
        long awal = PeriodeUtil.awalHari(sekarang);
        long total = 0;
        for (Kredit k : daftarKredit) {
            for (Pembayaran p : k.getDaftarPembayaran()) {
                if (p.getPenagihId() == karyawanId
                        && PeriodeUtil.awalHari(p.getTanggal()) == awal) {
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

    public long labaKotorBulan(long bulan) {
        return PerhitunganUsaha.hitungLabaKotor(totalPenjualanBulan(bulan), totalModalBulan(bulan));
    }

    public long labaBersihBulan(long bulan) {
        return PerhitunganUsaha.hitungLabaBersih(
                labaKotorBulan(bulan), totalBiayaBulan(bulan), totalGajiBulan(bulan));
    }

    public void isiDataContohJikaKosong() {
        if (!daftarPelanggan.isEmpty()) return;

        long now = System.currentTimeMillis();
        long hari = 24L * 60 * 60 * 1000;
        long awalBulanIni = PeriodeUtil.awalBulan(now);
        long bulanLalu10 = PeriodeUtil.awalBulanSebelumnya(now) + 10 * hari;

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

        Produk smartphone = new Produk("Smartphone Android",
                "Smartphone layar lebar dengan garansi resmi.", JenisKredit.ELEKTRONIK,
                3499000L, 12,
                "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?auto=format&fit=crop&w=800&q=80",
                500000L, 12.0);
        smartphone.isiTenorOtomatis(6, 12);
        tambahProduk(smartphone);

        Produk motor = new Produk("Sepeda Motor",
                "Sepeda motor irit untuk kebutuhan harian.", JenisKredit.KENDARAAN,
                18500000L, 5,
                "https://images.unsplash.com/photo-1558981806-ec527fa84c39?auto=format&fit=crop&w=800&q=80",
                2000000L, 10.0);
        motor.isiTenorOtomatis(12, 24, 36);
        tambahProduk(motor);

        Produk mesinCuci = new Produk("Mesin Cuci",
                "Mesin cuci hemat energi untuk kebutuhan keluarga.", JenisKredit.SEMBAKO,
                2799000L, 8,
                "https://images.unsplash.com/photo-1626806787461-102c1bfaaea1?auto=format&fit=crop&w=800&q=80",
                300000L, 12.0);
        mesinCuci.isiTenorOtomatis(6, 12);
        tambahProduk(mesinCuci);

        Produk hondaBeat = new Produk("Honda Beat 2022", "Motor matic irit bahan bakar.",
                JenisKredit.KENDARAAN, 18000000L, 1, null, 3000000L, 10.0);
        hondaBeat.isiTenorOtomatis(12, 24, 36);
        tambahProduk(hondaBeat);

        Produk tvLed = new Produk("TV LED 43 inci", "Smart TV Full HD 43 inci.",
                JenisKredit.ELEKTRONIK, 5000000L, 3, null, 1000000L, 12.0);
        tvLed.isiTenorOtomatis(6, 12);
        tambahProduk(tvLed);

        Produk kulkas = new Produk("Kulkas 2 pintu", "Kulkas dua pintu kapasitas besar.",
                JenisKredit.ELEKTRONIK, 3500000L, 0, null, 500000L, 12.0);
        kulkas.isiTenorOtomatis(6, 12);
        tambahProduk(kulkas);

        Produk hpSamsung = new Produk("HP Samsung A15", "Smartphone Samsung Galaxy A15.",
                JenisKredit.ELEKTRONIK, 2800000L, 4, null, 300000L, 12.0);
        hpSamsung.isiTenorOtomatis(6, 12);
        tambahProduk(hpSamsung);

        Kredit motorBudi = new Kredit(budi.getId(), JenisKredit.KENDARAAN, "Honda Beat 2022",
                18000000L, 3000000L, 15500000L, 10.0, 12, awalBulanIni, 0L);
        motorBudi.setProdukId(hondaBeat.getId());
        tambahKredit(motorBudi);

        Kredit sembakoBudi = new Kredit(budi.getId(), JenisKredit.SEMBAKO, "Beras dan minyak",
                150000L, 0L, 120000L, 0.0, 0, now - 20 * hari, now + 5 * hari);
        sembakoBudi.tambahPembayaran(new Pembayaran(now - 10 * hari, 150000L, "Lunas", andi.getId()));
        tambahKredit(sembakoBudi);

        Kredit tvSiti = new Kredit(siti.getId(), JenisKredit.ELEKTRONIK, "TV LED 43 inci",
                5000000L, 1000000L, 3500000L, 12.0, 6, now - 65 * hari, 0L);
        tvSiti.tambahPembayaran(new Pembayaran(bulanLalu10, 706667L, "Cicilan 1", andi.getId()));
        tvSiti.setProdukId(tvLed.getId());
        tambahKredit(tvSiti);

        Kredit sembakoRatna = new Kredit(ratna.getId(), JenisKredit.SEMBAKO, "Beras, minyak, gula",
                350000L, 0L, 300000L, 0.0, 0, awalBulanIni, now + 10 * hari);
        sembakoRatna.tambahPembayaran(new Pembayaran(now - 1 * hari, 100000L, "Bayar sebagian", 0));
        tambahKredit(sembakoRatna);

        tambahKredit(new Kredit(joko.getId(), JenisKredit.SEMBAKO, "Telur dan mi instan",
                200000L, 0L, 160000L, 0.0, 0, now - 60 * hari, now - 45 * hari));

        Kredit kulkasAhmad = new Kredit(ahmad.getId(), JenisKredit.ELEKTRONIK, "Kulkas 2 pintu",
                3500000L, 500000L, 2800000L, 12.0, 6, now - 125 * hari, 0L);
        kulkasAhmad.tambahPembayaran(new Pembayaran(bulanLalu10, 530000L, "Cicilan 1", andi.getId()));
        kulkasAhmad.setProdukId(kulkas.getId());
        tambahKredit(kulkasAhmad);

        Kredit hpDewi = new Kredit(dewi.getId(), JenisKredit.ELEKTRONIK, "HP Samsung A15",
                2800000L, 300000L, 2400000L, 12.0, 6, awalBulanIni, 0L);
        hpDewi.setProdukId(hpSamsung.getId());
        tambahKredit(hpDewi);

        tambahBarangMasuk(new BarangMasuk(hondaBeat.getId(), "Honda Beat 2022", 1, 15500000L, awalBulanIni));
        tambahBarangMasuk(new BarangMasuk(hpSamsung.getId(), "HP Samsung A15", 1, 2400000L, awalBulanIni));
        tambahBarangMasuk(new BarangMasuk("Paket sembako", 20, 2000000L, awalBulanIni));
        tambahBarangMasuk(new BarangMasuk(kulkas.getId(), "Kulkas 2 pintu", 1, 2800000L, now - 130 * hari));

        tambahBiaya(new BiayaOperasional("Listrik dan air", 350000L, awalBulanIni));
        tambahBiaya(new BiayaOperasional("Bensin penagihan", 300000L, awalBulanIni));

        AkunPengguna admin = new AkunPengguna("nanang", "admin123", Peran.ADMIN, 0);
        admin.setNamaLengkap("Nanang");
        admin.setAlamat("Toko AngsurinAja");
        admin.setBio("Pemilik toko AngsurinAja.");
        tambahAkun(admin);

        AkunPengguna kasir = new AkunPengguna("kasir", "kasir123", Peran.KARYAWAN, rina.getId());
        kasir.setNamaLengkap(rina.getNama());
        kasir.setNoHp("081377788899");
        kasir.setAlamat("Jl. Cempaka No. 4");
        tambahAkun(kasir);

        AkunPengguna akunSiti = new AkunPengguna("siti", "pelanggan123", Peran.PELANGGAN, siti.getId());
        akunSiti.setNamaLengkap(siti.getNama());
        akunSiti.setNoHp(siti.getNoHp());
        akunSiti.setAlamat(siti.getAlamat());
        tambahAkun(akunSiti);
    }
}
