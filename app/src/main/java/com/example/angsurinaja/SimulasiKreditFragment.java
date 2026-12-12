package com.example.angsurinaja;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.angsurinaja.data.DataStore;
import com.example.angsurinaja.model.PilihanTenor;
import com.example.angsurinaja.model.Produk;
import com.example.angsurinaja.model.SimulasiKredit;
import com.example.angsurinaja.util.FormatUtil;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;

public class SimulasiKreditFragment extends Fragment {
    public static final String ARG_PRODUK_ID = "produk_id";

    private Produk produk;
    private TextInputLayout tilUangMuka;
    private TextInputEditText etUangMuka;
    private Spinner spinnerTenor;
    private TextView tvAngsuranBulanan;
    private TextView tvRincianSimulasi;

    public SimulasiKreditFragment() {
        super(R.layout.fragment_simulasi_kredit);
    }

    public static SimulasiKreditFragment newInstance(int produkId) {
        Bundle arguments = new Bundle();
        arguments.putInt(ARG_PRODUK_ID, produkId);
        SimulasiKreditFragment fragment = new SimulasiKreditFragment();
        fragment.setArguments(arguments);
        return fragment;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Bundle arguments = getArguments();
        produk = arguments == null ? null
                : DataStore.getInstance().cariProduk(arguments.getInt(ARG_PRODUK_ID));
        TextView tvProdukTerpilih = view.findViewById(R.id.tvProdukTerpilih);
        tilUangMuka = view.findViewById(R.id.tilUangMuka);
        etUangMuka = view.findViewById(R.id.etUangMuka);
        spinnerTenor = view.findViewById(R.id.spinnerTenor);
        tvAngsuranBulanan = view.findViewById(R.id.tvAngsuranBulanan);
        tvRincianSimulasi = view.findViewById(R.id.tvRincianSimulasi);

        if (produk == null || produk.getDaftarTenor().isEmpty()) {
            tvProdukTerpilih.setText(R.string.pesan_produk_tidak_ditemukan);
            return;
        }

        tvProdukTerpilih.setText(getString(R.string.format_produk_terpilih,
                produk.getNama(), FormatUtil.rupiah(produk.getHarga())));
        tilUangMuka.setHelperText(getString(R.string.format_dp_minimal,
                FormatUtil.rupiah(produk.getUangMukaMinimal())));
        if (savedInstanceState == null) {
            etUangMuka.setText(String.valueOf(produk.getUangMukaMinimal()));
        }

        List<String> labelTenor = new ArrayList<>();
        for (PilihanTenor tenor : produk.getDaftarTenor()) {
            labelTenor.add(getString(R.string.format_tenor_bulan, tenor.getTenorBulan()));
        }
        ArrayAdapter<String> adapterTenor = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, labelTenor);
        adapterTenor.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTenor.setAdapter(adapterTenor);
        spinnerTenor.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                hitung();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });
        etUangMuka.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) { }

            @Override
            public void afterTextChanged(Editable s) {
                hitung();
            }
        });
        hitung();
    }

    private void hitung() {
        if (produk == null || spinnerTenor.getSelectedItemPosition() < 0) return;
        PilihanTenor pilihan = produk.getDaftarTenor().get(spinnerTenor.getSelectedItemPosition());
        long uangMuka;
        try {
            String isi = etUangMuka.getText() == null ? "" : etUangMuka.getText().toString().trim();
            uangMuka = isi.isEmpty() ? -1 : Long.parseLong(isi);
        } catch (NumberFormatException e) {
            uangMuka = -1;
        }
        if (uangMuka < produk.getUangMukaMinimal() || uangMuka >= produk.getHarga()) {
            tilUangMuka.setError(getString(R.string.format_error_dp_simulasi,
                    FormatUtil.rupiah(produk.getUangMukaMinimal()), FormatUtil.rupiah(produk.getHarga())));
            tvAngsuranBulanan.setText(R.string.nilai_nol_rupiah);
            tvRincianSimulasi.setText("");
            return;
        }
        tilUangMuka.setError(null);

        SimulasiKredit simulasi = new SimulasiKredit(produk.getHarga(), uangMuka,
                produk.getBungaPersenPerTahun(), pilihan.getTenorBulan());
        long angsuran = uangMuka == produk.getUangMukaMinimal()
                ? pilihan.getAngsuranPerBulan() : simulasi.getAngsuranBulanan();
        long totalHargaKredit = uangMuka + angsuran * pilihan.getTenorBulan();

        tvAngsuranBulanan.setText(FormatUtil.rupiah(angsuran));
        tvRincianSimulasi.setText(getString(R.string.format_rincian_simulasi,
                FormatUtil.rupiah(simulasi.getPokokPembiayaan()),
                KelolaBarang.formatPersen(produk.getBungaPersenPerTahun()),
                FormatUtil.rupiah(totalHargaKredit),
                FormatUtil.rupiah(totalHargaKredit - produk.getHarga())));
    }
}
