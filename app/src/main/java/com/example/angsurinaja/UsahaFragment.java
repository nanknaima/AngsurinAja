package com.example.angsurinaja;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.angsurinaja.data.DataStore;
import com.example.angsurinaja.model.BarangMasuk;
import com.example.angsurinaja.model.BiayaOperasional;
import com.example.angsurinaja.model.Peran;
import com.example.angsurinaja.model.PilihanTenor;
import com.example.angsurinaja.model.Produk;
import com.example.angsurinaja.util.FormatUtil;
import com.example.angsurinaja.util.FotoUtil;
import com.example.angsurinaja.util.HakAkses;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

public class UsahaFragment extends Fragment {
    private LinearLayout containerBarangMasuk;
    private LinearLayout containerDaftarBarang;
    private TextView tvLabaUsaha;
    private TextView tvRingkasanUsaha;
    private TextView tvBulanUsaha;
    private Peran peran = Peran.PELANGGAN;
    private Consumer<String> penerimaFoto;

    private final ActivityResultLauncher<String> pemilihGambar = registerForActivityResult(
            new ActivityResultContracts.GetContent(), uri -> {
                Consumer<String> penerima = penerimaFoto;
                penerimaFoto = null;
                if (penerima == null || uri == null) return;
                penerima.accept(FotoUtil.salinKeInternal(requireContext(), uri, "barang"));
            });

    private final KelolaBarang.PemilihFoto pemilihFoto = hasil -> {
        penerimaFoto = hasil;
        pemilihGambar.launch("image/*");
    };

    public UsahaFragment() {
        super(R.layout.fragment_usaha);
    }

    public static UsahaFragment newInstance(Peran peran, String username) {
        UsahaFragment fragment = new UsahaFragment();
        fragment.setArguments(ArgumenPengguna.buat(peran, username));
        return fragment;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        peran = ArgumenPengguna.peran(getArguments());
        containerBarangMasuk = view.findViewById(R.id.containerBarangMasuk);
        containerDaftarBarang = view.findViewById(R.id.containerDaftarBarang);
        tvLabaUsaha = view.findViewById(R.id.tvLabaUsaha);
        tvRingkasanUsaha = view.findViewById(R.id.tvRingkasanUsaha);
        tvBulanUsaha = view.findViewById(R.id.tvBulanUsaha);

        boolean bolehKelola = HakAkses.boleh(peran, HakAkses.Izin.KELOLA_BARANG);
        View btnCatatBarang = view.findViewById(R.id.btnCatatBarang);
        View btnTambahBarang = view.findViewById(R.id.btnTambahBarangUsaha);
        btnCatatBarang.setVisibility(bolehKelola ? View.VISIBLE : View.GONE);
        btnTambahBarang.setVisibility(bolehKelola ? View.VISIBLE : View.GONE);
        btnCatatBarang.setOnClickListener(v ->
                KelolaBarang.tampilkanFormBarangMasuk(this, null, this::perbaruiHalaman));
        btnTambahBarang.setOnClickListener(v ->
                KelolaBarang.tampilkanFormBarang(this, null, pemilihFoto, this::perbaruiHalaman));
        view.findViewById(R.id.btnCatatBiaya).setOnClickListener(v -> tampilkanFormBiaya());
        perbaruiHalaman();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (containerBarangMasuk != null) {
            perbaruiHalaman();
        }
    }

    private void perbaruiHalaman() {
        if (!isAdded()) return;
        DataStore store = DataStore.getInstance();
        long sekarang = System.currentTimeMillis();
        tvBulanUsaha.setText(new SimpleDateFormat("MMMM yyyy", new Locale("id", "ID"))
                .format(new Date(sekarang)));
        tvLabaUsaha.setText(FormatUtil.rupiah(store.labaBersihBulan(sekarang)));
        tvRingkasanUsaha.setText(getString(R.string.format_ringkasan_usaha,
                store.jumlahKreditBulan(sekarang),
                FormatUtil.rupiah(store.totalPenjualanBulan(sekarang)),
                store.jumlahUnitMasukBulan(sekarang),
                FormatUtil.rupiah(store.totalBiayaBulan(sekarang))));

        tampilkanDaftarBarang();

        containerBarangMasuk.removeAllViews();
        List<BarangMasuk> barangMasuk = store.semuaBarangMasuk();
        if (barangMasuk.isEmpty()) {
            tambahPesanKosong(containerBarangMasuk);
            return;
        }
        for (int i = barangMasuk.size() - 1; i >= 0 && i >= barangMasuk.size() - 5; i--) {
            BarangMasuk barang = barangMasuk.get(i);
            MaterialCardView card = buatKartu();
            LinearLayout content = buatKolom();
            card.addView(content);
            tambahTeks(content, barang.getNamaBarang(), 16, true, "#182230");
            tambahTeks(content, getString(R.string.format_unit_dan_tanggal,
                    barang.getJumlah(), FormatUtil.tanggal(barang.getTanggal())), 13, false, "#667085");
            tambahTeks(content, getString(R.string.format_modal,
                    FormatUtil.rupiah(barang.getHargaBeliTotal())), 13, true, "#174EA6");
            containerBarangMasuk.addView(card);
        }
    }

