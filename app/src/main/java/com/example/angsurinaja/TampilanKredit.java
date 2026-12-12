package com.example.angsurinaja;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;

import com.example.angsurinaja.data.DataStore;
import com.example.angsurinaja.model.Kredit;
import com.example.angsurinaja.util.FormatUtil;
import com.example.angsurinaja.util.PeriodeUtil;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class TampilanKredit {
    public static final int BATAS_HARI_PENGINGAT = 7;

    private TampilanKredit() { }

    public static long sisaHari(Kredit kredit, long sekarang) {
        return PeriodeUtil.selisihHari(sekarang, kredit.getTanggalCicilanBerikutnya());
    }

    public static boolean perluDiingatkan(Kredit kredit, long sekarang) {
        return kredit != null && sisaHari(kredit, sekarang) <= BATAS_HARI_PENGINGAT;
    }

    public static String teksSisaHari(Context context, Kredit kredit, long sekarang) {
        long sisa = sisaHari(kredit, sekarang);
        if (sisa < 0) return context.getString(R.string.format_terlambat_hari, -sisa);
        if (sisa == 0) return context.getString(R.string.label_jatuh_tempo_hari_ini);
        return context.getString(R.string.format_sisa_hari, sisa);
    }

    public static String teksPengingat(Context context, Kredit kredit, long sekarang) {
        return context.getString(R.string.format_pesan_pengingat,
                kredit.getNamaBarang(),
                FormatUtil.rupiah(kredit.getNominalCicilanBerikutnya()),
                FormatUtil.tanggal(kredit.getTanggalCicilanBerikutnya()),
                teksSisaHari(context, kredit, sekarang));
    }

    public static void isiRingkasanPelanggan(LinearLayout container, int pelangganId, boolean denganDaftar) {
        Context context = container.getContext();
        DataStore store = DataStore.getInstance();
        long sekarang = System.currentTimeMillis();
        container.removeAllViews();

        container.addView(buatKartuPengingat(context, store.kreditJatuhTempoTerdekat(pelangganId), sekarang));

        MaterialCardView kartuTotal = buatKartu(context, ContextCompat.getColor(context, R.color.biru));
        LinearLayout isiTotal = buatKolom(context);
        tambahTeks(isiTotal, context.getString(R.string.label_total_harus_dibayar), 13, false,
                ContextCompat.getColor(context, R.color.biru_pucat));
        tambahTeks(isiTotal, FormatUtil.rupiah(store.sisaPiutangPelanggan(pelangganId)), 24, true,
                ContextCompat.getColor(context, R.color.teks_putih));
        tambahTeks(isiTotal, context.getString(R.string.format_jumlah_kredit_aktif,
                        store.kreditAktifPelanggan(pelangganId).size()), 12, false,
                ContextCompat.getColor(context, R.color.biru_pucat));
        kartuTotal.addView(isiTotal);
        container.addView(kartuTotal);

        if (!denganDaftar) return;

        TextView judul = new TextView(context);
        judul.setText(R.string.judul_daftar_kredit_saya);
        judul.setTextSize(18);
        judul.setTypeface(null, Typeface.BOLD);
        judul.setTextColor(ContextCompat.getColor(context, R.color.teks_gelap));
        judul.setPadding(0, dp(context, 12), 0, dp(context, 8));
        container.addView(judul);

        List<Kredit> daftar = store.kreditMilikPelanggan(pelangganId);
        if (daftar.isEmpty()) {
            TextView kosong = new TextView(context);
            kosong.setText(R.string.label_belum_ada_kredit);
            kosong.setTextColor(ContextCompat.getColor(context, R.color.teks_abu));
            container.addView(kosong);
            return;
        }
        for (Kredit kredit : daftar) {
            container.addView(buatKartuKredit(context, kredit));
        }
    }

    public static MaterialCardView buatKartuPengingat(Context context, Kredit kredit, long sekarang) {
        int latar;
        int warnaTeks;
        String judul;
        String isi;
        if (kredit == null) {
            latar = R.color.hijau_lembut;
            warnaTeks = R.color.hijau_tua;
            judul = context.getString(R.string.judul_pengingat_aman);
            isi = context.getString(R.string.pesan_tidak_ada_cicilan);
        } else {
            long sisa = sisaHari(kredit, sekarang);
            if (sisa < 0) {
                latar = R.color.merah_lembut;
                warnaTeks = R.color.merah_tua;
                judul = context.getString(R.string.judul_pengingat_terlambat);
            } else if (sisa <= BATAS_HARI_PENGINGAT) {
                latar = R.color.kuning_lembut;
                warnaTeks = R.color.cokelat_peringatan;
                judul = context.getString(R.string.judul_pengingat_segera);
            } else {
                latar = R.color.hijau_lembut;
                warnaTeks = R.color.hijau_tua;
                judul = context.getString(R.string.judul_pengingat_aman);
            }
            isi = teksPengingat(context, kredit, sekarang);
        }

        MaterialCardView kartu = buatKartu(context, ContextCompat.getColor(context, latar));
        LinearLayout baris = new LinearLayout(context);
        baris.setOrientation(LinearLayout.HORIZONTAL);
        baris.setGravity(Gravity.CENTER_VERTICAL);
        baris.setPadding(dp(context, 16), dp(context, 14), dp(context, 16), dp(context, 14));

        ImageView ikon = new ImageView(context);
        ikon.setImageResource(R.drawable.ic_jadwal);
        ImageViewCompat.setImageTintList(ikon,
                ColorStateList.valueOf(ContextCompat.getColor(context, warnaTeks)));
        LinearLayout.LayoutParams paramIkon = new LinearLayout.LayoutParams(dp(context, 28), dp(context, 28));
        paramIkon.rightMargin = dp(context, 12);
        baris.addView(ikon, paramIkon);

        LinearLayout teks = new LinearLayout(context);
        teks.setOrientation(LinearLayout.VERTICAL);
        tambahTeks(teks, judul, 15, true, ContextCompat.getColor(context, warnaTeks));
        tambahTeks(teks, isi, 13, false, ContextCompat.getColor(context, R.color.teks_gelap));
        baris.addView(teks, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        kartu.addView(baris);
        return kartu;
    }

    public static MaterialCardView buatKartuKredit(Context context, Kredit kredit) {
        MaterialCardView kartu = buatKartu(context, ContextCompat.getColor(context, R.color.teks_putih));
        LinearLayout isi = buatKolom(context);
        int gelap = ContextCompat.getColor(context, R.color.teks_gelap);
        int abu = ContextCompat.getColor(context, R.color.teks_abu);
        int biru = ContextCompat.getColor(context, R.color.biru);

        tambahTeks(isi, kredit.getNamaBarang(), 16, true, gelap);
        tambahTeks(isi, context.getString(kredit.getJenis().getLabelRes()), 12, false, abu);
        if (kredit.getJenis().isAdaTenor()) {
            tambahTeks(isi, context.getString(R.string.format_angsuran_per_bulan,
                    FormatUtil.rupiah(kredit.getCicilanPerBulan())), 13, false, gelap);
            tambahTeks(isi, context.getString(R.string.format_sudah_dibayar_bulan,
                    kredit.getCicilanTerbayar(), kredit.getJumlahCicilan()), 13, false, gelap);
        } else {
            tambahTeks(isi, context.getString(R.string.format_jatuh_tempo,
                    FormatUtil.tanggal(kredit.getTanggalJatuhTempo())), 13, false, gelap);
        }
        if (kredit.isAktif()) {
            tambahTeks(isi, context.getString(R.string.format_sisa_tagihan,
                    FormatUtil.rupiah(kredit.getSisa())), 13, true, biru);
        } else {
            tambahTeks(isi, context.getString(R.string.label_lunas), 13, true,
                    ContextCompat.getColor(context, R.color.hijau_tua));
        }
        kartu.addView(isi);
        return kartu;
    }

    private static MaterialCardView buatKartu(Context context, int warnaLatar) {
        MaterialCardView kartu = new MaterialCardView(context);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(context, 10);
        kartu.setLayoutParams(params);
        kartu.setRadius(dp(context, 16));
        kartu.setCardElevation(dp(context, 1));
        kartu.setCardBackgroundColor(warnaLatar);
        return kartu;
    }

    private static LinearLayout buatKolom(Context context) {
        LinearLayout kolom = new LinearLayout(context);
        kolom.setOrientation(LinearLayout.VERTICAL);
        kolom.setPadding(dp(context, 16), dp(context, 14), dp(context, 16), dp(context, 10));
        return kolom;
    }

    private static void tambahTeks(LinearLayout parent, String teks, int ukuran, boolean tebal, int warna) {
        TextView label = new TextView(parent.getContext());
        label.setText(teks);
        label.setTextSize(ukuran);
        label.setTextColor(warna);
        label.setPadding(0, 0, 0, dp(parent.getContext(), 4));
        if (tebal) label.setTypeface(null, Typeface.BOLD);
        parent.addView(label);
    }

    private static int dp(Context context, int nilai) {
        return (int) (nilai * context.getResources().getDisplayMetrics().density + 0.5f);
    }
}
