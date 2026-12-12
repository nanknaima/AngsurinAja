package com.example.angsurinaja;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.angsurinaja.data.DataStore;
import com.example.angsurinaja.model.AkunPengguna;
import com.example.angsurinaja.model.Karyawan;
import com.example.angsurinaja.model.Peran;
import com.example.angsurinaja.util.FormatUtil;
import com.example.angsurinaja.util.HakAkses;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class HomeFragment extends Fragment {
    private Peran peran = Peran.PELANGGAN;
    private String username;

    public HomeFragment() {
        super(R.layout.fragment_home);
    }

    public static HomeFragment newInstance(Peran peran, String username) {
        HomeFragment fragment = new HomeFragment();
        fragment.setArguments(ArgumenPengguna.buat(peran, username));
        return fragment;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        peran = ArgumenPengguna.peran(getArguments());
        username = ArgumenPengguna.username(getArguments());

        boolean ringkasanUsaha = HakAkses.boleh(peran, HakAkses.Izin.LIHAT_RINGKASAN_USAHA);
        boolean targetTagihan = HakAkses.boleh(peran, HakAkses.Izin.LIHAT_TARGET_TAGIHAN);
        boolean pengingat = HakAkses.boleh(peran, HakAkses.Izin.LIHAT_PENGINGAT_CICILAN);
        boolean kreditSaya = HakAkses.boleh(peran, HakAkses.Izin.LIHAT_KREDIT_SAYA);

        ((TextView) view.findViewById(R.id.tvInfoAkses)).setText(teksInfoAkses());
        ((TextView) view.findViewById(R.id.tvJudulRingkasan)).setText(ringkasanUsaha
                ? R.string.judul_ringkasan
                : targetTagihan ? R.string.judul_target_tagihan : R.string.judul_tagihan_saya);
        view.findViewById(R.id.cardRingkasan).setVisibility(ringkasanUsaha ? View.VISIBLE : View.GONE);
        view.findViewById(R.id.cardFiturDibatasi).setVisibility(ringkasanUsaha ? View.GONE : View.VISIBLE);
        view.findViewById(R.id.cardTagihanKaryawan).setVisibility(targetTagihan ? View.VISIBLE : View.GONE);
        view.findViewById(R.id.containerPengingat).setVisibility(pengingat ? View.VISIBLE : View.GONE);
        view.findViewById(R.id.cardJumlahPelanggan).setVisibility(
                HakAkses.boleh(peran, HakAkses.Izin.LIHAT_JUMLAH_PELANGGAN) ? View.VISIBLE : View.GONE);

        Button btnHomePelanggan = view.findViewById(R.id.btnHomePelanggan);
        btnHomePelanggan.setText(kreditSaya ? R.string.menu_kredit_saya : R.string.aksi_kelola_pelanggan);
        view.findViewById(R.id.btnHomeKatalog).setOnClickListener(v -> pilihMenu(R.id.nav_kredit, 0));
        btnHomePelanggan.setOnClickListener(v -> pilihMenu(R.id.nav_kredit, 1));
        perbaruiDashboard(view);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getView() != null) {
            perbaruiDashboard(getView());
        }
    }

    private int teksInfoAkses() {
        if (peran == Peran.ADMIN) return R.string.info_akses_admin;
        if (peran == Peran.KARYAWAN) return R.string.info_akses_karyawan;
        return R.string.info_akses_pelanggan;
    }

    private void perbaruiDashboard(View view) {
        DataStore store = DataStore.getInstance();
        long sekarang = System.currentTimeMillis();
        AkunPengguna akun = store.cariAkun(username);

        if (HakAkses.boleh(peran, HakAkses.Izin.LIHAT_RINGKASAN_USAHA)) {
            ((TextView) view.findViewById(R.id.tvTotalPiutang))
                    .setText(FormatUtil.rupiah(store.totalPiutang()));
            ((TextView) view.findViewById(R.id.tvKas))
                    .setText(FormatUtil.rupiah(store.kasDiterimaBulan(sekarang)));
            ((TextView) view.findViewById(R.id.tvLaba))
                    .setText(FormatUtil.rupiah(store.labaBersihBulan(sekarang)));
        }
        if (HakAkses.boleh(peran, HakAkses.Izin.LIHAT_TARGET_TAGIHAN) && akun != null) {
            tampilkanTagihanKaryawan(view, store.cariKaryawan(akun.getIdTerkait()), sekarang);
        }
        if (HakAkses.boleh(peran, HakAkses.Izin.LIHAT_PENGINGAT_CICILAN) && akun != null) {
            TampilanKredit.isiRingkasanPelanggan(view.findViewById(R.id.containerPengingat),
                    akun.getIdTerkait(), false);
        }
        ((TextView) view.findViewById(R.id.tvJumlahPelanggan))
                .setText(String.valueOf(store.semuaPelanggan().size()));
        ((TextView) view.findViewById(R.id.tvDashboardDate))
                .setText(new SimpleDateFormat("EEEE, dd MMMM yyyy", new Locale("id", "ID"))
                        .format(new Date(sekarang)));
        ((TextView) view.findViewById(R.id.tvDashboardBulan))
                .setText(new SimpleDateFormat("MMMM yyyy", new Locale("id", "ID"))
                        .format(new Date(sekarang)));
    }

    private void tampilkanTagihanKaryawan(View view, Karyawan karyawan, long sekarang) {
        if (karyawan == null) return;
        DataStore store = DataStore.getInstance();
        long tunggakan = store.totalTunggakan(sekarang);
        long hasilBulanIni = store.totalDitagihOleh(karyawan.getId(), sekarang);
        long hasilHariIni = store.totalDitagihOlehHariIni(karyawan.getId(), sekarang);
        long target = tunggakan + hasilBulanIni;
        int persen = target <= 0 ? 100 : (int) Math.min(100, hasilBulanIni * 100 / target);

        ((TextView) view.findViewById(R.id.tvTargetTagihan)).setText(FormatUtil.rupiah(target));
        ((ProgressBar) view.findViewById(R.id.progressTagihan)).setProgress(persen);
        ((TextView) view.findViewById(R.id.tvPersenTarget)).setText(
                getString(R.string.format_persen_target, persen, FormatUtil.rupiah(tunggakan)));
        ((TextView) view.findViewById(R.id.tvTagihanHariIni)).setText(FormatUtil.rupiah(hasilHariIni));
        ((TextView) view.findViewById(R.id.tvTagihanBulanIni)).setText(FormatUtil.rupiah(hasilBulanIni));
        ((TextView) view.findViewById(R.id.tvEstimasiBonusBeranda)).setText(getString(
                R.string.format_estimasi_bonus_beranda, FormatUtil.rupiah(store.hitungBonus(karyawan, sekarang)),
                KelolaBarang.formatPersen(karyawan.getPersenBonus())));
    }

    private void pilihMenu(int idMenu, int indeksTab) {
        if (requireActivity() instanceof DashboardActivity) {
            ((DashboardActivity) requireActivity()).bukaMenu(idMenu, indeksTab);
        }
    }
}