    private void tampilkanDaftarBarang() {
        containerDaftarBarang.removeAllViews();
        List<Produk> daftarProduk = DataStore.getInstance().semuaProduk();
        if (daftarProduk.isEmpty()) {
            tambahPesanKosong(containerDaftarBarang);
            return;
        }
        boolean bolehKelola = HakAkses.boleh(peran, HakAkses.Izin.KELOLA_BARANG);
        for (Produk produk : daftarProduk) {
            MaterialCardView card = buatKartu();
            LinearLayout content = buatKolom();
            card.addView(content);
            tambahTeks(content, produk.getNama(), 16, true, "#182230");
            tambahTeks(content, getString(R.string.format_kategori_dan_stok,
                    getString(produk.getKategori().getLabelRes()), produk.getStok()), 13, false,
                    produk.isTersedia() ? "#667085" : "#B42318");
            PilihanTenor tenor = produk.tenorAngsuranTerendah();
            String harga = getString(R.string.format_harga_cash, FormatUtil.rupiah(produk.getHarga()));
            if (tenor != null) {
                harga += "  ·  " + getString(R.string.format_angsuran_tenor,
                        FormatUtil.rupiah(tenor.getAngsuranPerBulan()), tenor.getTenorBulan());
            }
            tambahTeks(content, harga, 13, true, "#174EA6");

            if (bolehKelola) {
                LinearLayout aksi = new LinearLayout(requireContext());
                aksi.setGravity(Gravity.END);
                aksi.addView(buatTombolTeks(R.string.aksi_edit, v ->
                        KelolaBarang.tampilkanFormBarang(this, produk, pemilihFoto, this::perbaruiHalaman)));
                aksi.addView(buatTombolTeks(R.string.aksi_stok_masuk, v ->
                        KelolaBarang.tampilkanFormBarangMasuk(this, produk, this::perbaruiHalaman)));
                aksi.addView(buatTombolTeks(R.string.aksi_hapus, v ->
                        KelolaBarang.konfirmasiHapus(this, produk, this::perbaruiHalaman)));
                content.addView(aksi);
            }
            card.setOnClickListener(v ->
                    KelolaBarang.tampilkanDetail(this, produk, peran, pemilihFoto, this::perbaruiHalaman));
            containerDaftarBarang.addView(card);
        }
    }

    private MaterialButton buatTombolTeks(int teks, View.OnClickListener aksi) {
        MaterialButton tombol = new MaterialButton(requireContext(), null,
                com.google.android.material.R.attr.borderlessButtonStyle);
        tombol.setText(teks);
        tombol.setTextSize(12);
        tombol.setMinWidth(0);
        tombol.setMinimumWidth(0);
        tombol.setOnClickListener(aksi);
        return tombol;
    }

    private void tampilkanFormBiaya() {
        LinearLayout form = buatKolom();
        form.setPadding(dp(20), dp(8), dp(20), 0);
        EditText keterangan = buatInput(
                R.string.hint_keterangan_biaya, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        EditText nominal = buatInput(R.string.hint_nominal_biaya, InputType.TYPE_CLASS_NUMBER);
        form.addView(keterangan);
        form.addView(nominal);

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle(R.string.dialog_tambah_biaya)
                .setView(form)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.aksi_simpan, null)
                .create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String keteranganValue = keterangan.getText().toString().trim();
            long nominalValue;
            try {
                nominalValue = Long.parseLong(nominal.getText().toString().trim());
            } catch (NumberFormatException exception) {
                nominal.setError(getString(R.string.error_nominal_biaya_tidak_valid));
                return;
            }
            if (keteranganValue.isEmpty() || nominalValue <= 0) {
                if (keteranganValue.isEmpty()) keterangan.setError(getString(R.string.error_keterangan_kosong));
                if (nominalValue <= 0) nominal.setError(getString(R.string.error_nominal_nol));
                return;
            }
            DataStore.getInstance().tambahBiaya(
                    new BiayaOperasional(keteranganValue, nominalValue, System.currentTimeMillis()));
            dialog.dismiss();
            perbaruiHalaman();
            Toast.makeText(requireContext(), R.string.pesan_biaya_dicatat, Toast.LENGTH_SHORT).show();
        }));
        dialog.show();
    }

    private EditText buatInput(int hint, int inputType) {
        EditText input = new EditText(requireContext());
        input.setHint(hint);
        input.setInputType(inputType);
        return input;
    }

    private MaterialCardView buatKartu() {
        MaterialCardView card = new MaterialCardView(requireContext());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(10);
        card.setLayoutParams(params);
        card.setRadius(dp(16));
        card.setCardElevation(dp(1));
        card.setCardBackgroundColor(0xFFFFFFFF);
        return card;
    }

    private LinearLayout buatKolom() {
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(16), dp(12), dp(16), dp(12));
        return layout;
    }

    private void tambahTeks(LinearLayout parent, String text, int size, boolean bold, String color) {
        TextView label = new TextView(requireContext());
        label.setText(text);
        label.setTextSize(size);
        label.setTextColor(android.graphics.Color.parseColor(color));
        label.setPadding(0, 0, 0, dp(4));
        if (bold) label.setTypeface(null, android.graphics.Typeface.BOLD);
        parent.addView(label);
    }

    private void tambahPesanKosong(LinearLayout parent) {
        TextView label = new TextView(requireContext());
        label.setText(R.string.label_belum_ada_data);
        label.setTextColor(0xFF667085);
        label.setPadding(dp(8), dp(12), dp(8), dp(12));
        parent.addView(label);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
