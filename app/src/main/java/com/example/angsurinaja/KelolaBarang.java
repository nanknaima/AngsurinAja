package com.example.angsurinaja;

import android.app.DatePickerDialog;
import android.content.Context;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.angsurinaja.data.DataStore;
import com.example.angsurinaja.model.JenisKredit;
import com.example.angsurinaja.model.Peran;
import com.example.angsurinaja.model.PilihanTenor;
import com.example.angsurinaja.model.Produk;
import com.example.angsurinaja.util.FormatUtil;
import com.example.angsurinaja.util.HakAkses;
import com.example.angsurinaja.util.PeriodeUtil;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

public class KelolaBarang {

    public interface PemilihFoto {
        void pilihFoto(Consumer<String> hasil);
    }

    private KelolaBarang() { }

    public static int ikonKategori(JenisKredit kategori) {
        if (kategori == JenisKredit.KENDARAAN) return R.drawable.ic_kendaraan;
        if (kategori == JenisKredit.SEMBAKO) return R.drawable.ic_sembako;
        return R.drawable.ic_elektronik;
    }

    public static void tampilkanFoto(ImageView target, Produk produk) {
        int ikon = ikonKategori(produk.getKategori());
        Glide.with(target)
                .load(produk.getFoto())
                .placeholder(ikon)
                .error(ikon)
                .fallback(ikon)
                .centerCrop()
                .into(target);
    }

