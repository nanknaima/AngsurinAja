package com.example.angsurinaja;

import android.graphics.Typeface;
import android.os.Bundle;
import android.util.Patterns;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.angsurinaja.data.DataStore;
import com.example.angsurinaja.model.Absensi;
import com.example.angsurinaja.model.AkunPengguna;
import com.example.angsurinaja.model.Karyawan;
import com.example.angsurinaja.model.Peran;
import com.example.angsurinaja.util.FormatUtil;
import com.example.angsurinaja.util.FotoUtil;
import com.example.angsurinaja.util.HakAkses;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ProfilFragment extends Fragment {
    private static final int BATAS_BIO = 150;

    private AkunPengguna akun;
    private Peran peran = Peran.PELANGGAN;
    private ImageView ivFotoProfil;
    private ImageView ivFotoProfilIkon;
    private TextInputLayout tilNamaLengkap;
    private TextInputLayout tilNoHp;
    private TextInputLayout tilEmail;
    private TextInputLayout tilBio;
    private TextInputEditText etNamaLengkap;
    private TextInputEditText etNoHp;
    private TextInputEditText etAlamat;
    private TextInputEditText etEmail;
    private TextInputEditText etBio;
    private TextView tvJudulKhusus;
    private LinearLayout containerKhusus;

    private final ActivityResultLauncher<String> pemilihGambar = registerForActivityResult(
            new ActivityResultContracts.GetContent(), this::simpanFoto);

    public ProfilFragment() {
        super(R.layout.fragment_profil);
    }

    public static ProfilFragment newInstance(Peran peran, String username) {
        ProfilFragment fragment = new ProfilFragment();
        fragment.setArguments(ArgumenPengguna.buat(peran, username));
        return fragment;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        peran = ArgumenPengguna.peran(getArguments());
        akun = DataStore.getInstance().cariAkun(ArgumenPengguna.username(getArguments()));

        ivFotoProfil = view.findViewById(R.id.ivFotoProfil);
        ivFotoProfilIkon = view.findViewById(R.id.ivFotoProfilIkon);
        tilNamaLengkap = view.findViewById(R.id.tilNamaLengkap);
        tilNoHp = view.findViewById(R.id.tilNoHp);
        tilEmail = view.findViewById(R.id.tilEmail);
        tilBio = view.findViewById(R.id.tilBio);
        etNamaLengkap = view.findViewById(R.id.etNamaLengkap);
        etNoHp = view.findViewById(R.id.etNoHp);
        etAlamat = view.findViewById(R.id.etAlamat);
        etEmail = view.findViewById(R.id.etEmail);
        etBio = view.findViewById(R.id.etBio);
        tvJudulKhusus = view.findViewById(R.id.tvJudulKhusus);
        containerKhusus = view.findViewById(R.id.containerKhusus);

        view.findViewById(R.id.btnKembaliProfil).setOnClickListener(v ->
                requireActivity().getOnBackPressedDispatcher().onBackPressed());
        if (akun == null) return;

        ((TextView) view.findViewById(R.id.tvUsernameProfil))
                .setText(getString(R.string.format_username, akun.getUsername()));
        ((TextView) view.findViewById(R.id.tvPeranProfil)).setText(DashboardActivity.labelStatus(peran));
        view.findViewById(R.id.btnGantiFoto).setOnClickListener(v -> pemilihGambar.launch("image/*"));
        view.findViewById(R.id.btnSimpanProfil).setOnClickListener(v -> simpanProfil());

        if (savedInstanceState == null) {
            etNamaLengkap.setText(akun.getNamaLengkap());
            etNoHp.setText(akun.getNoHp());
            etAlamat.setText(akun.getAlamat());
            etEmail.setText(akun.getEmail());
            etBio.setText(akun.getBio());
        }
        tampilkanFotoProfil();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (akun != null) tampilkanBagianKhusus();
    }

    private void tampilkanFotoProfil() {
        boolean adaFoto = akun.getFoto() != null;
        ivFotoProfil.setVisibility(adaFoto ? View.VISIBLE : View.GONE);
        ivFotoProfilIkon.setVisibility(adaFoto ? View.GONE : View.VISIBLE);
        if (adaFoto) {
            Glide.with(this).load(akun.getFoto()).centerCrop().into(ivFotoProfil);
        }
    }

    private void simpanFoto(android.net.Uri uri) {
        if (uri == null || akun == null) return;
        String path = FotoUtil.salinKeInternal(requireContext(), uri, "profil_" + akun.getUsername());
        if (path == null) {
            Toast.makeText(requireContext(), R.string.pesan_foto_gagal, Toast.LENGTH_SHORT).show();
            return;
        }
        akun.setFoto(path);
        tampilkanFotoProfil();
        perbaruiHeaderDashboard();
        Toast.makeText(requireContext(), R.string.pesan_foto_diperbarui, Toast.LENGTH_SHORT).show();
    }

    private void simpanProfil() {
        String nama = teks(etNamaLengkap);
        String noHp = teks(etNoHp);
        String alamat = teks(etAlamat);
        String email = teks(etEmail);
        String bio = teks(etBio);

        boolean valid = true;
        if (nama.isEmpty()) {
            tilNamaLengkap.setError(getString(R.string.error_nama_kosong));
            valid = false;
        } else {
            tilNamaLengkap.setError(null);
        }
        if (!noHp.isEmpty() && !noHp.matches("\\+?[0-9]{8,14}")) {
            tilNoHp.setError(getString(R.string.error_no_hp_tidak_valid));
            valid = false;
        } else {
            tilNoHp.setError(null);
        }
        if (!email.isEmpty() && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError(getString(R.string.error_email_tidak_valid));
            valid = false;
        } else {
            tilEmail.setError(null);
        }
        if (bio.length() > BATAS_BIO) {
            tilBio.setError(getString(R.string.error_bio_terlalu_panjang));
            valid = false;
        } else {
            tilBio.setError(null);
        }
        if (!valid) return;

        DataStore.getInstance().simpanProfil(akun, nama, noHp, alamat, email, bio);
        perbaruiHeaderDashboard();
        tampilkanBagianKhusus();
        Toast.makeText(requireContext(), R.string.pesan_profil_disimpan, Toast.LENGTH_SHORT).show();
    }

    private void perbaruiHeaderDashboard() {
        if (requireActivity() instanceof DashboardActivity) {
            ((DashboardActivity) requireActivity()).perbaruiHeader();
        }
    }

    private void tampilkanBagianKhusus() {
        containerKhusus.removeAllViews();
        if (HakAkses.boleh(peran, HakAkses.Izin.LIHAT_GAJI_SENDIRI)) {
            tvJudulKhusus.setText(R.string.judul_gaji_saya);
            tvJudulKhusus.setVisibility(View.VISIBLE);
            tampilkanBagianKaryawan(DataStore.getInstance().cariKaryawan(akun.getIdTerkait()));
        } else if (HakAkses.boleh(peran, HakAkses.Izin.LIHAT_KREDIT_SAYA)) {
            tvJudulKhusus.setText(R.string.judul_kredit_saya);
            tvJudulKhusus.setVisibility(View.VISIBLE);
            TampilanKredit.isiRingkasanPelanggan(containerKhusus, akun.getIdTerkait(), true);
        } else {
            tvJudulKhusus.setVisibility(View.GONE);
        }
    }

    private void tampilkanBagianKaryawan(Karyawan karyawan) {
        if (karyawan == null) return;
        DataStore store = DataStore.getInstance();
        long sekarang = System.currentTimeMillis();

        MaterialCardView kartu = new MaterialCardView(requireContext());
        kartu.setRadius(dp(18));
        kartu.setCardElevation(dp(1));
        kartu.setCardBackgroundColor(ContextCompat.getColor(requireContext(), R.color.teks_putih));
        LinearLayout isi = new LinearLayout(requireContext());
        isi.setOrientation(LinearLayout.VERTICAL);
        isi.setPadding(dp(16), dp(14), dp(16), dp(14));
        kartu.addView(isi);

        tambahBaris(isi, getString(R.string.label_jabatan), karyawan.getJabatan(), false);
        tambahBaris(isi, getString(R.string.label_gaji_pokok), FormatUtil.rupiah(karyawan.getGajiPokok()), false);
        tambahBaris(isi, getString(R.string.label_persen_bonus),
                getString(R.string.format_persen, KelolaBarang.formatPersen(karyawan.getPersenBonus())), false);
        tambahBaris(isi, getString(R.string.label_ditagih_bulan_ini),
                FormatUtil.rupiah(store.totalDitagihOleh(karyawan.getId(), sekarang)), false);
        tambahBaris(isi, getString(R.string.label_estimasi_bonus),
                FormatUtil.rupiah(store.hitungBonus(karyawan, sekarang)), false);
        tambahBaris(isi, getString(R.string.label_potongan_alpa),
                FormatUtil.rupiah(store.hitungPotongan(karyawan, sekarang)), false);
        tambahBaris(isi, getString(R.string.label_estimasi_total_gaji),
                FormatUtil.rupiah(store.hitungGajiBersih(karyawan, sekarang)), true);
        tambahBaris(isi, getString(R.string.label_absensi_bulan_ini), getString(R.string.format_ringkasan_absensi,
                karyawan.hitungJumlah(Absensi.Status.HADIR, sekarang),
                karyawan.hitungJumlah(Absensi.Status.IZIN, sekarang),
                karyawan.hitungJumlah(Absensi.Status.ALPA, sekarang)), false);

        TextView catatan = new TextView(requireContext());
        catatan.setText(R.string.info_data_gaji_baca_saja);
        catatan.setTextSize(11);
        catatan.setTextColor(ContextCompat.getColor(requireContext(), R.color.teks_abu));
        catatan.setPadding(0, dp(8), 0, 0);
        isi.addView(catatan);
        containerKhusus.addView(kartu);
    }

    private void tambahBaris(LinearLayout parent, String label, String nilai, boolean tebal) {
        LinearLayout baris = new LinearLayout(requireContext());
        baris.setOrientation(LinearLayout.HORIZONTAL);
        baris.setPadding(0, dp(5), 0, dp(5));

        TextView tvLabel = new TextView(requireContext());
        tvLabel.setText(label);
        tvLabel.setTextSize(13);
        tvLabel.setTextColor(ContextCompat.getColor(requireContext(), R.color.teks_abu));
        baris.addView(tvLabel, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        TextView tvNilai = new TextView(requireContext());
        tvNilai.setText(nilai);
        tvNilai.setTextSize(tebal ? 15 : 13);
        tvNilai.setGravity(Gravity.END);
        tvNilai.setTextColor(ContextCompat.getColor(requireContext(), tebal ? R.color.biru : R.color.teks_gelap));
        tvNilai.setTypeface(null, Typeface.BOLD);
        baris.addView(tvNilai, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        parent.addView(baris);
    }

    private String teks(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }

    private int dp(int nilai) {
        return (int) (nilai * getResources().getDisplayMetrics().density + 0.5f);
    }
}
