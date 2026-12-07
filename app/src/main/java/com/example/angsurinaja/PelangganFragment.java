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
import com.example.angsurinaja.model.Pelanggan;
import com.example.angsurinaja.util.FormatUtil;
import com.example.angsurinaja.util.PerhitunganKredit.StatusTagihan;
import com.google.android.material.card.MaterialCardView;

public class PelangganFragment extends Fragment {
    private static final String ARG_STATUS = "status";

    private LinearLayout containerPelanggan;
    private TextView tvJumlahPelanggan;
    private TextView tvPiutangPelanggan;

    public PelangganFragment() {
        super(R.layout.fragment_pelanggan);
    }

    public static PelangganFragment newInstance(String status) {
        Bundle arguments = new Bundle();
        arguments.putString(ARG_STATUS, status);
        PelangganFragment fragment = new PelangganFragment();
        fragment.setArguments(arguments);
        return fragment;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        containerPelanggan = view.findViewById(R.id.containerPelanggan);
        tvJumlahPelanggan = view.findViewById(R.id.tvJumlahPelangganPage);
        tvPiutangPelanggan = view.findViewById(R.id.tvPiutangPelanggan);

        Bundle arguments = getArguments();
        boolean admin = arguments != null
                && DashboardActivity.STATUS_ADMIN.equals(arguments.getString(ARG_STATUS));
        View btnTambahPelanggan = view.findViewById(R.id.btnTambahPelanggan);
        if (admin) {
            btnTambahPelanggan.setOnClickListener(v -> tampilkanFormPelanggan());
        } else {
            btnTambahPelanggan.setVisibility(View.GONE);
        }
        tampilkanPelanggan();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (containerPelanggan != null) {
            tampilkanPelanggan();
        }
    }

    private void tampilkanPelanggan() {
        DataStore store = DataStore.getInstance();
        tvJumlahPelanggan.setText(getString(
                R.string.format_jumlah_pelanggan, store.semuaPelanggan().size()));
        tvPiutangPelanggan.setText(FormatUtil.rupiah(store.totalPiutang()));
        containerPelanggan.removeAllViews();

        if (store.semuaPelanggan().isEmpty()) {
            tambahPesanKosong();
            return;
        }

        long sekarang = System.currentTimeMillis();
        for (Pelanggan pelanggan : store.semuaPelanggan()) {
            MaterialCardView card = buatKartu();
            LinearLayout row = new LinearLayout(requireContext());
            row.setGravity(android.view.Gravity.CENTER_VERTICAL);
            row.setPadding(dp(16), dp(14), dp(16), dp(14));

            TextView inisial = new TextView(requireContext());
            String nama = pelanggan.getNama() == null ? "" : pelanggan.getNama().trim();
            inisial.setText(nama.isEmpty() ? "?" : nama.substring(0, 1).toUpperCase());
            inisial.setGravity(android.view.Gravity.CENTER);
            inisial.setTextColor(0xFF174EA6);
            inisial.setTextSize(17);
            inisial.setTypeface(null, android.graphics.Typeface.BOLD);
            inisial.setBackgroundColor(0xFFEAF2FF);
            LinearLayout.LayoutParams avatarParams = new LinearLayout.LayoutParams(dp(44), dp(44));
            avatarParams.rightMargin = dp(12);
            row.addView(inisial, avatarParams);

            LinearLayout detail = new LinearLayout(requireContext());
            detail.setOrientation(LinearLayout.VERTICAL);
            detail.setLayoutParams(new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1));
            tambahTeks(detail, pelanggan.getNama(), 16, true, "#182230");
            tambahTeks(detail, pelanggan.getNoHp(), 13, false, "#667085");
            long sisaPiutang = store.sisaPiutangPelanggan(pelanggan.getId());
            tambahTeks(detail, "Sisa piutang: " + FormatUtil.rupiah(sisaPiutang),
                    12, true, "#174EA6");
            row.addView(detail);

            TextView status = new TextView(requireContext());
            status.setText(statusLabel(store.statusPelanggan(pelanggan.getId(), sekarang)));
            status.setTextSize(11);
            status.setTextColor(statusColor(store.statusPelanggan(pelanggan.getId(), sekarang)));
            status.setPadding(dp(8), dp(5), dp(8), dp(5));
            status.setBackgroundColor(statusBackground(store.statusPelanggan(pelanggan.getId(), sekarang)));
            row.addView(status);
            card.addView(row);
            card.setOnClickListener(v -> tampilkanDetail(pelanggan));
            containerPelanggan.addView(card);
        }
    }

    private void tampilkanFormPelanggan() {
        LinearLayout form = buatKolom();
        form.setPadding(dp(20), dp(8), dp(20), 0);
        EditText nama = buatInput(R.string.hint_nama, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        EditText telepon = buatInput(R.string.hint_nomor_telepon, InputType.TYPE_CLASS_PHONE);
        EditText alamat = buatInput(R.string.hint_alamat, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        form.addView(nama);
        form.addView(telepon);
        form.addView(alamat);

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle(R.string.dialog_tambah_pelanggan)
                .setView(form)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.aksi_simpan, null)
                .create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String namaValue = nama.getText().toString().trim();
            String teleponValue = telepon.getText().toString().trim();
            String alamatValue = alamat.getText().toString().trim();
            if (namaValue.isEmpty() || teleponValue.isEmpty() || alamatValue.isEmpty()) {
                if (namaValue.isEmpty()) nama.setError("Nama wajib diisi.");
                if (teleponValue.isEmpty()) telepon.setError("Nomor telepon wajib diisi.");
                if (alamatValue.isEmpty()) alamat.setError("Alamat wajib diisi.");
                return;
            }
            DataStore.getInstance().tambahPelanggan(
                    new Pelanggan(namaValue, teleponValue, alamatValue));
            dialog.dismiss();
            tampilkanPelanggan();
            Toast.makeText(requireContext(), "Pelanggan berhasil ditambahkan.", Toast.LENGTH_SHORT).show();
        }));
        dialog.show();
    }

    private void tampilkanDetail(Pelanggan pelanggan) {
        DataStore store = DataStore.getInstance();
        long sekarang = System.currentTimeMillis();
        String detail = pelanggan.getNoHp() + "\n"
                + pelanggan.getAlamat() + "\n\n"
                + "Status tagihan: " + statusLabel(store.statusPelanggan(pelanggan.getId(), sekarang)) + "\n"
                + "Sisa piutang: " + FormatUtil.rupiah(store.sisaPiutangPelanggan(pelanggan.getId()));
        new AlertDialog.Builder(requireContext())
                .setTitle(pelanggan.getNama())
                .setMessage(detail)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    private String statusLabel(StatusTagihan status) {
        switch (status) {
            case LANCAR: return "Lancar";
            case BELUM_BAYAR: return "Belum bayar";
            case MACET: return "Macet";
            default: return "Lunas";
        }
    }

    private int statusColor(StatusTagihan status) {
        if (status == StatusTagihan.MACET) return 0xFFB42318;
        if (status == StatusTagihan.BELUM_BAYAR) return 0xFFB54708;
        if (status == StatusTagihan.LANCAR) return 0xFF067647;
        return 0xFF475467;
    }

    private int statusBackground(StatusTagihan status) {
        if (status == StatusTagihan.MACET) return 0xFFFEE4E2;
        if (status == StatusTagihan.BELUM_BAYAR) return 0xFFFEF0C7;
        if (status == StatusTagihan.LANCAR) return 0xFFD1FADF;
        return 0xFFF2F4F7;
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
        containerPelanggan.addView(label);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
