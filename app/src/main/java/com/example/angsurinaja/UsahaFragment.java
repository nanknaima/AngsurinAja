package com.example.angsurinaja;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.angsurinaja.data.DataStore;
import com.example.angsurinaja.model.BarangMasuk;
import com.example.angsurinaja.model.BiayaOperasional;
import com.example.angsurinaja.util.FormatUtil;
import com.google.android.material.card.MaterialCardView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class UsahaFragment extends Fragment {
    private LinearLayout containerBarangMasuk;
    private TextView tvLabaUsaha;
    private TextView tvRingkasanUsaha;
    private TextView tvBulanUsaha;

    public UsahaFragment() {
        super(R.layout.fragment_usaha);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        containerBarangMasuk = view.findViewById(R.id.containerBarangMasuk);
        tvLabaUsaha = view.findViewById(R.id.tvLabaUsaha);
        tvRingkasanUsaha = view.findViewById(R.id.tvRingkasanUsaha);
        tvBulanUsaha = view.findViewById(R.id.tvBulanUsaha);
        view.findViewById(R.id.btnCatatBarang).setOnClickListener(v -> tampilkanFormBarang());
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
        DataStore store = DataStore.getInstance();
        long sekarang = System.currentTimeMillis();
        tvBulanUsaha.setText(new SimpleDateFormat("MMMM yyyy", new Locale("id", "ID"))
                .format(new Date(sekarang)));
        tvLabaUsaha.setText(FormatUtil.rupiah(store.labaBersihBulan(sekarang)));
        tvRingkasanUsaha.setText(
                store.jumlahKreditBulan(sekarang) + " transaksi penjualan  ·  "
                        + FormatUtil.rupiah(store.totalPenjualanBulan(sekarang)) + " omzet\n"
                        + store.jumlahUnitMasukBulan(sekarang) + " unit barang masuk  ·  "
                        + FormatUtil.rupiah(store.totalBiayaBulan(sekarang)) + " biaya");

        containerBarangMasuk.removeAllViews();
        List<BarangMasuk> barangMasuk = store.semuaBarangMasuk();
        if (barangMasuk.isEmpty()) {
            tambahPesanKosong();
            return;
        }
        for (int i = barangMasuk.size() - 1; i >= 0 && i >= barangMasuk.size() - 5; i--) {
            BarangMasuk barang = barangMasuk.get(i);
            MaterialCardView card = buatKartu();
            LinearLayout content = buatKolom();
            card.addView(content);
            tambahTeks(content, barang.getNamaBarang(), 16, true, "#182230");
            tambahTeks(content, barang.getJumlah() + " unit  ·  "
                    + FormatUtil.tanggal(barang.getTanggal()), 13, false, "#667085");
            tambahTeks(content, "Modal: " + FormatUtil.rupiah(barang.getHargaBeliTotal()),
                    13, true, "#174EA6");
            containerBarangMasuk.addView(card);
        }
    }

    private void tampilkanFormBarang() {
        LinearLayout form = buatKolom();
        form.setPadding(dp(20), dp(8), dp(20), 0);
        EditText nama = buatInput(R.string.hint_nama_barang, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        EditText jumlah = buatInput(R.string.hint_jumlah, InputType.TYPE_CLASS_NUMBER);
        EditText harga = buatInput(R.string.hint_total_harga_beli, InputType.TYPE_CLASS_NUMBER);
        form.addView(nama);
        form.addView(jumlah);
        form.addView(harga);

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle(R.string.dialog_catat_barang)
                .setView(form)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.aksi_simpan, null)
                .create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String namaValue = nama.getText().toString().trim();
            int jumlahValue;
            long hargaValue;
            try {
                jumlahValue = Integer.parseInt(jumlah.getText().toString().trim());
                hargaValue = Long.parseLong(harga.getText().toString().trim());
            } catch (NumberFormatException exception) {
                Toast.makeText(requireContext(), "Jumlah dan harga harus berupa angka.", Toast.LENGTH_SHORT).show();
                return;
            }
            if (namaValue.isEmpty() || jumlahValue <= 0 || hargaValue <= 0) {
                if (namaValue.isEmpty()) nama.setError("Nama barang wajib diisi.");
                if (jumlahValue <= 0) jumlah.setError("Jumlah harus lebih dari nol.");
                if (hargaValue <= 0) harga.setError("Harga harus lebih dari nol.");
                return;
            }
            DataStore.getInstance().tambahBarangMasuk(
                    new BarangMasuk(namaValue, jumlahValue, hargaValue, System.currentTimeMillis()));
            dialog.dismiss();
            perbaruiHalaman();
            Toast.makeText(requireContext(), "Barang masuk berhasil dicatat.", Toast.LENGTH_SHORT).show();
        }));
        dialog.show();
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
                nominal.setError("Masukkan nominal biaya yang valid.");
                return;
            }
            if (keteranganValue.isEmpty() || nominalValue <= 0) {
                if (keteranganValue.isEmpty()) keterangan.setError("Keterangan wajib diisi.");
                if (nominalValue <= 0) nominal.setError("Nominal harus lebih dari nol.");
                return;
            }
            DataStore.getInstance().tambahBiaya(
                    new BiayaOperasional(keteranganValue, nominalValue, System.currentTimeMillis()));
            dialog.dismiss();
            perbaruiHalaman();
            Toast.makeText(requireContext(), "Biaya operasional berhasil dicatat.", Toast.LENGTH_SHORT).show();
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

    private void tambahPesanKosong() {
        TextView label = new TextView(requireContext());
        label.setText(R.string.label_belum_ada_data);
        label.setTextColor(0xFF667085);
        label.setPadding(dp(8), dp(12), dp(8), dp(12));
        containerBarangMasuk.addView(label);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