    public static void bukaSimulasi(Fragment fragment, Produk produk) {
        fragment.requireActivity().getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, SimulasiKreditFragment.newInstance(produk.getId()))
                .addToBackStack(null)
                .commit();
    }

    public static void tampilkanDetail(Fragment fragment, Produk produk, Peran peran,
                                       PemilihFoto pemilihFoto, Runnable selesai) {
        Context context = fragment.requireContext();
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_detail_barang, null);
        tampilkanFoto(view.findViewById(R.id.ivFotoDetail), produk);
        ((TextView) view.findViewById(R.id.tvKategoriDetail)).setText(produk.getKategori().getLabelRes());
        ((TextView) view.findViewById(R.id.tvNamaDetail)).setText(produk.getNama());
        ((TextView) view.findViewById(R.id.tvDeskripsiDetail)).setText(produk.getDeskripsi());
        ((TextView) view.findViewById(R.id.tvHargaCashDetail)).setText(
                context.getString(R.string.format_harga_cash, FormatUtil.rupiah(produk.getHarga())));
        TextView tvStok = view.findViewById(R.id.tvStokDetail);
        aturLabelStok(tvStok, produk);
        ((TextView) view.findViewById(R.id.tvDpDetail)).setText(context.getString(
                R.string.format_dp_dan_bunga, FormatUtil.rupiah(produk.getUangMukaMinimal()),
                formatPersen(produk.getBungaPersenPerTahun())));
        isiTabelTenor(view.findViewById(R.id.tabelTenor), produk);

        AlertDialog dialog = new MaterialAlertDialogBuilder(context)
                .setView(view)
                .setPositiveButton(R.string.aksi_tutup, null)
                .create();

        boolean bolehSimulasi = HakAkses.boleh(peran, HakAkses.Izin.SIMULASI_KREDIT)
                && !produk.getDaftarTenor().isEmpty();
        View btnSimulasi = view.findViewById(R.id.btnSimulasikan);
        btnSimulasi.setVisibility(bolehSimulasi ? View.VISIBLE : View.GONE);
        btnSimulasi.setOnClickListener(v -> {
            dialog.dismiss();
            bukaSimulasi(fragment, produk);
        });

        boolean bolehKelola = HakAkses.boleh(peran, HakAkses.Izin.KELOLA_BARANG);
        view.findViewById(R.id.layoutAksiAdmin).setVisibility(bolehKelola ? View.VISIBLE : View.GONE);
        if (bolehKelola) {
            view.findViewById(R.id.btnEditBarang).setOnClickListener(v -> {
                dialog.dismiss();
                tampilkanFormBarang(fragment, produk, pemilihFoto, selesai);
            });
            view.findViewById(R.id.btnBarangMasukDetail).setOnClickListener(v -> {
                dialog.dismiss();
                tampilkanFormBarangMasuk(fragment, produk, selesai);
            });
            view.findViewById(R.id.btnHapusBarang).setOnClickListener(v -> {
                dialog.dismiss();
                konfirmasiHapus(fragment, produk, selesai);
            });
        }
        dialog.show();
    }

    public static void aturLabelStok(TextView label, Produk produk) {
        Context context = label.getContext();
        if (produk.isTersedia()) {
            label.setText(context.getString(R.string.format_stok_tersedia, produk.getStok()));
            label.setTextColor(ContextCompat.getColor(context, R.color.hijau_tua));
            label.setBackgroundColor(ContextCompat.getColor(context, R.color.hijau_lembut));
        } else {
            label.setText(R.string.label_stok_habis);
            label.setTextColor(ContextCompat.getColor(context, R.color.merah_tua));
            label.setBackgroundColor(ContextCompat.getColor(context, R.color.merah_lembut));
        }
    }

    private static void isiTabelTenor(TableLayout tabel, Produk produk) {
        Context context = tabel.getContext();
        tabel.removeAllViews();
        tabel.addView(buatBarisTabel(context, true,
                context.getString(R.string.kolom_tenor),
                context.getString(R.string.kolom_angsuran),
                context.getString(R.string.kolom_total_kredit)));
        if (produk.getDaftarTenor().isEmpty()) {
            TextView kosong = new TextView(context);
            kosong.setText(R.string.label_belum_ada_tenor);
            kosong.setTextColor(ContextCompat.getColor(context, R.color.teks_abu));
            tabel.addView(kosong);
            return;
        }
        for (PilihanTenor tenor : produk.getDaftarTenor()) {
            tabel.addView(buatBarisTabel(context, false,
                    context.getString(R.string.format_tenor_bulan, tenor.getTenorBulan()),
                    FormatUtil.rupiah(tenor.getAngsuranPerBulan()),
                    FormatUtil.rupiah(tenor.getTotalHargaKredit())));
        }
    }

    private static TableRow buatBarisTabel(Context context, boolean judul, String... kolom) {
        TableRow baris = new TableRow(context);
        int padding = dp(context, 6);
        for (String isi : kolom) {
            TextView sel = new TextView(context);
            sel.setText(isi);
            sel.setTextSize(judul ? 12 : 13);
            sel.setPadding(padding, padding, padding, padding);
            sel.setTextColor(ContextCompat.getColor(context, judul ? R.color.teks_abu : R.color.teks_gelap));
            if (judul) sel.setTypeface(null, android.graphics.Typeface.BOLD);
            baris.addView(sel);
        }
        if (judul) baris.setBackgroundColor(ContextCompat.getColor(context, R.color.biru_muda));
        return baris;
    }

    public static void konfirmasiHapus(Fragment fragment, Produk produk, Runnable selesai) {
        Context context = fragment.requireContext();
        int kreditAktif = DataStore.getInstance().jumlahKreditAktifProduk(produk.getId());
        if (kreditAktif > 0) {
            new MaterialAlertDialogBuilder(context)
                    .setTitle(R.string.judul_tidak_bisa_hapus)
                    .setMessage(context.getString(R.string.format_alasan_tidak_bisa_hapus,
                            produk.getNama(), kreditAktif))
                    .setPositiveButton(android.R.string.ok, null)
                    .show();
            return;
        }
        new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.judul_hapus_barang)
                .setMessage(context.getString(R.string.format_konfirmasi_hapus_barang, produk.getNama()))
                .setNegativeButton(R.string.aksi_batal, null)
                .setPositiveButton(R.string.aksi_hapus, (d, w) -> {
                    if (DataStore.getInstance().hapusProduk(produk.getId())) {
                        Toast.makeText(context, R.string.pesan_barang_dihapus, Toast.LENGTH_SHORT).show();
                        if (selesai != null) selesai.run();
                    }
                })
                .show();
    }

    public static void tampilkanFormBarangMasuk(Fragment fragment, Produk terpilih, Runnable selesai) {
        Context context = fragment.requireContext();
        List<Produk> daftarProduk = new ArrayList<>(DataStore.getInstance().semuaProduk());
        if (daftarProduk.isEmpty()) {
            Toast.makeText(context, R.string.pesan_belum_ada_barang, Toast.LENGTH_SHORT).show();
            return;
        }
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_barang_masuk, null);
        Spinner spBarang = view.findViewById(R.id.spBarangMasuk);
        TextInputLayout tilJumlah = view.findViewById(R.id.tilJumlahMasuk);
        TextInputLayout tilHarga = view.findViewById(R.id.tilHargaBeliMasuk);
        TextInputEditText etJumlah = view.findViewById(R.id.etJumlahMasuk);
        TextInputEditText etHarga = view.findViewById(R.id.etHargaBeliMasuk);
        TextView tvTanggal = view.findViewById(R.id.tvTanggalMasuk);

        List<String> namaBarang = new ArrayList<>();
        int posisiTerpilih = 0;
        for (int i = 0; i < daftarProduk.size(); i++) {
            Produk produk = daftarProduk.get(i);
            namaBarang.add(context.getString(R.string.format_nama_dan_stok, produk.getNama(), produk.getStok()));
            if (terpilih != null && produk.getId() == terpilih.getId()) posisiTerpilih = i;
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(context,
                android.R.layout.simple_spinner_item, namaBarang);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spBarang.setAdapter(adapter);
        spBarang.setSelection(posisiTerpilih);

        long[] tanggal = {System.currentTimeMillis()};
        tvTanggal.setText(FormatUtil.tanggal(tanggal[0]));
        tvTanggal.setOnClickListener(v -> {
            Calendar kalender = Calendar.getInstance();
            kalender.setTimeInMillis(tanggal[0]);
            DatePickerDialog pemilih = new DatePickerDialog(context, (picker, tahun, bulan, hari) -> {
                Calendar hasil = Calendar.getInstance();
                hasil.set(tahun, bulan, hari);
                tanggal[0] = hasil.getTimeInMillis();
                tvTanggal.setText(FormatUtil.tanggal(tanggal[0]));
            }, kalender.get(Calendar.YEAR), kalender.get(Calendar.MONTH), kalender.get(Calendar.DAY_OF_MONTH));
            pemilih.getDatePicker().setMaxDate(System.currentTimeMillis());
            pemilih.show();
        });

        AlertDialog dialog = new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.dialog_catat_barang)
                .setView(view)
                .setNegativeButton(R.string.aksi_batal, null)
                .setPositiveButton(R.string.aksi_simpan, null)
                .create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            Long jumlah = bacaAngka(etJumlah);
            Long harga = bacaAngka(etHarga);
            tilJumlah.setError(jumlah == null || jumlah <= 0 || jumlah > 100000
                    ? context.getString(R.string.error_jumlah_tidak_valid) : null);
            tilHarga.setError(harga == null || harga <= 0
                    ? context.getString(R.string.error_harga_tidak_valid) : null);
            if (tilJumlah.getError() != null || tilHarga.getError() != null) return;
            if (PeriodeUtil.awalHari(tanggal[0]) > PeriodeUtil.awalHari(System.currentTimeMillis())) {
                Toast.makeText(context, R.string.error_tanggal_masa_depan, Toast.LENGTH_SHORT).show();
                return;
            }
            Produk produk = daftarProduk.get(spBarang.getSelectedItemPosition());
            DataStore.getInstance().catatBarangMasuk(produk, jumlah.intValue(), harga, tanggal[0]);
            dialog.dismiss();
            Toast.makeText(context, context.getString(R.string.format_barang_masuk_dicatat,
                    produk.getNama(), produk.getStok()), Toast.LENGTH_SHORT).show();
            if (selesai != null) selesai.run();
        }));
        dialog.show();
    }

    public static void tampilkanFormBarang(Fragment fragment, Produk produkLama,
                                           PemilihFoto pemilihFoto, Runnable selesai) {
        Context context = fragment.requireContext();
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_form_barang, null);
        ImageView ivFoto = view.findViewById(R.id.ivFotoForm);
        TextInputLayout tilNama = view.findViewById(R.id.tilNamaBarang);
        TextInputLayout tilHarga = view.findViewById(R.id.tilHargaCash);
        TextInputLayout tilStok = view.findViewById(R.id.tilStok);
        TextInputLayout tilDp = view.findViewById(R.id.tilDpMinimal);
        TextInputLayout tilBunga = view.findViewById(R.id.tilBunga);
        TextInputEditText etNama = view.findViewById(R.id.etNamaBarang);
        TextInputEditText etDeskripsi = view.findViewById(R.id.etDeskripsiBarang);
        TextInputEditText etHarga = view.findViewById(R.id.etHargaCash);
        TextInputEditText etStok = view.findViewById(R.id.etStok);
        TextInputEditText etDp = view.findViewById(R.id.etDpMinimal);
        TextInputEditText etBunga = view.findViewById(R.id.etBunga);
        RadioGroup rgKategori = view.findViewById(R.id.rgKategori);
        TextView tvErrorKategori = view.findViewById(R.id.tvErrorKategori);
        TextView tvErrorTenor = view.findViewById(R.id.tvErrorTenor);
        LinearLayout containerPratinjau = view.findViewById(R.id.containerPratinjau);
        CheckBox[] cekTenor = {
                view.findViewById(R.id.cbTenor6), view.findViewById(R.id.cbTenor12),
                view.findViewById(R.id.cbTenor24), view.findViewById(R.id.cbTenor36)
        };

        Map<Integer, String> nilaiKoreksi = new HashMap<>();
        Map<Integer, EditText> inputAngsuran = new HashMap<>();
        String[] fotoBaru = {null};

        if (produkLama != null) {
            etNama.setText(produkLama.getNama());
            etDeskripsi.setText(produkLama.getDeskripsi());
            etHarga.setText(String.valueOf(produkLama.getHarga()));
            etStok.setText(String.valueOf(produkLama.getStok()));
            etDp.setText(String.valueOf(produkLama.getUangMukaMinimal()));
            etBunga.setText(formatPersen(produkLama.getBungaPersenPerTahun()));
            tilStok.setHint(R.string.hint_stok);
            rgKategori.check(idRadio(produkLama.getKategori()));
            for (int i = 0; i < Produk.TENOR_TERSEDIA.length; i++) {
                PilihanTenor tenor = produkLama.cariTenor(Produk.TENOR_TERSEDIA[i]);
                cekTenor[i].setChecked(tenor != null);
                if (tenor != null && tenor.isDikoreksi()) {
                    nilaiKoreksi.put(tenor.getTenorBulan(), String.valueOf(tenor.getAngsuranPerBulan()));
                }
            }
            tampilkanFoto(ivFoto, produkLama);
        } else {
            etBunga.setText("12");
            ivFoto.setImageResource(R.drawable.ic_katalog);
        }

        Runnable perbaruiPratinjau = () -> {
            containerPratinjau.removeAllViews();
            inputAngsuran.clear();
            long harga = nilaiAtauNol(bacaAngka(etHarga));
            long dp = nilaiAtauNol(bacaAngka(etDp));
            Double bunga = bacaDesimal(etBunga);
            double bungaValid = bunga == null ? 0 : bunga;
            boolean adaTenor = false;
            for (int i = 0; i < Produk.TENOR_TERSEDIA.length; i++) {
                if (!cekTenor[i].isChecked()) {
                    nilaiKoreksi.remove(Produk.TENOR_TERSEDIA[i]);
                    continue;
                }
                adaTenor = true;
                int bulan = Produk.TENOR_TERSEDIA[i];
                PilihanTenor otomatis = PilihanTenor.hitungOtomatis(harga, dp, bungaValid, bulan);
                containerPratinjau.addView(buatBarisPratinjau(context, bulan, otomatis, dp,
                        nilaiKoreksi, inputAngsuran));
            }
            if (!adaTenor) {
                TextView kosong = new TextView(context);
                kosong.setText(R.string.label_pilih_tenor_dulu);
                kosong.setTextColor(ContextCompat.getColor(context, R.color.teks_abu));
                containerPratinjau.addView(kosong);
            }
        };

        TextWatcher pemantau = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) { }

            @Override
            public void afterTextChanged(Editable s) {
                perbaruiPratinjau.run();
            }
        };
        etHarga.addTextChangedListener(pemantau);
        etDp.addTextChangedListener(pemantau);
        etBunga.addTextChangedListener(pemantau);
        for (CheckBox cek : cekTenor) {
            cek.setOnCheckedChangeListener((b, dicentang) -> {
                tvErrorTenor.setVisibility(View.GONE);
                perbaruiPratinjau.run();
            });
        }
        rgKategori.setOnCheckedChangeListener((g, id) -> tvErrorKategori.setVisibility(View.GONE));
        view.findViewById(R.id.btnHitungUlang).setOnClickListener(v -> {
            nilaiKoreksi.clear();
            perbaruiPratinjau.run();
        });
        perbaruiPratinjau.run();

        View btnPilihFoto = view.findViewById(R.id.btnPilihFotoBarang);
        if (pemilihFoto == null) {
            btnPilihFoto.setVisibility(View.GONE);
        } else {
            btnPilihFoto.setOnClickListener(v -> pemilihFoto.pilihFoto(path -> {
                if (path == null) {
                    Toast.makeText(context, R.string.pesan_foto_gagal, Toast.LENGTH_SHORT).show();
                    return;
                }
                fotoBaru[0] = path;
                Glide.with(ivFoto).load(path).centerCrop().into(ivFoto);
            }));
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(context)
                .setTitle(produkLama == null ? R.string.dialog_tambah_barang : R.string.dialog_edit_barang)
                .setView(view)
                .setNegativeButton(R.string.aksi_batal, null)
                .setPositiveButton(R.string.aksi_simpan, null)
                .create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String nama = teks(etNama);
            Long harga = bacaAngka(etHarga);
            Long stok = bacaAngka(etStok);
            Long dp = bacaAngka(etDp);
            Double bunga = bacaDesimal(etBunga);
            JenisKredit kategori = kategoriDariRadio(rgKategori.getCheckedRadioButtonId());

            boolean valid = true;
            if (nama.isEmpty()) {
                tilNama.setError(context.getString(R.string.error_nama_barang_kosong));
                valid = false;
            } else if (namaSudahDipakai(nama, produkLama)) {
                tilNama.setError(context.getString(R.string.error_nama_barang_dipakai));
                valid = false;
            } else {
                tilNama.setError(null);
            }
            if (kategori == null) {
                tvErrorKategori.setVisibility(View.VISIBLE);
                valid = false;
            }
            if (harga == null || harga <= 0) {
                tilHarga.setError(context.getString(R.string.error_harga_tidak_valid));
                valid = false;
            } else {
                tilHarga.setError(null);
            }
            if (stok == null || stok < 0 || stok > 100000) {
                tilStok.setError(context.getString(R.string.error_stok_tidak_valid));
                valid = false;
            } else {
                tilStok.setError(null);
            }
            if (dp == null || dp < 0 || (harga != null && dp >= harga)) {
                tilDp.setError(context.getString(R.string.error_dp_tidak_valid));
                valid = false;
            } else {
                tilDp.setError(null);
            }
            if (bunga == null || bunga < 0 || bunga > 100) {
                tilBunga.setError(context.getString(R.string.error_bunga_tidak_valid));
                valid = false;
            } else {
                tilBunga.setError(null);
            }
            if (inputAngsuran.isEmpty()) {
                tvErrorTenor.setVisibility(View.VISIBLE);
                valid = false;
            }
            if (!valid) return;

            List<PilihanTenor> daftarTenor = new ArrayList<>();
            for (int bulan : Produk.TENOR_TERSEDIA) {
                EditText input = inputAngsuran.get(bulan);
                if (input == null) continue;
                Long angsuran = bacaAngka(input);
                if (angsuran == null || angsuran <= 0) {
                    input.setError(context.getString(R.string.error_angsuran_tidak_valid));
                    return;
                }
                PilihanTenor otomatis = PilihanTenor.hitungOtomatis(harga, dp, bunga, bulan);
                boolean dikoreksi = angsuran != otomatis.getAngsuranPerBulan();
                daftarTenor.add(dikoreksi ? new PilihanTenor(bulan, angsuran, dp, true) : otomatis);
            }

            DataStore store = DataStore.getInstance();
            Produk produk = produkLama;
            if (produk == null) {
                produk = new Produk(nama, teks(etDeskripsi), kategori, harga, stok.intValue(),
                        fotoBaru[0], dp, bunga);
                store.tambahProduk(produk);
            } else {
                produk.setNama(nama);
                produk.setDeskripsi(teks(etDeskripsi));
                produk.setKategori(kategori);
                produk.setHarga(harga);
                produk.setStok(stok.intValue());
                produk.setUangMukaMinimal(dp);
                produk.setBungaPersenPerTahun(bunga);
                if (fotoBaru[0] != null) produk.setFoto(fotoBaru[0]);
            }
            produk.setDaftarTenor(daftarTenor);
            dialog.dismiss();
            Toast.makeText(context, produkLama == null ? R.string.pesan_barang_ditambah
                    : R.string.pesan_barang_diubah, Toast.LENGTH_SHORT).show();
            if (selesai != null) selesai.run();
        }));
        dialog.show();
    }

    private static View buatBarisPratinjau(Context context, int bulan, PilihanTenor otomatis, long dp,
                                           Map<Integer, String> nilaiKoreksi,
                                           Map<Integer, EditText> inputAngsuran) {
        LinearLayout baris = new LinearLayout(context);
        baris.setOrientation(LinearLayout.HORIZONTAL);
        baris.setGravity(Gravity.CENTER_VERTICAL);
        baris.setPadding(0, dp(context, 4), 0, dp(context, 4));

        TextView tvTenor = new TextView(context);
        tvTenor.setText(context.getString(R.string.format_tenor_bulan, bulan));
        tvTenor.setTextColor(ContextCompat.getColor(context, R.color.teks_gelap));
        tvTenor.setTypeface(null, android.graphics.Typeface.BOLD);
        baris.addView(tvTenor, new LinearLayout.LayoutParams(dp(context, 64),
                LinearLayout.LayoutParams.WRAP_CONTENT));

        EditText etAngsuran = new EditText(context);
        etAngsuran.setInputType(InputType.TYPE_CLASS_NUMBER);
        etAngsuran.setTextSize(14);
        etAngsuran.setHint(R.string.hint_angsuran_per_bulan);
        String koreksi = nilaiKoreksi.get(bulan);
        etAngsuran.setText(koreksi != null ? koreksi : String.valueOf(otomatis.getAngsuranPerBulan()));
        baris.addView(etAngsuran, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        TextView tvTotal = new TextView(context);
        tvTotal.setTextSize(12);
        tvTotal.setGravity(Gravity.END);
        LinearLayout.LayoutParams paramTotal = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1);
        paramTotal.leftMargin = dp(context, 8);
        baris.addView(tvTotal, paramTotal);

        Runnable perbaruiTotal = () -> {
            long angsuran = nilaiAtauNol(bacaAngka(etAngsuran));
            boolean dikoreksi = angsuran != otomatis.getAngsuranPerBulan();
            String total = context.getString(R.string.format_total_kredit,
                    FormatUtil.rupiah(dp + angsuran * bulan));
            tvTotal.setText(dikoreksi ? total + "\n" + context.getString(R.string.label_dikoreksi) : total);
            tvTotal.setTextColor(ContextCompat.getColor(context,
                    dikoreksi ? R.color.cokelat_peringatan : R.color.teks_abu));
        };
        perbaruiTotal.run();
        etAngsuran.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) { }

            @Override
            public void afterTextChanged(Editable s) {
                if (nilaiAtauNol(bacaAngka(etAngsuran)) == otomatis.getAngsuranPerBulan()) {
                    nilaiKoreksi.remove(bulan);
                } else {
                    nilaiKoreksi.put(bulan, s.toString());
                }
                perbaruiTotal.run();
            }
        });
        inputAngsuran.put(bulan, etAngsuran);
        return baris;
    }

    private static boolean namaSudahDipakai(String nama, Produk produkLama) {
        for (Produk produk : DataStore.getInstance().semuaProduk()) {
            if (produk.getNama().equalsIgnoreCase(nama)
                    && (produkLama == null || produk.getId() != produkLama.getId())) {
                return true;
            }
        }
        return false;
    }

    private static int idRadio(JenisKredit kategori) {
        if (kategori == JenisKredit.KENDARAAN) return R.id.rbKendaraan;
        if (kategori == JenisKredit.SEMBAKO) return R.id.rbSembako;
        return R.id.rbElektronik;
    }

    private static JenisKredit kategoriDariRadio(int id) {
        if (id == R.id.rbKendaraan) return JenisKredit.KENDARAAN;
        if (id == R.id.rbElektronik) return JenisKredit.ELEKTRONIK;
        if (id == R.id.rbSembako) return JenisKredit.SEMBAKO;
        return null;
    }

    public static String formatPersen(double nilai) {
        if (nilai == Math.rint(nilai)) return String.valueOf((long) nilai);
        return String.format(Locale.ROOT, "%.2f", nilai);
    }

    private static String teks(EditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }

    private static Long bacaAngka(EditText input) {
        String isi = teks(input).replace(".", "").replace(",", "");
        if (isi.isEmpty()) return null;
        try {
            return Long.parseLong(isi);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static Double bacaDesimal(EditText input) {
        String isi = teks(input).replace(",", ".");
        if (isi.isEmpty()) return null;
        try {
            return Double.parseDouble(isi);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static long nilaiAtauNol(Long nilai) {
        return nilai == null ? 0 : nilai;
    }

    private static int dp(Context context, int nilai) {
        return (int) (nilai * context.getResources().getDisplayMetrics().density + 0.5f);
    }
}
