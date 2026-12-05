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
import com.example.angsurinaja.model.Absensi;
import com.example.angsurinaja.model.Karyawan;
import com.example.angsurinaja.util.FormatUtil;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.Calendar;

public class KaryawanFragment extends Fragment {
    private LinearLayout containerKaryawan;
    private TextView tvJumlahKaryawan;
    private TextView tvTotalGaji;

    public KaryawanFragment() {
        super(R.layout.fragment_karyawan);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        containerKaryawan = view.findViewById(R.id.containerKaryawan);
        tvJumlahKaryawan = view.findViewById(R.id.tvJumlahKaryawan);
        tvTotalGaji = view.findViewById(R.id.tvTotalGaji);
        view.findViewById(R.id.btnTambahKaryawan).setOnClickListener(v -> tampilkanFormKaryawan());
        tampilkanKaryawan();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (containerKaryawan != null) {
            tampilkanKaryawan();
        }
    }

    private void tampilkanKaryawan() {
        DataStore store = DataStore.getInstance();
        long sekarang = System.currentTimeMillis();
        tvJumlahKaryawan.setText(getString(R.string.format_jumlah_orang, store.semuaKaryawan().size()));
        tvTotalGaji.setText(getString(R.string.label_gaji_bulan_ini) + "\n"
                + FormatUtil.rupiah(store.totalGajiBulan(sekarang)));
        containerKaryawan.removeAllViews();

        if (store.semuaKaryawan().isEmpty()) {
            tambahPesanKosong(containerKaryawan);
            return;
        }

        for (Karyawan karyawan : store.semuaKaryawan()) {
            MaterialCardView card = buatKartu();
            LinearLayout content = buatKolom();
            card.addView(content);
            tambahTeks(content, karyawan.getNama(), 17, true, "#182230");
            tambahTeks(content, karyawan.getJabatan() + "  ·  " + FormatUtil.rupiah(karyawan.getGajiPokok()),
                    13, false, "#667085");
            tambahTeks(content, "Gaji bersih bulan ini: "
                            + FormatUtil.rupiah(store.hitungGajiBersih(karyawan, sekarang)),
                    13, true, "#174EA6");

            MaterialButton btnHadir = new MaterialButton(requireContext());
            btnHadir.setText(R.string.aksi_tandai_hadir);
            btnHadir.setTextSize(12);
            btnHadir.setOnClickListener(v -> {
                if (sudahHadirHariIni(karyawan)) {
                    Toast.makeText(requireContext(), "Absensi hari ini sudah dicatat.", Toast.LENGTH_SHORT).show();
                    return;
                }
                karyawan.tambahAbsensi(new Absensi(System.currentTimeMillis(), Absensi.Status.HADIR));
                Toast.makeText(requireContext(), "Absensi " + karyawan.getNama() + " dicatat.", Toast.LENGTH_SHORT).show();
                tampilkanKaryawan();
            });
            content.addView(btnHadir);
            containerKaryawan.addView(card);
        }
    }

    private boolean sudahHadirHariIni(Karyawan karyawan) {
        Calendar awalHari = Calendar.getInstance();
        awalHari.set(Calendar.HOUR_OF_DAY, 0);
        awalHari.set(Calendar.MINUTE, 0);
        awalHari.set(Calendar.SECOND, 0);
        awalHari.set(Calendar.MILLISECOND, 0);
        long mulai = awalHari.getTimeInMillis();
        long akhir = mulai + 24L * 60L * 60L * 1000L;
        for (Absensi absensi : karyawan.getDaftarAbsensi()) {
            if (absensi.getTanggal() >= mulai && absensi.getTanggal() < akhir
                    && absensi.getStatus() == Absensi.Status.HADIR) {
                return true;
            }
        }
        return false;
    }

    private void tampilkanFormKaryawan() {
        LinearLayout form = buatKolom();
        form.setPadding(dp(20), dp(8), dp(20), 0);
        EditText nama = buatInput(R.string.hint_nama, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        EditText jabatan = buatInput(R.string.hint_jabatan, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        EditText gaji = buatInput(R.string.hint_gaji_pokok, InputType.TYPE_CLASS_NUMBER);
        form.addView(nama);
        form.addView(jabatan);
        form.addView(gaji);

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle(R.string.dialog_tambah_karyawan)
                .setView(form)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.aksi_tambah, null)
                .create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String namaValue = nama.getText().toString().trim();
            String jabatanValue = jabatan.getText().toString().trim();
            long gajiValue;
            try {
                gajiValue = Long.parseLong(gaji.getText().toString().trim());
            } catch (NumberFormatException exception) {
                gaji.setError("Masukkan nominal gaji yang valid.");
                return;
            }
            if (namaValue.isEmpty() || jabatanValue.isEmpty() || gajiValue <= 0) {
                if (namaValue.isEmpty()) nama.setError("Nama wajib diisi.");
                if (jabatanValue.isEmpty()) jabatan.setError("Jabatan wajib diisi.");
                if (gajiValue <= 0) gaji.setError("Gaji harus lebih dari nol.");
                return;
            }
            DataStore.getInstance().tambahKaryawan(
                    new Karyawan(namaValue, jabatanValue, gajiValue, 0, 0));
            dialog.dismiss();
            tampilkanKaryawan();
            Toast.makeText(requireContext(), "Karyawan berhasil ditambahkan.", Toast.LENGTH_SHORT).show();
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
        label.setPadding(0, 0, 0, dp(5));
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
